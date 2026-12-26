package ph.pdseasy.data

import androidx.room.withTransaction
import ph.pdseasy.model.*
import java.util.UUID

/** A profile with its last-updated time, which the profile model does not carry. */
data class StoredProfile(val profile: Profile, val updatedAt: Long)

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
        dao.deleteEducationRows(id)
        dao.deleteEligibilityRows(id)
        dao.deleteWorkRows(id)
        dao.deleteVoluntaryRows(id)
        dao.deleteLearningRows(id)
        dao.deleteOtherRows(id)
        dao.deleteReferenceRows(id)
        insertRows(p)
    }

    /** Every profile, read in one transaction so that the set is consistent. */
    suspend fun allForBackup(): List<StoredProfile> = db.withTransaction {
        dao.allSummaries().map { StoredProfile(checkNotNull(load(it.id)), it.updatedAt) }
    }

    suspend fun ids(): Set<String> = dao.allSummaries().map { it.id }.toSet()

    suspend fun photoPaths(): Set<String> = dao.photoPaths().toSet()

    /** Inserts only, all or none. It fails, changing nothing, if an ID is already used. */
    suspend fun insertRestored(profiles: List<StoredProfile>): Unit = db.withTransaction {
        profiles.forEach { (profile, updatedAt) ->
            dao.insert(profile.toEntity(updatedAt))
            insertRows(profile)
        }
    }

    private suspend fun insertRows(p: Profile) {
        val id = p.id
        dao.insertChildRows(p.familyBackground.children.mapIndexed { i, v -> ChildRow(id, i, v) })
        dao.insertEducationRows(p.educationalBackground.mapIndexed { i, v -> EducationRow(id, i, v) })
        dao.insertEligibilityRows(p.civilServiceEligibility.mapIndexed { i, v -> EligibilityRow(id, i, v) })
        dao.insertWorkRows(p.workExperience.mapIndexed { i, v -> WorkRow(id, i, v) })
        dao.insertVoluntaryRows(p.voluntaryWork.mapIndexed { i, v -> VoluntaryRow(id, i, v) })
        dao.insertLearningRows(p.learningAndDevelopment.mapIndexed { i, v -> LearningRow(id, i, v) })
        dao.insertOtherRows(
            listOf(
                OtherKind.SKILL to p.specialSkillsAndHobbies,
                OtherKind.DISTINCTION to p.nonAcademicDistinctionsRecognition,
                OtherKind.MEMBERSHIP to p.membershipInAssociationOrganization,
            ).flatMap { (kind, list) -> list.mapIndexed { i, text -> OtherRow(id, kind, i, text) } },
        )
        dao.insertReferenceRows(p.references.mapIndexed { i, v -> ReferenceRow(id, i, v) })
    }

    private fun Profile.toEntity(time: Long) = ProfileEntity(
        id, profileName, schemaVersion, formRevision, personalInformation, familyBackground.spouse,
        familyBackground.father, familyBackground.mothersMaidenName, questions, governmentIssuedId,
        dateAccomplished, photoPath, time,
    )
}
