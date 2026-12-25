package ph.pdseasy.data

import androidx.room.withTransaction
import ph.pdseasy.model.*
import java.util.UUID

class ProfileRepository(private val db: PdsDatabase, private val now: () -> Long = System::currentTimeMillis) {
    private val dao = db.profiles()

    fun summaries() = dao.summaries()

    suspend fun create(name: String): String {
        val profile = Profile(id = UUID.randomUUID().toString(), profileName = name)
        dao.insert(profile.toEntity(now()))
        return profile.id
    }

    suspend fun rename(id: String, name: String) = dao.rename(id, name, now())

    suspend fun delete(id: String) = dao.delete(id)

    suspend fun load(id: String): Profile? = db.withTransaction {
        val e = dao.profile(id) ?: return@withTransaction null
        val other = dao.otherRows(id)
        fun texts(kind: OtherKind) = other.filter { it.kind == kind }.map { it.text }
        Profile(
            id = e.id,
            profileName = e.profileName,
            schemaVersion = e.schemaVersion,
            formRevision = e.formRevision,
            personalInformation = e.personalInformation,
            familyBackground = FamilyBackground(e.spouse, dao.childRows(id).map { it.value }, e.father, e.mother),
            educationalBackground = dao.educationRows(id).map { it.value },
            civilServiceEligibility = dao.eligibilityRows(id).map { it.value },
            workExperience = dao.workRows(id).map { it.value },
            voluntaryWork = dao.voluntaryRows(id).map { it.value },
            learningAndDevelopment = dao.learningRows(id).map { it.value },
            specialSkillsAndHobbies = texts(OtherKind.SKILL),
            nonAcademicDistinctionsRecognition = texts(OtherKind.DISTINCTION),
            membershipInAssociationOrganization = texts(OtherKind.MEMBERSHIP),
            questions = e.questions,
            references = dao.referenceRows(id).map { it.value },
            governmentIssuedId = e.governmentIssuedId,
            dateAccomplished = e.dateAccomplished,
            photoPath = e.photoPath,
        )
    }

    /** Saves everything except the name (renamed separately). Does nothing if the profile was deleted. */
    suspend fun save(p: Profile): Unit = db.withTransaction {
        val existing = dao.profile(p.id) ?: return@withTransaction
        val id = p.id
        dao.update(p.copy(profileName = existing.profileName).toEntity(now()))

        dao.deleteChildRows(id)
        dao.insertChildRows(p.familyBackground.children.mapIndexed { i, v -> ChildRow(id, i, v) })
        dao.deleteEducationRows(id)
        dao.insertEducationRows(p.educationalBackground.mapIndexed { i, v -> EducationRow(id, i, v) })
        dao.deleteEligibilityRows(id)
        dao.insertEligibilityRows(p.civilServiceEligibility.mapIndexed { i, v -> EligibilityRow(id, i, v) })
        dao.deleteWorkRows(id)
        dao.insertWorkRows(p.workExperience.mapIndexed { i, v -> WorkRow(id, i, v) })
        dao.deleteVoluntaryRows(id)
        dao.insertVoluntaryRows(p.voluntaryWork.mapIndexed { i, v -> VoluntaryRow(id, i, v) })
        dao.deleteLearningRows(id)
        dao.insertLearningRows(p.learningAndDevelopment.mapIndexed { i, v -> LearningRow(id, i, v) })
        dao.deleteOtherRows(id)
        dao.insertOtherRows(
            listOf(
                OtherKind.SKILL to p.specialSkillsAndHobbies,
                OtherKind.DISTINCTION to p.nonAcademicDistinctionsRecognition,
                OtherKind.MEMBERSHIP to p.membershipInAssociationOrganization,
            ).flatMap { (kind, list) -> list.mapIndexed { i, text -> OtherRow(id, kind, i, text) } },
        )
        dao.deleteReferenceRows(id)
        dao.insertReferenceRows(p.references.mapIndexed { i, v -> ReferenceRow(id, i, v) })
    }

    private fun Profile.toEntity(time: Long) = ProfileEntity(
        id, profileName, schemaVersion, formRevision, personalInformation, familyBackground.spouse,
        familyBackground.father, familyBackground.mothersMaidenName, questions, governmentIssuedId,
        dateAccomplished, photoPath, time,
    )
}
