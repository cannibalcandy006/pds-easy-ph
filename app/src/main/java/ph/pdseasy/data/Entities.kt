package ph.pdseasy.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import ph.pdseasy.model.*

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val profileName: String,
    val schemaVersion: Int,
    val formRevision: String,
    @Embedded(prefix = "pi_") val personalInformation: PersonalInformation,
    @Embedded(prefix = "spouse_") val spouse: Spouse,
    @Embedded(prefix = "father_") val father: PersonName,
    @Embedded(prefix = "mother_") val mother: MaidenName,
    @Embedded(prefix = "qs_") val questions: Questions,
    @Embedded(prefix = "id_") val governmentIssuedId: GovernmentIssuedId,
    val dateAccomplished: String?,
    val photoPath: String?,
    val updatedAt: Long,
)

// Child tables: one row per entry, in form order, deleted with their profile.
// Embedded data classes with all-null fields are still rebuilt because each field has a default.

@Entity(
    tableName = "child", primaryKeys = ["profileId", "position"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = ForeignKey.CASCADE)],
)
data class ChildRow(val profileId: String, val position: Int, @Embedded val value: Child)

@Entity(
    tableName = "education", primaryKeys = ["profileId", "position"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = ForeignKey.CASCADE)],
)
data class EducationRow(val profileId: String, val position: Int, @Embedded val value: Education)

@Entity(
    tableName = "eligibility", primaryKeys = ["profileId", "position"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = ForeignKey.CASCADE)],
)
data class EligibilityRow(val profileId: String, val position: Int, @Embedded val value: Eligibility)

@Entity(
    tableName = "work_experience", primaryKeys = ["profileId", "position"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = ForeignKey.CASCADE)],
)
data class WorkRow(val profileId: String, val position: Int, @Embedded val value: WorkExperience)

@Entity(
    tableName = "voluntary_work", primaryKeys = ["profileId", "position"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = ForeignKey.CASCADE)],
)
data class VoluntaryRow(val profileId: String, val position: Int, @Embedded val value: VoluntaryWork)

@Entity(
    tableName = "learning_development", primaryKeys = ["profileId", "position"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = ForeignKey.CASCADE)],
)
data class LearningRow(val profileId: String, val position: Int, @Embedded val value: LearningAndDevelopment)

enum class OtherKind { SKILL, DISTINCTION, MEMBERSHIP }

@Entity(
    tableName = "other_information", primaryKeys = ["profileId", "kind", "position"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = ForeignKey.CASCADE)],
)
data class OtherRow(val profileId: String, val kind: OtherKind, val position: Int, val text: String)

@Entity(
    tableName = "reference_person", primaryKeys = ["profileId", "position"],
    foreignKeys = [ForeignKey(ProfileEntity::class, ["id"], ["profileId"], onDelete = ForeignKey.CASCADE)],
)
data class ReferenceRow(val profileId: String, val position: Int, @Embedded val value: Reference)
