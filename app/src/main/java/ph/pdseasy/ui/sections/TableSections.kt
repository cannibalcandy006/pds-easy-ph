package ph.pdseasy.ui.sections

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.MutableState
import ph.pdseasy.model.*
import ph.pdseasy.ui.components.*

fun LazyListScope.educationSection(list: List<Education>, open: MutableState<String?>, set: (List<Education>) -> Unit) {
    // One add button per official level.
    Level.entries.forEach { level ->
        item(key = "head-${level.name}") { Heading(level.label) }
        val rows = list.filter { it.level == level }
        entries(
            "edu-${level.name}", rows, open, rows.size + 1, "Add ${level.label.lowercase()} entry", { Education(level) },
            summary = { it.nameOfSchool ?: "School" },
            onChange = { changed -> set(Level.entries.flatMap { l -> if (l == level) changed else list.filter { it.level == l } }) },
            canAdd = Capacity.canAddEducation(list, level),
        ) { e, change ->
            Field("NAME OF SCHOOL (Write in full)", e.nameOfSchool, { change(e.copy(nameOfSchool = it)) }, long = true)
            Field("BASIC EDUCATION/DEGREE/COURSE (Write in full)", e.basicEducationDegreeCourse, { change(e.copy(basicEducationDegreeCourse = it)) }, long = true)
            Field("PERIOD OF ATTENDANCE: From", e.from, { change(e.copy(from = it)) }, Kind.YEAR)
            Field("PERIOD OF ATTENDANCE: To", e.to, { change(e.copy(to = it)) }, Kind.YEAR)
            Field("HIGHEST LEVEL/ UNITS EARNED (if not graduated)", e.highestLevelUnitsEarned, { change(e.copy(highestLevelUnitsEarned = it)) })
            Field("YEAR GRADUATED", e.yearGraduated, { change(e.copy(yearGraduated = it)) }, Kind.YEAR)
            Field("SCHOLARSHIP/ ACADEMIC HONORS RECEIVED", e.scholarshipAcademicHonorsReceived, { change(e.copy(scholarshipAcademicHonorsReceived = it)) }, long = true)
        }
    }
}

fun LazyListScope.eligibilitySection(list: List<Eligibility>, open: MutableState<String?>, set: (List<Eligibility>) -> Unit) {
    item { Heading("27. CAREER SERVICE/ RA 1080 (BOARD/ BAR) UNDER SPECIAL LAWS/ CES/ CSEE BARANGAY ELIGIBILITY / DRIVER'S LICENSE") }
    entries(
        "elig", list, open, Capacity.ELIGIBILITY, "Add eligibility", { Eligibility() },
        summary = { it.eligibility ?: "Eligibility" }, onChange = set,
    ) { e, change ->
        Field("ELIGIBILITY", e.eligibility, { change(e.copy(eligibility = it)) })
        Field("RATING (If Applicable)", e.rating, { change(e.copy(rating = it)) })
        Field("DATE OF EXAMINATION / CONFERMENT", e.dateOfExaminationConferment, { change(e.copy(dateOfExaminationConferment = it)) }, Kind.DATE)
        Field("PLACE OF EXAMINATION / CONFERMENT", e.placeOfExaminationConferment, { change(e.copy(placeOfExaminationConferment = it)) }, long = true)
        Field("LICENSE NUMBER", e.licenseNumber, { change(e.copy(licenseNumber = it)) })
        Field("LICENSE Date of Validity", e.licenseDateOfValidity, { change(e.copy(licenseDateOfValidity = it)) }, Kind.DATE)
    }
}

fun LazyListScope.workSection(list: List<WorkExperience>, open: MutableState<String?>, set: (List<WorkExperience>) -> Unit) {
    item { Heading("28. WORK EXPERIENCE (Include private employment. Start from your recent work.)") }
    entries(
        "work", list, open, Capacity.WORK_EXPERIENCE, "Add work experience", { WorkExperience() },
        summary = { it.positionTitle ?: "Position" }, onChange = set,
    ) { w, change ->
        Field("INCLUSIVE DATES: From", w.from, { change(w.copy(from = it)) }, Kind.DATE)
        Field("INCLUSIVE DATES: To", w.to, { change(w.copy(to = it)) }, Kind.DATE_OR_PRESENT)
        Field("POSITION TITLE (Write in full/Do not abbreviate)", w.positionTitle, { change(w.copy(positionTitle = it)) }, long = true)
        Field("DEPARTMENT / AGENCY / OFFICE / COMPANY", w.departmentAgencyOfficeCompany, { change(w.copy(departmentAgencyOfficeCompany = it)) }, long = true)
        Field("MONTHLY SALARY", w.monthlySalary, { change(w.copy(monthlySalary = it)) }, Kind.AMOUNT)
        Field("SALARY/ JOB/ PAY GRADE (if applicable)& STEP (Format \"00-0\")/ INCREMENT", w.salaryGradeStep, { change(w.copy(salaryGradeStep = it)) }, Kind.SALARY_GRADE)
        Field("STATUS OF APPOINTMENT", w.statusOfAppointment, { change(w.copy(statusOfAppointment = it)) })
        Choice("GOV'T SERVICE (Y/ N)", listOf(true, false), w.govtService, { if (it) "Y" else "N" }) { change(w.copy(govtService = it)) }
    }
}

