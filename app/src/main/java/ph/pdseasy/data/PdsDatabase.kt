package ph.pdseasy.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Before the first release: enable exportSchema and write a Migration for every version change.
@Database(
    entities = [
        ProfileEntity::class, ChildRow::class, EducationRow::class, EligibilityRow::class, WorkRow::class,
        VoluntaryRow::class, LearningRow::class, OtherRow::class, ReferenceRow::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PdsDatabase : RoomDatabase() {
    abstract fun profiles(): ProfileDao

    companion object {
        fun open(context: Context): PdsDatabase =
            Room.databaseBuilder(context, PdsDatabase::class.java, "pds.db").build()
    }
}
