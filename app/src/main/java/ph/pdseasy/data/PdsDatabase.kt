package ph.pdseasy.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration

// Changing any entity: raise the version, add a Migration to MIGRATIONS and commit the new schema file.
// Never use fallbackToDestructiveMigration: it erases the user's profiles.
@Database(
    entities = [
        ProfileEntity::class, ChildRow::class, EducationRow::class, EligibilityRow::class, WorkRow::class,
        VoluntaryRow::class, LearningRow::class, OtherRow::class, ReferenceRow::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class PdsDatabase : RoomDatabase() {
    abstract fun profiles(): ProfileDao

    companion object {
        const val NAME = "pds.db"

        /** None yet: version 1 is the first. A missing migration fails on opening and keeps the data. */
        val MIGRATIONS = emptyArray<Migration>()

        fun open(context: Context): PdsDatabase =
            Room.databaseBuilder(context, PdsDatabase::class.java, NAME).addMigrations(*MIGRATIONS).build()
    }
}
