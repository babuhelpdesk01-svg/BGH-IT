package com.example.data

object HospitalCatalog {
    val departments: List<HospitalDepartment> = listOf(
        HospitalDepartment("cardio", "Cardiology", "Building A · 3rd Floor", 108, 18, true),
        HospitalDepartment("neuro", "Neurology", "Building A · 4th Floor", 104, 22, true),
        HospitalDepartment("ortho", "Orthopedics", "Building B · 2nd Floor", 112, 15, true),
        HospitalDepartment("peds", "Pediatrics", "Building C · 1st Floor", 119, 12, true),
        HospitalDepartment("gyn", "Gynecology & OB", "Building C · 3rd Floor", 106, 20, true),
        HospitalDepartment("derm", "Dermatology", "Building B · 4th Floor", 103, 10, false),
        HospitalDepartment("ent", "ENT Care", "Building B · 3rd Floor", 105, 14, false),
        HospitalDepartment("eye", "Ophthalmology", "Building D · 2nd Floor", 109, 16, false),
        HospitalDepartment("dental", "Dental Care", "Building D · 1st Floor", 102, 11, false),
        HospitalDepartment("medicine", "General Medicine", "Building A · 1st Floor", 125, 14, true),
        HospitalDepartment("emergency", "Emergency & Trauma", "Ground Wing · Gate 1", 201, 0, true),
        HospitalDepartment("lab", "Diagnostics & Lab", "Building D · Ground", 131, 8, true)
    )

    val doctors: List<DoctorContact> = listOf(
        DoctorContact(
            id = "doc_farhana",
            name = "Dr. Farhana Rahman",
            credentials = "MBBS, MD (Cardiology)",
            departmentId = "cardio",
            departmentName = "Cardiology",
            room = "Room A-302",
            schedule = "09:00 AM – 03:00 PM",
            phone = "+8801711200101",
            email = "cardiology.desk@caredesk.hospital",
            feeLabel = "$25",
            availableToday = true
        ),
        DoctorContact(
            id = "doc_kamrul",
            name = "Dr. Kamrul Hasan",
            credentials = "MBBS, FCPS (Neurology)",
            departmentId = "neuro",
            departmentName = "Neurology",
            room = "Room A-405",
            schedule = "10:00 AM – 04:00 PM",
            phone = "+8801711200102",
            email = "neurology.desk@caredesk.hospital",
            feeLabel = "$28",
            availableToday = true
        ),
        DoctorContact(
            id = "doc_sadia",
            name = "Dr. Sadia Islam",
            credentials = "MBBS, DCH (Pediatrics)",
            departmentId = "peds",
            departmentName = "Pediatrics",
            room = "Room C-108",
            schedule = "08:30 AM – 02:30 PM",
            phone = "+8801711200103",
            email = "pediatrics.desk@caredesk.hospital",
            feeLabel = "$18",
            availableToday = true
        ),
        DoctorContact(
            id = "doc_rafiq",
            name = "Dr. Rafiqul Karim",
            credentials = "MBBS, MS (Ortho)",
            departmentId = "ortho",
            departmentName = "Orthopedics",
            room = "Room B-210",
            schedule = "11:00 AM – 06:00 PM",
            phone = "+8801711200104",
            email = "ortho.desk@caredesk.hospital",
            feeLabel = "$22",
            availableToday = true
        ),
        DoctorContact(
            id = "doc_nusrat",
            name = "Dr. Nusrat Jahan",
            credentials = "MBBS, FCPS (OB-GYN)",
            departmentId = "gyn",
            departmentName = "Gynecology & OB",
            room = "Room C-304",
            schedule = "09:30 AM – 04:00 PM",
            phone = "+8801711200105",
            email = "obgyn.desk@caredesk.hospital",
            feeLabel = "$24",
            availableToday = true
        ),
        DoctorContact(
            id = "doc_mahmud",
            name = "Dr. Mahmud Chowdhury",
            credentials = "MBBS, DDV (Dermatology)",
            departmentId = "derm",
            departmentName = "Dermatology",
            room = "Room B-402",
            schedule = "02:00 PM – 07:00 PM",
            phone = "+8801711200106",
            email = "derm.desk@caredesk.hospital",
            feeLabel = "$20",
            availableToday = true
        ),
        DoctorContact(
            id = "doc_tariq",
            name = "Dr. Tariq Al-Mansoor",
            credentials = "MBBS, DLO (ENT)",
            departmentId = "ent",
            departmentName = "ENT Care",
            room = "Room B-309",
            schedule = "09:00 AM – 01:30 PM",
            phone = "+8801711200107",
            email = "ent.desk@caredesk.hospital",
            feeLabel = "$18",
            availableToday = false
        ),
        DoctorContact(
            id = "doc_ananya",
            name = "Dr. Ananya Sen",
            credentials = "MBBS, DO (Ophthalmology)",
            departmentId = "eye",
            departmentName = "Ophthalmology",
            room = "Room D-204",
            schedule = "10:00 AM – 05:00 PM",
            phone = "+8801711200108",
            email = "eye.desk@caredesk.hospital",
            feeLabel = "$19",
            availableToday = true
        ),
        DoctorContact(
            id = "doc_sohail",
            name = "Dr. Sohail Rana",
            credentials = "BDS, FCPS (Dental)",
            departmentId = "dental",
            departmentName = "Dental Care",
            room = "Room D-106",
            schedule = "09:00 AM – 04:00 PM",
            phone = "+8801711200109",
            email = "dental.desk@caredesk.hospital",
            feeLabel = "$15",
            availableToday = true
        ),
        DoctorContact(
            id = "doc_mehedi",
            name = "Dr. Mehedi Alam",
            credentials = "MBBS, FCPS (Medicine)",
            departmentId = "medicine",
            departmentName = "General Medicine",
            room = "Room A-104",
            schedule = "08:00 AM – 04:00 PM",
            phone = "+8801711200110",
            email = "medicine.desk@caredesk.hospital",
            feeLabel = "$16",
            availableToday = true
        ),
        DoctorContact(
            id = "doc_imran",
            name = "Dr. Imran Kabir",
            credentials = "MBBS, MEM (Emergency)",
            departmentId = "emergency",
            departmentName = "Emergency & Trauma",
            room = "Trauma Bay 1",
            schedule = "24/7 Duty Roster",
            phone = "+8801711200911",
            email = "er.triage@caredesk.hospital",
            feeLabel = "Triage",
            availableToday = true
        ),
        DoctorContact(
            id = "doc_shirin",
            name = "Dr. Shirin Akter",
            credentials = "MBBS, MPhil (Pathology)",
            departmentId = "lab",
            departmentName = "Diagnostics & Lab",
            room = "Lab Control D-02",
            schedule = "07:30 AM – 08:00 PM",
            phone = "+8801711200112",
            email = "lab.desk@caredesk.hospital",
            feeLabel = "Reports",
            availableToday = true
        )
    )

