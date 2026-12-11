package com.aquamate.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.aquamate.app.data.model.Medicine
import com.aquamate.app.data.model.MedicineDoseLog
import com.aquamate.app.data.model.Reminder
import com.aquamate.app.data.model.WaterIntake

@Database(
    entities = [
        WaterIntake::class,
        Medicine::class,
        MedicineDoseLog::class,
        Reminder::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AquaMateDatabase : RoomDatabase() {
    abstract fun waterIntakeDao(): WaterIntakeDao
    abstract fun medicineDao(): MedicineDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var INSTANCE: AquaMateDatabase? = null

        // v2 -> v3: adds the general reminders table; existing data is kept.
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL(
                    "CREATE TABLE IF NOT EXISTS `reminders` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`title` TEXT NOT NULL, `notes` TEXT NOT NULL, `category` TEXT NOT NULL, " +
                        "`startDateMillis` INTEGER NOT NULL, `hour` INTEGER NOT NULL, `minute` INTEGER NOT NULL, " +
                        "`repeat` TEXT NOT NULL, `isHighPriority` INTEGER NOT NULL, `isActive` INTEGER NOT NULL, " +
                        "`isDone` INTEGER NOT NULL, `lastDoneDate` TEXT NOT NULL)"
                )
            }
        }

        // v3 -> v4: several dose times per medicine; dose logs remember which time they were for.
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE `medicines` ADD COLUMN `extraTimes` TEXT NOT NULL DEFAULT ''")
                connection.execSQL("ALTER TABLE `medicine_dose_logs` ADD COLUMN `slot` TEXT NOT NULL DEFAULT ''")
                connection.execSQL(
                    "UPDATE `medicine_dose_logs` SET `slot` = COALESCE((SELECT printf('%02d:%02d', m.hour, m.minute) " +
                        "FROM `medicines` m WHERE m.id = `medicine_dose_logs`.medicineId), '')"
                )
            }
        }

        fun getDatabase(context: Context): AquaMateDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AquaMateDatabase::class.java,
                    "aquamate_database"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigrationFrom(true, 1)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
