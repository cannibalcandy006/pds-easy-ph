package ph.pdseasy

import ph.pdseasy.model.*

fun sampleProfile(id: String) = Profile(
    id = id,
    profileName = "Sample",
    personalInformation = PersonalInformation(
        name = PersonName("SAMPLE", "JUAN", "JR.", "FAKE"),
        sexAtBirth = SexAtBirth.MALE,
        civilStatus = CivilStatus.OTHERS,
        civilStatusOthers = "FAKE",
        citizenship = Citizenship(true, true, CitizenshipMode.BY_BIRTH, "Japan"),
        permanentAddress = Address(zipCode = "0000"),
    ),
    familyBackground = FamilyBackground(
        spouse = Spouse(PersonName("SAMPLE"), occupation = "N/A"),
        children = listOf(Child("A", "01/01/2000"), Child("B", null)),
        father = PersonName(nameExtension = "SR."),
        mothersMaidenName = MaidenName("FAKE"),
    ),
    educationalBackground = listOf(Education(Level.COLLEGE, "SAMPLE SCHOOL")),
    civilServiceEligibility = listOf(Eligibility("N/A")),
    workExperience = listOf(WorkExperience(to = "Present", govtService = false)),
    voluntaryWork = listOf(VoluntaryWork(numberOfHours = "8")),
    learningAndDevelopment = listOf(LearningAndDevelopment("SAMPLE")),
    specialSkillsAndHobbies = listOf("A", "B"),
    nonAcademicDistinctionsRecognition = listOf("C"),
    membershipInAssociationOrganization = listOf("N/A"),
    questions = Questions(q34a = Answer(true, "FAKE"), q40c = Answer(false), q35bDateFiled = "01/01/2000"),
    references = listOf(Reference("FAKE")),
    governmentIssuedId = GovernmentIssuedId("FAKE", "000"),
    dateAccomplished = "01/01/2026",
    photoPath = "photo",
)
