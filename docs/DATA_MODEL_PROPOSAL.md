# Data Model Proposal (for review, not implemented)

Based only on `CSC_WORKBOOK_SPECIFICATION.md`. Property names follow the official labels.

```kotlin
/** The guide says no blank entries: keep "not answered" and "N/A" distinct. */
sealed interface Entry {
    data object Unanswered : Entry
    data object NotApplicable : Entry
    data class Value(val text: String) : Entry
}

data class Profile(
    val id: String,              // app-only, never exported
    val profileName: String,     // app-only
    val schemaVersion: Int,
    val formRevision: String,    // "Revised 2026"
    val personalInformation: PersonalInformation,
    val familyBackground: FamilyBackground,
    val educationalBackground: List<Education>,
    val civilServiceEligibility: List<Eligibility>,
    val workExperience: List<WorkExperience>,
    val voluntaryWork: List<VoluntaryWork>,
    val learningAndDevelopment: List<LearningAndDevelopment>,
    val specialSkillsAndHobbies: List<String>,
    val nonAcademicDistinctionsRecognition: List<String>,
    val membershipInAssociationOrganization: List<String>,
    val questions: Questions,
    val references: List<Reference>,          // form has 3 rows
    val governmentIssuedId: GovernmentIssuedId,
    val dateAccomplished: Entry,
    val photoPath: String?,
)

data class PersonName(val surname: Entry, val firstName: Entry, val nameExtension: Entry, val middleName: Entry)

enum class SexAtBirth { MALE, FEMALE }
enum class CivilStatus { SINGLE, MARRIED, WIDOWED, SEPARATED, OTHERS }
enum class CitizenshipMode { BY_BIRTH, BY_NATURALIZATION }
data class Citizenship(val filipino: Boolean, val dualCitizenship: Boolean, val mode: CitizenshipMode?, val country: String?)

data class Address(val houseBlockLotNo: Entry, val street: Entry, val subdivisionVillage: Entry,
    val barangay: Entry, val cityMunicipality: Entry, val province: Entry, val zipCode: Entry)

data class PersonalInformation(
    val name: PersonName, val dateOfBirth: Entry, val placeOfBirth: Entry,
    val sexAtBirth: SexAtBirth?, val civilStatus: CivilStatus?, val civilStatusOthers: Entry,
    val heightM: Entry, val weightKg: Entry, val bloodType: Entry,
    val umidIdNo: Entry, val pagIbigIdNo: Entry, val philHealthNo: Entry, val philSysCardNumber: Entry,
    val tinNo: Entry, val agencyEmployeeNo: Entry, val citizenship: Citizenship,
    val residentialAddress: Address, val permanentAddress: Address,
    val telephoneNo: Entry, val mobileNo: Entry, val emailAddress: Entry,
)

data class Spouse(val name: PersonName, val occupation: Entry, val employerBusinessName: Entry,
    val businessAddress: Entry, val telephoneNo: Entry)
data class Child(val fullName: Entry, val dateOfBirth: Entry)
data class FamilyBackground(val spouses: List<Spouse>, val children: List<Child>,
    val father: PersonName, val mothersMaidenName: PersonName) // extension unused for mother

enum class Level { ELEMENTARY, SECONDARY, VOCATIONAL_TRADE_COURSE, COLLEGE, GRADUATE_STUDIES }
data class Education(val level: Level, val nameOfSchool: Entry, val basicEducationDegreeCourse: Entry,
    val from: Entry, val to: Entry, val highestLevelUnitsEarned: Entry, val yearGraduated: Entry,
    val scholarshipAcademicHonorsReceived: Entry)

data class Eligibility(val eligibility: Entry, val rating: Entry, val dateOfExaminationConferment: Entry,
    val placeOfExaminationConferment: Entry, val licenseNumber: Entry, val licenseDateOfValidity: Entry)
data class WorkExperience(val from: Entry, val to: Entry, val positionTitle: Entry,
    val departmentAgencyOfficeCompany: Entry, val monthlySalary: Entry, val salaryGradeStep: Entry,
    val statusOfAppointment: Entry, val govtService: Boolean?)
data class VoluntaryWork(val nameAndAddressOfOrganization: Entry, val from: Entry, val to: Entry,
    val numberOfHours: Entry, val positionNatureOfWork: Entry)
data class LearningAndDevelopment(val title: Entry, val from: Entry, val to: Entry,
    val numberOfHours: Entry, val typeOfLd: Entry, val conductedSponsoredBy: Entry)

data class Answer(val yes: Boolean?, val details: Entry)
data class Questions(
    val q34a: Answer, val q34b: Answer, val q35a: Answer, val q35b: Answer,
    val q35bDateFiled: Entry, val q35bStatusOfCases: Entry,
    val q36: Answer, val q37: Answer, val q38a: Answer, val q38b: Answer, val q39: Answer,
    val q40a: Answer, val q40b: Answer, val q40c: Answer,
)
data class Reference(val name: Entry, val officeResidentialAddress: Entry, val contactNoAndOrEmail: Entry)
data class GovernmentIssuedId(val type: Entry, val idLicensePassportNo: Entry, val dateOfIssuance: Entry, val placeOfIssuance: Entry)
```

## Decisions
- **Text for dates and numbers.** Users may need N/A or "Present". Validate dd/mm/yyyy in the UI instead of forcing a date type.
- **Lists are unlimited.** Export splits them between the main and continuation rows. Behaviour past the continuation capacity is an open question.
- **Signature and thumbmark are not stored.** They are applied by the owner after export.
- **Storage:** one JSON file per profile in app-private storage, written atomically (temp file, then rename) for autosave. Android's built-in `org.json` adds no dependency; Room is unnecessary for a few whole documents.
- **Backup:** the same JSON plus photo, zipped. `schemaVersion` allows migration. The file holds sensitive IDs, so password encryption needs an owner decision.

## Approval needed
1. The `Entry` approach to N/A.
2. JSON files instead of Room.
3. Multiple spouses (C7 has rows for them) or one.
4. Backup encryption.
