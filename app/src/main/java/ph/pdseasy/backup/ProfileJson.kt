package ph.pdseasy.backup

import org.json.JSONArray
import org.json.JSONObject
import ph.pdseasy.model.*

// The backup's own data format, kept apart from the database tables so that a schema change does not change old
// backups. A new model field must be added here (BackupFormatTest fails otherwise), and the payload version raised.
// The photo file name is not stored: restore always makes a new one.

private fun JSONObject.text(key: String): String? = if (isNull(key)) null else getString(key)
private fun JSONObject.flag(key: String): Boolean? = if (isNull(key)) null else getBoolean(key)
private inline fun <reified T : Enum<T>> JSONObject.choice(key: String): T? = text(key)?.let { enumValueOf<T>(it) }
private fun JSONObject.child(key: String): JSONObject = optJSONObject(key) ?: JSONObject()

private fun obj(vararg pairs: Pair<String, Any?>) = JSONObject().apply {
    pairs.forEach { (key, value) -> if (value != null) put(key, if (value is Enum<*>) value.name else value) }
}

private fun <T> array(list: List<T>, map: (T) -> Any) = JSONArray().apply { list.forEach { put(map(it)) } }

private fun <T> JSONObject.list(key: String, map: (JSONObject) -> T): List<T> =
    optJSONArray(key)?.let { a -> List(a.length()) { map(a.getJSONObject(it)) } }.orEmpty()

private fun JSONObject.texts(key: String): List<String> =
    optJSONArray(key)?.let { a -> List(a.length()) { a.getString(it) } }.orEmpty()

private fun PersonName.json() =
    obj("surname" to surname, "firstName" to firstName, "nameExtension" to nameExtension, "middleName" to middleName)

private fun name(o: JSONObject) =
    PersonName(o.text("surname"), o.text("firstName"), o.text("nameExtension"), o.text("middleName"))

private fun Address.json() = obj(
    "houseBlockLotNo" to houseBlockLotNo, "street" to street, "subdivisionVillage" to subdivisionVillage,
    "barangay" to barangay, "cityMunicipality" to cityMunicipality, "province" to province, "zipCode" to zipCode,
)

private fun address(o: JSONObject) = Address(
    o.text("houseBlockLotNo"), o.text("street"), o.text("subdivisionVillage"), o.text("barangay"),
    o.text("cityMunicipality"), o.text("province"), o.text("zipCode"),
)

private fun PersonalInformation.json() = obj(
    "name" to name.json(), "dateOfBirth" to dateOfBirth, "placeOfBirth" to placeOfBirth, "sexAtBirth" to sexAtBirth,
    "civilStatus" to civilStatus, "civilStatusOthers" to civilStatusOthers, "heightM" to heightM,
    "weightKg" to weightKg, "bloodType" to bloodType, "umidIdNo" to umidIdNo, "pagIbigIdNo" to pagIbigIdNo,
    "philHealthNo" to philHealthNo, "philSysCardNumber" to philSysCardNumber, "tinNo" to tinNo,
    "agencyEmployeeNo" to agencyEmployeeNo,
    "citizenship" to obj(
        "filipino" to citizenship.filipino, "dualCitizenship" to citizenship.dualCitizenship,
        "mode" to citizenship.mode, "country" to citizenship.country,
    ),
    "residentialAddress" to residentialAddress.json(), "permanentAddress" to permanentAddress.json(),
    "telephoneNo" to telephoneNo, "mobileNo" to mobileNo, "emailAddress" to emailAddress,
)

private fun personal(o: JSONObject) = PersonalInformation(
    name = name(o.child("name")),
    dateOfBirth = o.text("dateOfBirth"),
    placeOfBirth = o.text("placeOfBirth"),
    sexAtBirth = o.choice<SexAtBirth>("sexAtBirth"),
    civilStatus = o.choice<CivilStatus>("civilStatus"),
    civilStatusOthers = o.text("civilStatusOthers"),
    heightM = o.text("heightM"),
    weightKg = o.text("weightKg"),
    bloodType = o.text("bloodType"),
    umidIdNo = o.text("umidIdNo"),
    pagIbigIdNo = o.text("pagIbigIdNo"),
    philHealthNo = o.text("philHealthNo"),
    philSysCardNumber = o.text("philSysCardNumber"),
    tinNo = o.text("tinNo"),
    agencyEmployeeNo = o.text("agencyEmployeeNo"),
    citizenship = o.child("citizenship").let {
        Citizenship(it.flag("filipino"), it.flag("dualCitizenship"), it.choice<CitizenshipMode>("mode"), it.text("country"))
    },
    residentialAddress = address(o.child("residentialAddress")),
    permanentAddress = address(o.child("permanentAddress")),
    telephoneNo = o.text("telephoneNo"),
    mobileNo = o.text("mobileNo"),
    emailAddress = o.text("emailAddress"),
)