    val itOfficers: List<ItOfficerContact> = listOf(
        ItOfficerContact(
            id = "it_tanvir",
            name = "Tanvir Hossain",
            roleTitle = "Chief IT Officer · Hospital Systems",
            shift = "On Duty · 08:00 – 20:00",
            extension = "Ext 101",
            phone = "+8801711300101",
            email = "it.lead@caredesk.hospital",
            specialty = "Serial Queue, Doctor Alerts & Servers"
        ),
        ItOfficerContact(
            id = "it_fariha",
            name = "Fariha Nabila",
            roleTitle = "Security & Privacy Officer",
            shift = "On Duty · 24/7 Escalation",
            extension = "Ext 104",
            phone = "+8801711300102",
            email = "privacy.sec@caredesk.hospital",
            specialty = "Hard Privacy, PIN Access & Audit Logs"
        ),
        ItOfficerContact(
            id = "it_ashik",
            name = "Ashikur Rahman",
            roleTitle = "Pharmacy & Store Network Admin",
            shift = "On Duty · 09:00 – 21:00",
            extension = "Ext 112",
            phone = "+8801711300103",
            email = "store.it@caredesk.hospital",
            specialty = "Store Updates, Stock Terminals & Printers"
        ),
        ItOfficerContact(
            id = "it_nadia",
            name = "Nadia Sultana",
            roleTitle = "Night Shift IT Desk Engineer",
            shift = "Standby · 20:00 – 08:00",
            extension = "Ext 109",
            phone = "+8801711300104",
            email = "nightdesk.it@caredesk.hospital",
            specialty = "Emergency Login, Display Boards & Wi-Fi"
        )
    )

