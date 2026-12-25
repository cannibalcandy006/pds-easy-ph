# Data Model Proposal, revision 3 (for review, not implemented)

Based only on `CSC_WORKBOOK_SPECIFICATION.md`. Property names follow the official labels.

```kotlin
// Every text field is String?: null = not answered, "N/A" = not applicable, else the typed value.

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
    val dateAccomplished: String?,
    val photoPath: String?,
)

data class PersonName(val surname: String?, val firstName: String?, val nameExtension: String?, val middleName: String?)

enum class SexAtBirth { MALE, FEMALE }
enum class CivilStatus { SINGLE, MARRIED, WIDOWED, SEPARATED, OTHERS }
enum class CitizenshipMode { BY_BIRTH, BY_NATURALIZATION }
data class Citizenship(val filipino: Boolean?, val dualCitizenship: Boolean?, val mode: CitizenshipMode?, val country: String?)

data class Address(val houseBlockLotNo: String?, val street: String?, val subdivisionVillage: String?,
    val barangay: String?, val cityMunicipality: String?, val province: String?, val zipCode: String?)

data class PersonalInformation(
    val name: PersonName, val dateOfBirth: String?, val placeOfBirth: String?,
    val sexAtBirth: SexAtBirth?, val civilStatus: CivilStatus?, val civilStatusOthers: String?,
    val heightM: String?, val weightKg: String?, val bloodType: String?,
    val umidIdNo: String?, val pagIbigIdNo: String?, val philHealthNo: String?, val philSysCardNumber: String?,
    val tinNo: String?, val agencyEmployeeNo: String?, val citizenship: Citizenship,
    val residentialAddress: Address, val permanentAddress: Address,
    val telephoneNo: String?, val mobileNo: String?, val emailAddress: String?,
)

data class Spouse(val name: PersonName, val occupation: String?, val employerBusinessName: String?,
    val businessAddress: String?, val telephoneNo: String?)
data class Child(val fullName: String?, val dateOfBirth: String?)
data class FamilyBackground(val spouse: Spouse, val children: List<Child>,
    val father: PersonName, val mothersMaidenName: MaidenName)
data class MaidenName(val surname: String?, val firstName: String?, val middleName: String?)

enum class Level { ELEMENTARY, SECONDARY, VOCATIONAL_TRADE_COURSE, COLLEGE, GRADUATE_STUDIES }
data class Education(val level: Level, val nameOfSchool: String?, val basicEducationDegreeCourse: String?,
    val from: String?, val to: String?, val highestLevelUnitsEarned: String?, val yearGraduated: String?,
    val scholarshipAcademicHonorsReceived: String?)

data class Eligibility(val eligibility: String?, val rating: String?, val dateOfExaminationConferment: String?,
    val placeOfExaminationConferment: String?, val licenseNumber: String?, val licenseDateOfValidity: String?)
data class WorkExperience(val from: String?, val to: String?, val positionTitle: String?,
    val departmentAgencyOfficeCompany: String?, val monthlySalary: String?, val salaryGradeStep: String?,
    val statusOfAppointment: String?, val govtService: Boolean?)
data class VoluntaryWork(val nameAndAddressOfOrganization: String?, val from: String?, val to: String?,
    val numberOfHours: String?, val positionNatureOfWork: String?)
data class LearningAndDevelopment(val title: String?, val from: String?, val to: String?,
    val numberOfHours: String?, val typeOfLd: String?, val conductedSponsoredBy: String?)

data class Answer(val yes: Boolean?, val details: String?)
data class Questions(
    val q34a: Answer, val q34b: Answer, val q35a: Answer, val q35b: Answer,
    val q35bDateFiled: String?, val q35bStatusOfCases: String?,
    val q36: Answer, val q37: Answer, val q38a: Answer, val q38b: Answer, val q39: Answer,
    val q40a: Answer, val q40b: Answer, val q40c: Answer,
)
data class Reference(val name: String?, val officeResidentialAddress: String?, val contactNoAndOrEmail: String?)
data class GovernmentIssuedId(val type: String?, val idLicensePassportNo: String?, val dateOfIssuance: String?, val placeOfIssuance: String?)
```

## Room storage
| Table | Holds | Rows per profile |
|---|---|---|
| `profile` | app fields, personal information, spouse, father, mother, questions, government ID, date, photo path (`@Embedded`, with a prefix per group) | 1 |
| `child` | `Child` | many |
| `education` | `Education` (a level may repeat) | many |
| `eligibility` | `Eligibility` | many |
| `work_experience` | `WorkExperience` | many |
| `voluntary_work` | `VoluntaryWork` | many |
| `learning_development` | `LearningAndDevelopment` | many |
| `other_information` | kind (skill, distinction, membership), text | many |
| `reference` | `Reference` | up to 3 |

Child tables have `id`, `profileId` (foreign key, cascade delete, indexed) and `position` (form order). `Profile` above is the combined object the repository returns. Autosave writes in a transaction. Room and KSP become dependencies when implementation is approved.

## Encrypted backup (future phase)
- JSON of all profile data plus photos, with `schemaVersion`, then encrypted.
- AES-256-GCM; key from the password with PBKDF2-HMAC-SHA256 (at least 600,000 iterations), random salt and nonce per backup. Built into Android, no dependency.
- The password is never stored or logged. A forgotten password cannot be recovered.

## Decisions
- **Owner decisions:** Room; one spouse; many children and other repeated entries; encrypted, password-protected backups.
- **Changed from revision 1:** the `Entry` type became `String?`, which maps directly to database columns and Excel cells.
- **Dates and numbers are text.** The UI validates dd/mm/yyyy.
- **Capacity:** children 13 (`C1`) + 20 (`C7`); other tables are listed in the specification.
- **Signature and thumbmark are not stored.**