private fun FamilyBackground.json() = obj(
    "spouse" to obj(
        "name" to spouse.name.json(), "occupation" to spouse.occupation,
        "employerBusinessName" to spouse.employerBusinessName, "businessAddress" to spouse.businessAddress,
        "telephoneNo" to spouse.telephoneNo,
    ),
    "children" to array(children) { obj("fullName" to it.fullName, "dateOfBirth" to it.dateOfBirth) },
    "father" to father.json(),
    "mothersMaidenName" to obj(
        "surname" to mothersMaidenName.surname, "firstName" to mothersMaidenName.firstName,
        "middleName" to mothersMaidenName.middleName,
    ),
)

private fun family(o: JSONObject) = FamilyBackground(
    spouse = o.child("spouse").let {
        Spouse(
            name(it.child("name")), it.text("occupation"), it.text("employerBusinessName"),
            it.text("businessAddress"), it.text("telephoneNo"),
        )
    },
    children = o.list("children") { Child(it.text("fullName"), it.text("dateOfBirth")) },
    father = name(o.child("father")),
    mothersMaidenName = o.child("mothersMaidenName").let {
        MaidenName(it.text("surname"), it.text("firstName"), it.text("middleName"))
    },
)

private fun Answer.json() = obj("yes" to yes, "details" to details)
private fun JSONObject.answer(key: String) = child(key).let { Answer(it.flag("yes"), it.text("details")) }

private fun Questions.json() = obj(
    "q34a" to q34a.json(), "q34b" to q34b.json(), "q35a" to q35a.json(), "q35b" to q35b.json(),
    "q35bDateFiled" to q35bDateFiled, "q35bStatusOfCases" to q35bStatusOfCases,
    "q36" to q36.json(), "q37" to q37.json(), "q38a" to q38a.json(), "q38b" to q38b.json(),
    "q39" to q39.json(), "q40a" to q40a.json(), "q40b" to q40b.json(), "q40c" to q40c.json(),
)

private fun questions(o: JSONObject) = Questions(
    o.answer("q34a"), o.answer("q34b"), o.answer("q35a"), o.answer("q35b"),
    o.text("q35bDateFiled"), o.text("q35bStatusOfCases"),
    o.answer("q36"), o.answer("q37"), o.answer("q38a"), o.answer("q38b"), o.answer("q39"),
    o.answer("q40a"), o.answer("q40b"), o.answer("q40c"),
)

