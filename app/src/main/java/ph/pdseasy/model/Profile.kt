package ph.pdseasy.model

// Approved data model, revision 4.
// Text fields: null = unanswered, "N/A" = chosen by the user as not applicable.

const val NOT_APPLICABLE = "N/A"
const val FORM_REVISION = "Revised 2026"

data class Profile(
    val id: String,
    val profileName: String,
    val schemaVersion: Int = 1,
    val formRevision: String = FORM_REVISION,
    val personalInformation: PersonalInformation = PersonalInformation(),
    val familyBackground: FamilyBackground = FamilyBackground(),
    val educationalBackground: List<Education> = emptyList(),
    val civilServiceEligibility: List<Eligibility> = emptyList(),
    val workExperience: List<WorkExperience> = emptyList(),
    val voluntaryWork: List<VoluntaryWork> = emptyList(),
    val learningAndDevelopment: List<LearningAndDevelopment> = emptyList(),
    val specialSkillsAndHobbies: List<String> = emptyList(),
    val nonAcademicDistinctionsRecognition: List<String> = emptyList(),
    val membershipInAssociationOrganization: List<String> = emptyList(),
    val questions: Questions = Questions(),
    val references: List<Reference> = emptyList(),
    val governmentIssuedId: GovernmentIssuedId = GovernmentIssuedId(),
    val dateAccomplished: String? = null,
    val photoPath: String? = null,
)

data class PersonName(
    val surname: String? = null,
    val firstName: String? = null,
    val nameExtension: String? = null,
    val middleName: String? = null,
)

data class MaidenName(val surname: String? = null, val firstName: String? = null, val middleName: String? = null)

enum class SexAtBirth(val label: String) { MALE("Male"), FEMALE("Female") }

enum class CivilStatus(val label: String) {
    SINGLE("Single"), MARRIED("Married"), WIDOWED("Widowed"), SEPARATED("Separated"), OTHERS("Other/s")
}

enum class CitizenshipMode(val label: String) { BY_BIRTH("by birth"), BY_NATURALIZATION("by naturalization") }

data class Citizenship(
    val filipino: Boolean? = null,
    val dualCitizenship: Boolean? = null,
    val mode: CitizenshipMode? = null,
    val country: String? = null,
)

data class Address(
    val houseBlockLotNo: String? = null,
    val street: String? = null,
    val subdivisionVillage: String? = null,
    val barangay: String? = null,
    val cityMunicipality: String? = null,
    val province: String? = null,
    val zipCode: String? = null,
)

data class PersonalInformation(
    val name: PersonName = PersonName(),
    val dateOfBirth: String? = null,
    val placeOfBirth: String? = null,
    val sexAtBirth: SexAtBirth? = null,
    val civilStatus: CivilStatus? = null,
    val civilStatusOthers: String? = null,
    val heightM: String? = null,
    val weightKg: String? = null,
    val bloodType: String? = null,
    val umidIdNo: String? = null,
    val pagIbigIdNo: String? = null,
    val philHealthNo: String? = null,
    val philSysCardNumber: String? = null,
    val tinNo: String? = null,
    val agencyEmployeeNo: String? = null,
    val citizenship: Citizenship = Citizenship(),
    val residentialAddress: Address = Address(),
    val permanentAddress: Address = Address(),
    val telephoneNo: String? = null,
    val mobileNo: String? = null,
    val emailAddress: String? = null,
)

data class Spouse(
    val name: PersonName = PersonName(),
    val occupation: String? = null,
    val employerBusinessName: String? = null,
    val businessAddress: String? = null,
    val telephoneNo: String? = null,
)

data class Child(val fullName: String? = null, val dateOfBirth: String? = null)

data class FamilyBackground(
    val spouse: Spouse = Spouse(),
    val children: List<Child> = emptyList(),
    val father: PersonName = PersonName(),
    val mothersMaidenName: MaidenName = MaidenName(),
)

enum class Level(val label: String) {
    ELEMENTARY("ELEMENTARY"), SECONDARY("SECONDARY"), VOCATIONAL_TRADE_COURSE("VOCATIONAL / TRADE COURSE"),
    COLLEGE("COLLEGE"), GRADUATE_STUDIES("GRADUATE STUDIES")
}

data class Education(
    val level: Level = Level.ELEMENTARY,
    val nameOfSchool: String? = null,
    val basicEducationDegreeCourse: String? = null,
    val from: String? = null,
    val to: String? = null,
    val highestLevelUnitsEarned: String? = null,
    val yearGraduated: String? = null,
    val scholarshipAcademicHonorsReceived: String? = null,
)

data class Eligibility(
    val eligibility: String? = null,
    val rating: String? = null,
    val dateOfExaminationConferment: String? = null,
    val placeOfExaminationConferment: String? = null,
    val licenseNumber: String? = null,
    val licenseDateOfValidity: String? = null,
)

data class WorkExperience(
    val from: String? = null,
    val to: String? = null,
    val positionTitle: String? = null,
    val departmentAgencyOfficeCompany: String? = null,
    val monthlySalary: String? = null,
    val salaryGradeStep: String? = null,
    val statusOfAppointment: String? = null,
    val govtService: Boolean? = null,
)

data class VoluntaryWork(
    val nameAndAddressOfOrganization: String? = null,
    val from: String? = null,
    val to: String? = null,
    val numberOfHours: String? = null,
    val positionNatureOfWork: String? = null,
)

data class LearningAndDevelopment(
    val title: String? = null,
    val from: String? = null,
    val to: String? = null,
    val numberOfHours: String? = null,
    val typeOfLd: String? = null,
    val conductedSponsoredBy: String? = null,
)

data class Answer(val yes: Boolean? = null, val details: String? = null)

data class Questions(
    val q34a: Answer = Answer(),
    val q34b: Answer = Answer(),
    val q35a: Answer = Answer(),
    val q35b: Answer = Answer(),
    val q35bDateFiled: String? = null,
    val q35bStatusOfCases: String? = null,
    val q36: Answer = Answer(),
    val q37: Answer = Answer(),
    val q38a: Answer = Answer(),
    val q38b: Answer = Answer(),
    val q39: Answer = Answer(),
    val q40a: Answer = Answer(),
    val q40b: Answer = Answer(),
    val q40c: Answer = Answer(),
)

data class Reference(
    val name: String? = null,
    val officeResidentialAddress: String? = null,
    val contactNoAndOrEmail: String? = null,
)

data class GovernmentIssuedId(
    val type: String? = null,
    val idLicensePassportNo: String? = null,
    val dateOfIssuance: String? = null,
    val placeOfIssuance: String? = null,
)
