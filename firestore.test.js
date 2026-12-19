const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user is denied on all CareDesk collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("serial_bookings").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("doctor_messages").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("support_tickets").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("store_updates").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("ads_campaigns").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("privacy_logs").get());
});

test("Cross-user isolation blocks Bob from reading or writing Alice data", async () => {
  const ts = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).collection("store_updates").doc("upd_1").set({
      userId: ALICE_UID,
      title: "Insulin Restock",
      category: "MEDICINE",
      itemName: "Insulin Glargine",
      stockStatus: "RESTOCKED",
      quantityLabel: "250 vials",
      unitPrice: "$18",
      note: "Cold chain verified",
      updatedBy: "Pharmacy Desk",
      createdAt: ts,
      updatedAt: ts,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("store_updates").doc("upd_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("store_updates").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("store_updates").doc("upd_1").update({
      stockStatus: "OUT_OF_STOCK",
      updatedAt: ts,
    })
  );
});

test("UserProfile prevents role escalation and shadow fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      role: "ADMIN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      role: "PATIENT_STAFF",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      extraGhost: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("SerialBooking requires atomic DoctorMessage via existsAfter and locks cancelled state", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);
  const bookingRef = aliceDb.collection("users").doc(ALICE_UID).collection("serial_bookings").doc("bk_1");
  const msgRef = aliceDb.collection("users").doc(ALICE_UID).collection("doctor_messages").doc("msg_1");

  const bookingData = {
    userId: ALICE_UID,
    serialNumber: "S-101",
    serialSequence: 101,
    departmentId: "cardio",
    departmentName: "Cardiology",
    doctorId: "doc_1",
    doctorName: "Dr. Farhana Rahman",
    doctorRoom: "Room 302",
    patientName: "Karim Ahmed",
    patientAge: 42,
    patientPhone: "01711000000",
    visitDate: "2026-12-20",
    timeSlot: "Morning (09:00 - 12:00)",
    reason: "Chest checkup and ECG follow-up",
    urgency: "PRIORITY",
    status: "CONFIRMED",
    doctorMessageId: "msg_1",
    doctorMessageStatus: "DELIVERED",
    createdAt: ts,
    updatedAt: ts,
  };

  // Standalone booking without corresponding doctor_message MUST fail
  await assertFails(bookingRef.set(bookingData));

  // Atomic batch creating both doctor_message and serial_booking MUST succeed
  const batch = aliceDb.batch();
  batch.set(msgRef, {
    userId: ALICE_UID,
    bookingId: "bk_1",
    serialNumber: "S-101",
    doctorId: "doc_1",
    doctorName: "Dr. Farhana Rahman",
    departmentName: "Cardiology",
    patientDisplay: "K**** A****",
    reason: "Chest checkup and ECG follow-up",
    urgency: "PRIORITY",
    messageBody: "New serial S-101 booked for Dr. Farhana Rahman (Cardiology).",
    deliveryStatus: "DELIVERED",
    createdAt: ts,
    updatedAt: ts,
  });
  batch.set(bookingRef, bookingData);
  await assertSucceeds(batch.commit());

  // Status update to COMPLETED succeeds, then subsequent edit is locked
  await assertSucceeds(
    bookingRef.update({
      status: "COMPLETED",
      doctorMessageStatus: "ACKNOWLEDGED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bookingRef.update({
      status: "CONFIRMED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Preferences, SupportTicket, StoreUpdate, AdCampaign, and immutable PrivacyLog", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("preferences").doc("settings").set({
      userId: ALICE_UID,
      darkTheme: true,
      languageCode: "bn",
      privacyModeEnabled: true,
      maskPatientData: true,
      secureScreenEnabled: true,
      autoLockEnabled: true,
      pinEnabled: false,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("support_tickets").doc("tk_1").set({
      userId: ALICE_UID,
      targetType: "IT_OFFICER",
      targetName: "Tanvir Hossain (IT Lead)",
      category: "Serial System",
      priority: "HIGH",
      subject: "Printer queue stuck",
      description: "Token printer at reception desk 2 paused.",
      contactPhone: "01711999999",
      status: "OPEN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("support_tickets").doc("tk_future").set({
      userId: ALICE_UID,
      targetType: "HELPLINE",
      targetName: "24/7 Helpline",
      category: "Emergency",
      priority: "URGENT",
      subject: "Future timestamp",
      description: "Should fail timestamp bound check.",
      contactPhone: "999",
      status: "OPEN",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ads_campaigns").doc("ad_1").set({
      userId: ALICE_UID,
      title: "Heart Screening Camp",
      subtitle: "Book Friday cardiology checkups",
      placement: "HOME_BANNER",
      targetAudience: "All Patients",
      status: "ACTIVE",
      budgetUsd: 250,
      impressions: 1200,
      clicks: 84,
      ctaLabel: "Book Serial",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("privacy_logs").doc("log_1").set({
      userId: ALICE_UID,
      action: "PRIVACY_MODE",
      detail: "Enabled strict masking and screenshot protection",
      createdAt: ts,
    })
  );

  // Privacy logs are strictly immutable (no update allowed)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("privacy_logs").doc("log_1").update({
      detail: "Tampered log",
    })
  );
});
