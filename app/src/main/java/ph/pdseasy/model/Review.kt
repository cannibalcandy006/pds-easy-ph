package ph.pdseasy.model

/** Parts of the form, used to group review notes. */
enum class Part { PERSONAL, FAMILY, EDUCATION, ELIGIBILITY, WORK, LEARNING, VOLUNTARY, OTHER, QUESTIONS, REFERENCES, DECLARATION }

data class Note(val part: Part, val message: String)

/**
 * The CSC Guide says not to leave blanks (put N/A if not applicable). This lists what is still
 * unanswered or looks wrong. It only warns: drafts are always saved, and nothing is filled in.
 */
object Review {
    fun notes(p: Profile): List<Note> = buildList {
        fun field(part: Part, label: String, value: String?, kind: Kind = Kind.TEXT) {
            if (value.isNullOrBlank()) add(Note(part, "$label: unanswered"))
            else Validation.problem(kind, value)?.let { add(Note(part, "$label: $it")) }
        }
        fun order(part: Part, label: String, from: String?, to: String?) {
            val a = Validation.date(from) ?: return
            val b = Validation.date(to) ?: return
            if (a > b) add(Note(part, "$label: \"From\" is later than \"To\""))
        }
        fun empty(part: Part, label: String, list: List<*>) {
            if (list.isEmpty()) add(Note(part, "$label: no entries. If not applicable, add one entry and enter N/A."))
        }

        val i = p.personalInformation
        Part.PERSONAL.let { s ->
            field(s, "SURNAME", i.name.surname)
            field(s, "FIRST NAME", i.name.firstName)
            field(s, "NAME EXTENSION", i.name.nameExtension)
            field(s, "MIDDLE NAME", i.name.middleName)
            field(s, "DATE OF BIRTH", i.dateOfBirth, Kind.DATE)
            field(s, "PLACE OF BIRTH", i.placeOfBirth)
            if (i.sexAtBirth == null) add(Note(s, "SEX AT BIRTH: unanswered"))
            if (i.civilStatus == null) add(Note(s, "CIVIL STATUS: unanswered"))
            if (i.civilStatus == CivilStatus.OTHERS) field(s, "Other/s", i.civilStatusOthers)
            field(s, "HEIGHT (m)", i.heightM, Kind.NUMBER)
            field(s, "WEIGHT (kg)", i.weightKg, Kind.NUMBER)
            field(s, "BLOOD TYPE", i.bloodType)
            field(s, "UMID ID NO.", i.umidIdNo)
            field(s, "PAG-IBIG ID NO.", i.pagIbigIdNo)
            field(s, "PHILHEALTH NO.", i.philHealthNo)
            field(s, "PhilSys Card Number (PCN)", i.philSysCardNumber)
            field(s, "TIN NO.", i.tinNo)
            field(s, "AGENCY EMPLOYEE NO.", i.agencyEmployeeNo)
            val c = i.citizenship
            if (c.filipino != true && c.dualCitizenship != true) add(Note(s, "CITIZENSHIP: unanswered"))
            if (c.dualCitizenship == true) {
                if (c.mode == null) add(Note(s, "Dual citizenship: by birth or by naturalization is unanswered"))
                field(s, "Dual citizenship country", c.country)
            }
            listOf("RESIDENTIAL" to i.residentialAddress, "PERMANENT" to i.permanentAddress).forEach { (n, a) ->
                field(s, "$n House/Block/Lot No.", a.houseBlockLotNo)
                field(s, "$n Street", a.street)
                field(s, "$n Subdivision/Village", a.subdivisionVillage)
                field(s, "$n Barangay", a.barangay)
                field(s, "$n City/Municipality", a.cityMunicipality)
                field(s, "$n Province", a.province)
                field(s, "$n ZIP CODE", a.zipCode)
            }
            field(s, "TELEPHONE NO.", i.telephoneNo)
            field(s, "MOBILE NO.", i.mobileNo)
            field(s, "E-MAIL ADDRESS", i.emailAddress, Kind.EMAIL)
        }

        val f = p.familyBackground
        Part.FAMILY.let { s ->
            field(s, "SPOUSE'S SURNAME", f.spouse.name.surname)
            field(s, "Spouse FIRST NAME", f.spouse.name.firstName)
            field(s, "Spouse NAME EXTENSION", f.spouse.name.nameExtension)
            field(s, "Spouse MIDDLE NAME", f.spouse.name.middleName)
            field(s, "OCCUPATION", f.spouse.occupation)
            field(s, "EMPLOYER/BUSINESS NAME", f.spouse.employerBusinessName)
            field(s, "BUSINESS ADDRESS", f.spouse.businessAddress)
            field(s, "Spouse TELEPHONE NO.", f.spouse.telephoneNo)
            empty(s, "CHILDREN", f.children)
            f.children.forEachIndexed { n, child ->
                field(s, "Child ${n + 1} name", child.fullName)
                field(s, "Child ${n + 1} DATE OF BIRTH", child.dateOfBirth, Kind.DATE)
            }
            field(s, "FATHER'S SURNAME", f.father.surname)
            field(s, "Father FIRST NAME", f.father.firstName)
            field(s, "Father NAME EXTENSION", f.father.nameExtension)
            field(s, "Father MIDDLE NAME", f.father.middleName)
            field(s, "Mother SURNAME", f.mothersMaidenName.surname)
            field(s, "Mother FIRST NAME", f.mothersMaidenName.firstName)
            field(s, "Mother MIDDLE NAME", f.mothersMaidenName.middleName)
        }

        // The form has a row for each of the five levels, so each one is checked on its own.
        Level.entries.filter { level -> p.educationalBackground.none { it.level == level } }.forEach { level ->
            add(Note(Part.EDUCATION, "${level.label}: no entry. If you attended this level, add your record. The official Guide does not clearly say how to show a level that does not apply; you may ask the office you are applying to."))
        }
        p.educationalBackground.forEach { e ->
            val n = e.level.label
            field(Part.EDUCATION, "$n NAME OF SCHOOL", e.nameOfSchool)
            field(Part.EDUCATION, "$n DEGREE/COURSE", e.basicEducationDegreeCourse)
            field(Part.EDUCATION, "$n From", e.from, Kind.YEAR)
            field(Part.EDUCATION, "$n To", e.to, Kind.YEAR)
            field(Part.EDUCATION, "$n HIGHEST LEVEL/UNITS EARNED", e.highestLevelUnitsEarned)
            field(Part.EDUCATION, "$n YEAR GRADUATED", e.yearGraduated, Kind.YEAR)
            field(Part.EDUCATION, "$n HONORS RECEIVED", e.scholarshipAcademicHonorsReceived)
        }

        empty(Part.ELIGIBILITY, "ELIGIBILITY", p.civilServiceEligibility)
        p.civilServiceEligibility.forEachIndexed { n, e ->
            val x = "Eligibility ${n + 1}"
            field(Part.ELIGIBILITY, x, e.eligibility)
            field(Part.ELIGIBILITY, "$x RATING", e.rating)
            field(Part.ELIGIBILITY, "$x DATE OF EXAMINATION", e.dateOfExaminationConferment, Kind.DATE)
            field(Part.ELIGIBILITY, "$x PLACE OF EXAMINATION", e.placeOfExaminationConferment)
            field(Part.ELIGIBILITY, "$x LICENSE NUMBER", e.licenseNumber)
            field(Part.ELIGIBILITY, "$x Date of Validity", e.licenseDateOfValidity, Kind.DATE)
        }

        empty(Part.WORK, "WORK EXPERIENCE", p.workExperience)
        p.workExperience.forEachIndexed { n, w ->
            val x = "Work ${n + 1}"
            field(Part.WORK, "$x From", w.from, Kind.DATE)
            field(Part.WORK, "$x To", w.to, Kind.DATE_OR_PRESENT)
            order(Part.WORK, x, w.from, w.to)
            field(Part.WORK, "$x POSITION TITLE", w.positionTitle)
            field(Part.WORK, "$x DEPARTMENT/AGENCY", w.departmentAgencyOfficeCompany)
            field(Part.WORK, "$x MONTHLY SALARY", w.monthlySalary)
            field(Part.WORK, "$x SALARY GRADE & STEP", w.salaryGradeStep, Kind.SALARY_GRADE)
            field(Part.WORK, "$x STATUS OF APPOINTMENT", w.statusOfAppointment)
            // A "not applicable" row has no Y or N to choose.
            val notApplicable = w.positionTitle.equals(NOT_APPLICABLE, ignoreCase = true)
            if (w.govtService == null && !notApplicable) add(Note(Part.WORK, "$x GOV'T SERVICE: unanswered"))
        }

        empty(Part.LEARNING, "LEARNING AND DEVELOPMENT", p.learningAndDevelopment)
        p.learningAndDevelopment.forEachIndexed { n, l ->
            val x = "Training ${n + 1}"
            field(Part.LEARNING, "$x TITLE", l.title)
            field(Part.LEARNING, "$x From", l.from, Kind.DATE)
            field(Part.LEARNING, "$x To", l.to, Kind.DATE)
            order(Part.LEARNING, x, l.from, l.to)
            field(Part.LEARNING, "$x NUMBER OF HOURS", l.numberOfHours, Kind.NUMBER)
            field(Part.LEARNING, "$x Type of L&D", l.typeOfLd)
            field(Part.LEARNING, "$x CONDUCTED/SPONSORED BY", l.conductedSponsoredBy)
        }

        empty(Part.VOLUNTARY, "VOLUNTARY WORK", p.voluntaryWork)
        p.voluntaryWork.forEachIndexed { n, v ->
            val x = "Voluntary work ${n + 1}"
            field(Part.VOLUNTARY, "$x ORGANIZATION", v.nameAndAddressOfOrganization)
            field(Part.VOLUNTARY, "$x From", v.from, Kind.DATE)
            field(Part.VOLUNTARY, "$x To", v.to, Kind.DATE)
            order(Part.VOLUNTARY, x, v.from, v.to)
            field(Part.VOLUNTARY, "$x NUMBER OF HOURS", v.numberOfHours, Kind.NUMBER)
            field(Part.VOLUNTARY, "$x POSITION", v.positionNatureOfWork)
        }

        listOf(
            "SPECIAL SKILLS and HOBBIES" to p.specialSkillsAndHobbies,
            "NON-ACADEMIC DISTINCTIONS" to p.nonAcademicDistinctionsRecognition,
            "MEMBERSHIP" to p.membershipInAssociationOrganization,
        ).forEach { (label, list) ->
            empty(Part.OTHER, label, list)
            list.forEachIndexed { n, text -> field(Part.OTHER, "$label ${n + 1}", text) }
        }

        val q = p.questions
        listOf(
            "34 a" to q.q34a, "34 b" to q.q34b, "35 a" to q.q35a, "35 b" to q.q35b, "36" to q.q36, "37" to q.q37,
            "38 a" to q.q38a, "38 b" to q.q38b, "39" to q.q39, "40 a" to q.q40a, "40 b" to q.q40b, "40 c" to q.q40c,
        ).forEach { (n, a) ->
            if (a.yes == null) add(Note(Part.QUESTIONS, "Question $n: choose YES or NO"))
            if (a.yes == true) field(Part.QUESTIONS, "Question $n details", a.details)
        }
        if (q.q35b.yes == true) {
            field(Part.QUESTIONS, "Question 35 b Date Filed", q.q35bDateFiled, Kind.DATE)
            field(Part.QUESTIONS, "Question 35 b Status of Case/s", q.q35bStatusOfCases)
        }

        empty(Part.REFERENCES, "REFERENCES", p.references)
        p.references.forEachIndexed { n, r ->
            field(Part.REFERENCES, "Reference ${n + 1} NAME", r.name)
            field(Part.REFERENCES, "Reference ${n + 1} ADDRESS", r.officeResidentialAddress)
            field(Part.REFERENCES, "Reference ${n + 1} CONTACT", r.contactNoAndOrEmail)
        }

        val id = p.governmentIssuedId
        field(Part.DECLARATION, "Government Issued ID", id.type)
        field(Part.DECLARATION, "ID/License/Passport No.", id.idLicensePassportNo)
        field(Part.DECLARATION, "Date of Issuance", id.dateOfIssuance, Kind.DATE)
        field(Part.DECLARATION, "Place of Issuance", id.placeOfIssuance)
        field(Part.DECLARATION, "Date of accomplishment", p.dateAccomplished, Kind.DATE)
        if (p.photoPath == null) add(Note(Part.DECLARATION, "PHOTO: not added"))
    }
}
