package com.daytoday.streaksy.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

const val EVERY_DAY = 0b1111111

/**
 * A habit with a weekday schedule.
 * [frequencyMask]: bit 0 = Monday ... bit 6 = Sunday (127 = every day).
 * [startDay]: local-date epoch day the habit begins; nothing before it counts.
 * [color]: index into the app palette.
 * [pausedSince]: epoch day a pause began, or null when not paused. Paused days never break a streak.
 */
@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String = "",
    val frequencyMask: Int = EVERY_DAY,
    val startDay: Long,
    /** Reminder as minutes after local midnight, or null for none. */
    val reminderMinutes: Int? = null,
    val color: Int = 0,
    val archived: Boolean = false,
    val pausedSince: Long? = null,
)

/** A completed check-in: habit [habitId] was done on epoch day [day]. Undo deletes the row. */
@Entity(tableName = "check_ins", primaryKeys = ["habitId", "day"])
data class HabitCheckIn(
    val habitId: Long,
    val day: Long,
)

/** A finished pause, covering epoch days [startDay]..[endDay] inclusive. */
@Entity(tableName = "pauses")
data class HabitPause(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val startDay: Long,
    val endDay: Long,
)

@Dao
interface StreaksyDao {
    @Query("SELECT * FROM habits ORDER BY id")
    fun observeHabits(): Flow<List<Habit>>

    @Query("SELECT * FROM check_ins")
    fun observeCheckIns(): Flow<List<HabitCheckIn>>

    @Query("SELECT * FROM pauses")
    fun observePauses(): Flow<List<HabitPause>>

    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabit(id: Long): Habit?

    @Query("SELECT * FROM habits WHERE archived = 0 AND pausedSince IS NULL AND reminderMinutes IS NOT NULL")
    suspend fun getReminderHabits(): List<Habit>

    @Query("SELECT COUNT(*) FROM check_ins WHERE habitId = :habitId AND day = :day")
    suspend fun countCheckIn(habitId: Long, day: Long): Int

    @Insert
    suspend fun insertHabit(habit: Habit): Long

    @Update
    suspend fun updateHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Query("DELETE FROM check_ins WHERE habitId = :habitId")
    suspend fun deleteCheckInsFor(habitId: Long)

    @Query("DELETE FROM pauses WHERE habitId = :habitId")
    suspend fun deletePausesFor(habitId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addCheckIn(checkIn: HabitCheckIn)

    @Query("DELETE FROM check_ins WHERE habitId = :habitId AND day = :day")
    suspend fun removeCheckIn(habitId: Long, day: Long)

    @Insert
    suspend fun insertPause(pause: HabitPause)
}

@Database(entities = [Habit::class, HabitCheckIn::class, HabitPause::class], version = 1, exportSchema = false)
abstract class StreaksyDatabase : RoomDatabase() {
    abstract fun dao(): StreaksyDao

    companion object {
        @Volatile
        private var instance: StreaksyDatabase? = null

        fun get(context: Context): StreaksyDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StreaksyDatabase::class.java,
                    "streaksy.db",
                ).build().also { instance = it }
            }
    }
}
