package ph.pdseasy.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class ProfileSummary(val id: String, val profileName: String, val updatedAt: Long)

@Dao
interface ProfileDao {
    @Query("SELECT id, profileName, updatedAt FROM profile ORDER BY updatedAt DESC")
    fun summaries(): Flow<List<ProfileSummary>>

    @Query("SELECT id, profileName, updatedAt FROM profile ORDER BY updatedAt, id")
    suspend fun allSummaries(): List<ProfileSummary>
    @Query("SELECT photoPath FROM profile WHERE photoPath IS NOT NULL")
    suspend fun photoPaths(): List<String>

    @Query("SELECT * FROM profile WHERE id = :id") suspend fun profile(id: String): ProfileEntity?
    @Insert suspend fun insert(profile: ProfileEntity)
    // @Update, not REPLACE: replacing would cascade-delete the child rows.
    @Update suspend fun update(profile: ProfileEntity)
    @Query("UPDATE profile SET profileName = :name, updatedAt = :time WHERE id = :id")
    suspend fun rename(id: String, name: String, time: Long)
    @Query("DELETE FROM profile WHERE id = :id") suspend fun delete(id: String)

    @Query("SELECT * FROM child WHERE profileId = :id ORDER BY position") suspend fun childRows(id: String): List<ChildRow>
    @Query("DELETE FROM child WHERE profileId = :id") suspend fun deleteChildRows(id: String)
    @Insert suspend fun insertChildRows(rows: List<ChildRow>)

    @Query("SELECT * FROM education WHERE profileId = :id ORDER BY position") suspend fun educationRows(id: String): List<EducationRow>
    @Query("DELETE FROM education WHERE profileId = :id") suspend fun deleteEducationRows(id: String)
    @Insert suspend fun insertEducationRows(rows: List<EducationRow>)

    @Query("SELECT * FROM eligibility WHERE profileId = :id ORDER BY position") suspend fun eligibilityRows(id: String): List<EligibilityRow>
    @Query("DELETE FROM eligibility WHERE profileId = :id") suspend fun deleteEligibilityRows(id: String)
    @Insert suspend fun insertEligibilityRows(rows: List<EligibilityRow>)

    @Query("SELECT * FROM work_experience WHERE profileId = :id ORDER BY position") suspend fun workRows(id: String): List<WorkRow>
    @Query("DELETE FROM work_experience WHERE profileId = :id") suspend fun deleteWorkRows(id: String)
    @Insert suspend fun insertWorkRows(rows: List<WorkRow>)

    @Query("SELECT * FROM voluntary_work WHERE profileId = :id ORDER BY position") suspend fun voluntaryRows(id: String): List<VoluntaryRow>
    @Query("DELETE FROM voluntary_work WHERE profileId = :id") suspend fun deleteVoluntaryRows(id: String)
    @Insert suspend fun insertVoluntaryRows(rows: List<VoluntaryRow>)

    @Query("SELECT * FROM learning_development WHERE profileId = :id ORDER BY position") suspend fun learningRows(id: String): List<LearningRow>
    @Query("DELETE FROM learning_development WHERE profileId = :id") suspend fun deleteLearningRows(id: String)
    @Insert suspend fun insertLearningRows(rows: List<LearningRow>)

    @Query("SELECT * FROM other_information WHERE profileId = :id ORDER BY position") suspend fun otherRows(id: String): List<OtherRow>
    @Query("DELETE FROM other_information WHERE profileId = :id") suspend fun deleteOtherRows(id: String)
    @Insert suspend fun insertOtherRows(rows: List<OtherRow>)

    @Query("SELECT * FROM reference_person WHERE profileId = :id ORDER BY position") suspend fun referenceRows(id: String): List<ReferenceRow>
    @Query("DELETE FROM reference_person WHERE profileId = :id") suspend fun deleteReferenceRows(id: String)
    @Insert suspend fun insertReferenceRows(rows: List<ReferenceRow>)
}