    val helplines: List<HelplineLine> = listOf(
        HelplineLine(
            id = "hl_emergency",
            title = "24/7 Emergency & Ambulance",
            subtitle = "Immediate trauma dispatch & ICU bed coordination",
            phone = "999",
            badge = "URGENT",
            urgent = true
        ),
        HelplineLine(
            id = "hl_doctor_triage",
            title = "Instant Doctor Triage Desk",
            subtitle = "On-call physician guidance before arriving",
            phone = "+8801711200911",
            badge = "24/7",
            urgent = true
        ),
        HelplineLine(
            id = "hl_it_emergency",
            title = "IT Officer Instant Support",
            subtitle = "Serial number, doctor message, or privacy lock help",
            phone = "+8801711300101",
            badge = "LIVE",
            urgent = false
        ),
        HelplineLine(
            id = "hl_pharmacy",
            title = "24/7 Medical Store & Blood Bank",
            subtitle = "Check medicine stock, insulin, or urgent blood group",
            phone = "+8801711400101",
            badge = "STORE",
            urgent = false
        ),
        HelplineLine(
            id = "hl_reception",
            title = "Patient Serial & Help Desk",
            subtitle = "Reschedule missed serials or confirm room numbers",
            phone = "+8801711500101",
            badge = "DESK",
            urgent = false
        )
    )

    val instantSolutions: List<InstantSolutionItem> = listOf(
        InstantSolutionItem(
            id = "sol_serial",
            issueTitle = "Serial booking not showing up?",
            category = "Serial System",
            quickSteps = listOf(
                "Open the Serials tab to refresh your live synced queue.",
                "Verify your doctor's name and room badge on the confirmation card.",
                "If delayed, tap Escalate below to notify the IT Officer immediately."
            ),
            targetType = "IT_OFFICER",
            suggestedTarget = "Tanvir Hossain"
        ),
        InstantSolutionItem(
            id = "sol_doc_msg",
            issueTitle = "Check if doctor received my serial message",
            category = "Doctor Alert",
            quickSteps = listOf(
                "Every serial booking automatically creates a paired message to the selected doctor.",
                "Go to Doctors → Message Inbox to inspect delivery status (Delivered / Read / Acknowledged).",
                "For urgent cases, dial the Instant Doctor Triage Desk directly."
            ),
            targetType = "DOCTOR",
            suggestedTarget = "Dr. Imran Kabir"
        ),
        InstantSolutionItem(
            id = "sol_medicine",
            issueTitle = "Urgent medicine out of stock?",
            category = "Medical Store",
            quickSteps = listOf(
                "Check the Store tab and filter by Restocked or Low Stock.",
                "Call the 24/7 Medical Store line to reserve alternate brand or blood unit.",
                "Send a high-priority Store Desk ticket if needed for ward delivery."
            ),
            targetType = "HELPLINE",
            suggestedTarget = "24/7 Medical Store & Blood Bank"
        ),
        InstantSolutionItem(
            id = "sol_privacy",
            issueTitle = "Forgot PIN or privacy concern?",
            category = "Privacy / Security",
            quickSteps = listOf(
                "Patient names and phones are masked whenever Patient Data Masking is enabled.",
                "Contact the Security & Privacy Officer immediately for unauthorized access concerns.",
                "Review recent actions inside More → Hard Privacy → Security Audit Log."
            ),
            targetType = "IT_OFFICER",
            suggestedTarget = "Fariha Nabila"
        ),
        InstantSolutionItem(
            id = "sol_missed",
            issueTitle = "Missed my serial turn at the room?",
            category = "Patient Queue",
            quickSteps = listOf(
                "Show your digital serial number (e.g. S-104) at the department reception desk.",
                "Priority patients and emergencies are accommodated in the next buffer slot.",
                "Call Patient Serial & Help Desk for immediate re-slot confirmation."
            ),
            targetType = "HELPLINE",
            suggestedTarget = "Patient Serial & Help Desk"
        )
    )

    val timeSlots: List<String> = listOf(
        "Morning (08:30 – 12:00)",
        "Afternoon (12:30 – 04:00)",
        "Evening (04:30 – 08:30)",
        "Emergency / Next Available"
    )
}