fun LazyListScope.learningSection(list: List<LearningAndDevelopment>, open: MutableState<String?>, set: (List<LearningAndDevelopment>) -> Unit) {
    item { Heading("29. LEARNING AND DEVELOPMENT (L&D) INTERVENTIONS/TRAINING PROGRAMS ATTENDED") }
    entries(
        "ld", list, open, Capacity.LEARNING_AND_DEVELOPMENT, "Add training", { LearningAndDevelopment() },
        summary = { it.title ?: "Training" }, onChange = set,
    ) { l, change ->
        Field("TITLE OF L&D INTERVENTIONS/TRAINING PROGRAMS (Write in full)", l.title, { change(l.copy(title = it)) }, long = true)
        Field("INCLUSIVE DATES OF ATTENDANCE: From", l.from, { change(l.copy(from = it)) }, Kind.DATE)
        Field("INCLUSIVE DATES OF ATTENDANCE: To", l.to, { change(l.copy(to = it)) }, Kind.DATE)
        Field("NUMBER OF HOURS", l.numberOfHours, { change(l.copy(numberOfHours = it)) }, Kind.NUMBER)
        Field("Type of L&D (Managerial/ Supervisory/ Technical/etc)", l.typeOfLd, { change(l.copy(typeOfLd = it)) })
        Field("CONDUCTED/ SPONSORED BY (Write in full)", l.conductedSponsoredBy, { change(l.copy(conductedSponsoredBy = it)) }, long = true)
    }
}

fun LazyListScope.voluntarySection(list: List<VoluntaryWork>, open: MutableState<String?>, set: (List<VoluntaryWork>) -> Unit) {
    item { Heading("30. VOLUNTARY WORK OR INVOLVEMENT IN CIVIC / NON-GOVERNMENT / PEOPLE / VOLUNTARY ORGANIZATION/S") }
    entries(
        "vol", list, open, Capacity.VOLUNTARY_WORK, "Add voluntary work", { VoluntaryWork() },
        summary = { it.nameAndAddressOfOrganization ?: "Organization" }, onChange = set,
    ) { v, change ->
        Field("NAME & ADDRESS OF ORGANIZATION (Write in full)", v.nameAndAddressOfOrganization, { change(v.copy(nameAndAddressOfOrganization = it)) }, long = true)
        Field("INCLUSIVE DATES: From", v.from, { change(v.copy(from = it)) }, Kind.DATE)
        Field("INCLUSIVE DATES: To", v.to, { change(v.copy(to = it)) }, Kind.DATE)
        Field("NUMBER OF HOURS", v.numberOfHours, { change(v.copy(numberOfHours = it)) }, Kind.NUMBER)
        Field("POSITION / NATURE OF WORK", v.positionNatureOfWork, { change(v.copy(positionNatureOfWork = it)) }, long = true)
    }
}

fun LazyListScope.otherSection(
    skills: List<String>,
    distinctions: List<String>,
    memberships: List<String>,
    open: MutableState<String?>,
    set: (List<String>, List<String>, List<String>) -> Unit,
) {
    texts("skill", "31. SPECIAL SKILLS and HOBBIES", skills, open) { set(it, distinctions, memberships) }
    texts("dist", "32. NON-ACADEMIC DISTINCTIONS / RECOGNITION (Write in full)", distinctions, open) { set(skills, it, memberships) }
    texts("member", "33. MEMBERSHIP IN ASSOCIATION/ORGANIZATION (Write in full)", memberships, open) { set(skills, distinctions, it) }
}

private fun LazyListScope.texts(
    key: String, title: String, list: List<String>, open: MutableState<String?>, set: (List<String>) -> Unit,
) {
    item(key = "$key-head") { Heading(title) }
    entries(
        key, list, open, Capacity.OTHER_INFORMATION, "Add entry", { "" },
        summary = { it.ifEmpty { "Entry" } }, onChange = set,
    ) { text, change ->
        Field(title, text.ifEmpty { null }, { change(it ?: "") }, long = true)
    }
}