fun Profile.toJson(): JSONObject = obj(
    "id" to id,
    "profileName" to profileName,
    "schemaVersion" to schemaVersion,
    "formRevision" to formRevision,
    "personalInformation" to personalInformation.json(),
    "familyBackground" to familyBackground.json(),
    "educationalBackground" to array(educationalBackground) {
        obj(
            "level" to it.level, "nameOfSchool" to it.nameOfSchool,
            "basicEducationDegreeCourse" to it.basicEducationDegreeCourse, "from" to it.from, "to" to it.to,
            "highestLevelUnitsEarned" to it.highestLevelUnitsEarned, "yearGraduated" to it.yearGraduated,
            "scholarshipAcademicHonorsReceived" to it.scholarshipAcademicHonorsReceived,
        )
    },
    "civilServiceEligibility" to array(civilServiceEligibility) {
        obj(
            "eligibility" to it.eligibility, "rating" to it.rating,
            "dateOfExaminationConferment" to it.dateOfExaminationConferment,
            "placeOfExaminationConferment" to it.placeOfExaminationConferment,
            "licenseNumber" to it.licenseNumber, "licenseDateOfValidity" to it.licenseDateOfValidity,
        )
    },
    "workExperience" to array(workExperience) {
        obj(
            "from" to it.from, "to" to it.to, "positionTitle" to it.positionTitle,
            "departmentAgencyOfficeCompany" to it.departmentAgencyOfficeCompany, "monthlySalary" to it.monthlySalary,
            "salaryGradeStep" to it.salaryGradeStep, "statusOfAppointment" to it.statusOfAppointment,
            "govtService" to it.govtService,
        )
    },
    "voluntaryWork" to array(voluntaryWork) {
        obj(
            "nameAndAddressOfOrganization" to it.nameAndAddressOfOrganization, "from" to it.from, "to" to it.to,
            "numberOfHours" to it.numberOfHours, "positionNatureOfWork" to it.positionNatureOfWork,
        )
    },
    "learningAndDevelopment" to array(learningAndDevelopment) {
        obj(
            "title" to it.title, "from" to it.from, "to" to it.to, "numberOfHours" to it.numberOfHours,
            "typeOfLd" to it.typeOfLd, "conductedSponsoredBy" to it.conductedSponsoredBy,
        )
    },
    "specialSkillsAndHobbies" to array(specialSkillsAndHobbies) { it },
    "nonAcademicDistinctionsRecognition" to array(nonAcademicDistinctionsRecognition) { it },
    "membershipInAssociationOrganization" to array(membershipInAssociationOrganization) { it },
    "questions" to questions.json(),
    "references" to array(references) {
        obj(
            "name" to it.name, "officeResidentialAddress" to it.officeResidentialAddress,
            "contactNoAndOrEmail" to it.contactNoAndOrEmail,
        )
    },
    "governmentIssuedId" to obj(
        "type" to governmentIssuedId.type, "idLicensePassportNo" to governmentIssuedId.idLicensePassportNo,
        "dateOfIssuance" to governmentIssuedId.dateOfIssuance, "placeOfIssuance" to governmentIssuedId.placeOfIssuance,
    ),
    "dateAccomplished" to dateAccomplished,
)

/** Throws if a required value is missing or unknown. */
fun profileFromJson(o: JSONObject) = Profile(
    id = o.getString("id"),
    profileName = o.getString("profileName"),
    schemaVersion = o.getInt("schemaVersion"),
    formRevision = o.getString("formRevision"),
    personalInformation = personal(o.child("personalInformation")),
    familyBackground = family(o.child("familyBackground")),
    educationalBackground = o.list("educationalBackground") {
        Education(
            enumValueOf<Level>(it.getString("level")), it.text("nameOfSchool"), it.text("basicEducationDegreeCourse"),
            it.text("from"), it.text("to"), it.text("highestLevelUnitsEarned"), it.text("yearGraduated"),
            it.text("scholarshipAcademicHonorsReceived"),
        )
    },
    civilServiceEligibility = o.list("civilServiceEligibility") {
        Eligibility(
            it.text("eligibility"), it.text("rating"), it.text("dateOfExaminationConferment"),
            it.text("placeOfExaminationConferment"), it.text("licenseNumber"), it.text("licenseDateOfValidity"),
        )
    },
    workExperience = o.list("workExperience") {
        WorkExperience(
            it.text("from"), it.text("to"), it.text("positionTitle"), it.text("departmentAgencyOfficeCompany"),
            it.text("monthlySalary"), it.text("salaryGradeStep"), it.text("statusOfAppointment"), it.flag("govtService"),
        )
    },
    voluntaryWork = o.list("voluntaryWork") {
        VoluntaryWork(
            it.text("nameAndAddressOfOrganization"), it.text("from"), it.text("to"), it.text("numberOfHours"),
            it.text("positionNatureOfWork"),
        )
    },
    learningAndDevelopment = o.list("learningAndDevelopment") {
        LearningAndDevelopment(
            it.text("title"), it.text("from"), it.text("to"), it.text("numberOfHours"), it.text("typeOfLd"),
            it.text("conductedSponsoredBy"),
        )
    },
    specialSkillsAndHobbies = o.texts("specialSkillsAndHobbies"),
    nonAcademicDistinctionsRecognition = o.texts("nonAcademicDistinctionsRecognition"),
    membershipInAssociationOrganization = o.texts("membershipInAssociationOrganization"),
    questions = questions(o.child("questions")),
    references = o.list("references") {
        Reference(it.text("name"), it.text("officeResidentialAddress"), it.text("contactNoAndOrEmail"))
    },
    governmentIssuedId = o.child("governmentIssuedId").let {
        GovernmentIssuedId(
            it.text("type"), it.text("idLicensePassportNo"), it.text("dateOfIssuance"), it.text("placeOfIssuance"),
        )
    },
    dateAccomplished = o.text("dateAccomplished"),
)
