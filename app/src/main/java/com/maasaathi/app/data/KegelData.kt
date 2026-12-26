package com.maasaathi.app.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Kegel (pelvic-floor) trainer data + pure logic.
 *
 * The 20-level programme table below is numeric constants only, extracted
 * from the authorised original's programme definition. Note on the count:
 * the brief said 144 day-workouts, but the exact table sums to 142
 * (days per level 5,5,5, 6x6, 7x4, 8x3, 9x3, 12 = 142). We ship the exact
 * table rather than inventing two days; see unit tests for anchors.
 *
 * Content status: DRAFT, pending clinical review. Copy in the UI tells the
 * user to stop if anything hurts and to ask their midwife/doctor.
 */

@Entity(tableName = "kegel_trainings")
data class KegelTraining(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val level: Int,
    val day: Int,
    /** Epoch day the workout was completed (unified with transfer lane). */
    val dateEpochDay: Long,
    val completedEpochMs: Long = 0
) {
    val date: String get() = LocalDate.ofEpochDay(dateEpochDay).toString()
}

/** Transfer-lane name for the same entity. */
typealias KegelTrainingRecord = KegelTraining

@Entity(tableName = "kegel_statistics")
data class KegelStatistics(
    /** Epoch day, one row per day. */
    @PrimaryKey val dateEpochDay: Long,
    /** Prescribed training seconds logged that day (see KegelLogic). */
    val seconds: Long = 0
) {
    val date: String get() = LocalDate.ofEpochDay(dateEpochDay).toString()
}

typealias KegelStatRecord = KegelStatistics

@Dao
interface KegelDao {
    @Query("SELECT * FROM kegel_trainings ORDER BY dateEpochDay ASC, id ASC")
    fun trainings(): Flow<List<KegelTraining>>

    @Insert suspend fun insertTraining(t: KegelTraining): Long

    @Query("SELECT * FROM kegel_statistics ORDER BY dateEpochDay")
    fun statistics(): Flow<List<KegelStatistics>>

    @Query("SELECT * FROM kegel_statistics WHERE dateEpochDay = :dateEpochDay")
    suspend fun statisticsForDate(dateEpochDay: Long): KegelStatistics?

    @Query("SELECT * FROM kegel_trainings ORDER BY dateEpochDay ASC, id ASC")
    suspend fun exportTrainings(): List<KegelTraining>

    @Query("SELECT * FROM kegel_statistics ORDER BY dateEpochDay ASC")
    suspend fun exportStatistics(): List<KegelStatistics>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStatistic(s: KegelStatistics)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStatistics(s: KegelStatistics)

    @Query("DELETE FROM kegel_trainings") suspend fun clearTrainings()
    @Query("DELETE FROM kegel_statistics") suspend fun clearStatistics()
}

/** One day-workout: Classic squeeze/relax/repeats + three Pulses series (sec). */
data class KegelDay(
    val squeezeSec: Int,
    val relaxSec: Int,
    val repeats: Int,
    val pulsesSec: List<Int>
)

object KegelLogic {
    const val LEVELS = 20
    const val GET_READY_SEC = 3
    const val REST_AFTER_CLASSIC_SEC = 30
    const val REST_BETWEEN_PULSES_SEC = 10

    /** LEVELS[level-1][day-1]. Exact programme constants (see header). */
    val PROGRAMME: List<List<KegelDay>> = listOf(
        listOf(KegelDay(3, 3, 10, listOf(10, 10, 10)), KegelDay(3, 3, 11, listOf(10, 10, 10)), KegelDay(3, 3, 12, listOf(10, 10, 10)), KegelDay(3, 3, 12, listOf(12, 10, 10)), KegelDay(3, 3, 12, listOf(12, 12, 10))), // level 1
        listOf(KegelDay(4, 3, 11, listOf(12, 12, 10)), KegelDay(4, 3, 11, listOf(14, 12, 12)), KegelDay(4, 3, 12, listOf(12, 12, 11)), KegelDay(4, 3, 12, listOf(14, 12, 12)), KegelDay(4, 3, 12, listOf(14, 14, 12))), // level 2
        listOf(KegelDay(5, 3, 11, listOf(14, 14, 12)), KegelDay(5, 3, 11, listOf(14, 14, 14)), KegelDay(5, 3, 12, listOf(14, 14, 14)), KegelDay(5, 3, 12, listOf(15, 15, 14)), KegelDay(5, 3, 14, listOf(15, 15, 14))), // level 3
        listOf(KegelDay(6, 4, 12, listOf(15, 15, 14)), KegelDay(6, 3, 14, listOf(15, 15, 14)), KegelDay(6, 3, 14, listOf(15, 15, 15)), KegelDay(6, 4, 14, listOf(16, 15, 15)), KegelDay(6, 4, 14, listOf(16, 16, 15)), KegelDay(6, 4, 14, listOf(16, 16, 16))), // level 4
        listOf(KegelDay(7, 4, 14, listOf(17, 16, 16)), KegelDay(7, 4, 15, listOf(17, 16, 16)), KegelDay(7, 4, 15, listOf(17, 17, 16)), KegelDay(7, 4, 15, listOf(17, 17, 17)), KegelDay(7, 4, 15, listOf(18, 18, 17)), KegelDay(7, 4, 15, listOf(18, 18, 18))), // level 5
        listOf(KegelDay(8, 4, 14, listOf(19, 18, 18)), KegelDay(8, 4, 14, listOf(19, 19, 18)), KegelDay(8, 4, 14, listOf(19, 19, 19)), KegelDay(8, 4, 15, listOf(19, 19, 19)), KegelDay(8, 4, 15, listOf(20, 19, 19)), KegelDay(8, 4, 15, listOf(20, 20, 20))), // level 6
        listOf(KegelDay(9, 4, 14, listOf(20, 20, 20)), KegelDay(9, 4, 14, listOf(21, 20, 20)), KegelDay(9, 4, 15, listOf(21, 20, 20)), KegelDay(9, 4, 15, listOf(21, 21, 20)), KegelDay(9, 4, 15, listOf(21, 21, 21)), KegelDay(9, 4, 15, listOf(22, 22, 21))), // level 7
        listOf(KegelDay(9, 4, 16, listOf(22, 22, 21)), KegelDay(9, 4, 16, listOf(22, 22, 22)), KegelDay(9, 4, 16, listOf(23, 22, 22)), KegelDay(9, 4, 16, listOf(23, 23, 22)), KegelDay(9, 4, 16, listOf(23, 23, 23)), KegelDay(9, 4, 16, listOf(24, 23, 23))), // level 8
        listOf(KegelDay(10, 4, 15, listOf(24, 24, 23)), KegelDay(10, 4, 15, listOf(24, 24, 24)), KegelDay(10, 4, 16, listOf(24, 24, 24)), KegelDay(10, 4, 16, listOf(25, 24, 24)), KegelDay(10, 4, 16, listOf(25, 25, 24)), KegelDay(10, 4, 16, listOf(25, 25, 25))), // level 9
        listOf(KegelDay(11, 4, 15, listOf(26, 25, 25)), KegelDay(11, 4, 15, listOf(26, 26, 25)), KegelDay(11, 4, 15, listOf(26, 26, 26)), KegelDay(11, 4, 16, listOf(26, 26, 26)), KegelDay(11, 4, 16, listOf(27, 26, 26)), KegelDay(11, 4, 16, listOf(27, 27, 26)), KegelDay(11, 4, 16, listOf(27, 27, 27))), // level 10
        listOf(KegelDay(12, 5, 15, listOf(27, 27, 27)), KegelDay(12, 5, 15, listOf(27, 27, 27)), KegelDay(12, 5, 15, listOf(28, 27, 27)), KegelDay(12, 5, 15, listOf(28, 28, 27)), KegelDay(12, 5, 15, listOf(28, 28, 28)), KegelDay(12, 5, 16, listOf(28, 28, 28)), KegelDay(12, 5, 16, listOf(28, 28, 28))), // level 11
        listOf(KegelDay(12, 5, 16, listOf(29, 28, 28)), KegelDay(12, 5, 16, listOf(29, 29, 28)), KegelDay(12, 5, 16, listOf(29, 29, 29)), KegelDay(14, 5, 15, listOf(29, 29, 29)), KegelDay(14, 5, 15, listOf(29, 29, 29)), KegelDay(14, 5, 15, listOf(30, 29, 29)), KegelDay(14, 5, 15, listOf(30, 30, 29))), // level 12
        listOf(KegelDay(14, 5, 15, listOf(30, 30, 30)), KegelDay(14, 5, 16, listOf(30, 30, 30)), KegelDay(14, 5, 16, listOf(30, 30, 30)), KegelDay(14, 5, 16, listOf(30, 30, 30)), KegelDay(14, 5, 16, listOf(31, 30, 30)), KegelDay(14, 5, 16, listOf(31, 31, 30)), KegelDay(14, 5, 16, listOf(31, 31, 31))), // level 13
        listOf(KegelDay(15, 5, 16, listOf(31, 31, 31)), KegelDay(15, 5, 16, listOf(31, 31, 31)), KegelDay(15, 5, 16, listOf(31, 31, 31)), KegelDay(15, 5, 16, listOf(32, 31, 31)), KegelDay(15, 5, 16, listOf(32, 32, 31)), KegelDay(15, 5, 16, listOf(32, 32, 31)), KegelDay(15, 5, 16, listOf(32, 32, 32)), KegelDay(15, 5, 16, listOf(32, 32, 32))), // level 14
        listOf(KegelDay(16, 5, 16, listOf(32, 32, 32)), KegelDay(16, 5, 16, listOf(32, 32, 32)), KegelDay(16, 5, 16, listOf(33, 32, 32)), KegelDay(16, 5, 16, listOf(33, 32, 32)), KegelDay(16, 5, 16, listOf(33, 33, 32)), KegelDay(16, 5, 16, listOf(33, 33, 32)), KegelDay(16, 5, 16, listOf(33, 33, 33)), KegelDay(16, 5, 16, listOf(33, 33, 33))), // level 15
        listOf(KegelDay(17, 5, 16, listOf(34, 33, 33)), KegelDay(17, 5, 16, listOf(34, 33, 33)), KegelDay(17, 5, 16, listOf(34, 34, 33)), KegelDay(17, 5, 16, listOf(34, 34, 33)), KegelDay(17, 5, 17, listOf(34, 34, 33)), KegelDay(17, 5, 17, listOf(34, 34, 34)), KegelDay(17, 5, 17, listOf(34, 34, 34)), KegelDay(17, 5, 17, listOf(34, 34, 34))), // level 16
        listOf(KegelDay(18, 5, 17, listOf(34, 34, 34)), KegelDay(18, 5, 17, listOf(34, 34, 34)), KegelDay(18, 5, 17, listOf(35, 34, 34)), KegelDay(18, 5, 17, listOf(35, 34, 34)), KegelDay(18, 5, 17, listOf(35, 35, 34)), KegelDay(18, 5, 17, listOf(35, 35, 34)), KegelDay(18, 5, 17, listOf(35, 35, 35)), KegelDay(18, 5, 17, listOf(35, 35, 35)), KegelDay(18, 5, 17, listOf(35, 35, 35))), // level 17
        listOf(KegelDay(19, 5, 17, listOf(35, 35, 35)), KegelDay(19, 5, 17, listOf(35, 35, 35)), KegelDay(19, 5, 17, listOf(36, 35, 35)), KegelDay(19, 5, 17, listOf(36, 35, 35)), KegelDay(19, 5, 17, listOf(36, 36, 35)), KegelDay(19, 5, 17, listOf(36, 36, 35)), KegelDay(19, 5, 17, listOf(36, 36, 36)), KegelDay(19, 5, 17, listOf(37, 37, 36)), KegelDay(19, 5, 17, listOf(37, 37, 37))), // level 18
        listOf(KegelDay(19, 5, 18, listOf(37, 37, 37)), KegelDay(19, 5, 18, listOf(38, 37, 37)), KegelDay(19, 5, 18, listOf(38, 38, 37)), KegelDay(19, 5, 18, listOf(38, 38, 38)), KegelDay(19, 5, 18, listOf(38, 38, 38)), KegelDay(19, 5, 18, listOf(39, 38, 38)), KegelDay(19, 5, 18, listOf(39, 38, 38)), KegelDay(19, 5, 18, listOf(39, 39, 38)), KegelDay(19, 5, 18, listOf(39, 39, 39))), // level 19
        listOf(KegelDay(19, 5, 19, listOf(39, 39, 39)), KegelDay(19, 5, 19, listOf(40, 39, 39)), KegelDay(19, 5, 19, listOf(40, 40, 39)), KegelDay(19, 5, 19, listOf(40, 40, 40)), KegelDay(19, 5, 19, listOf(41, 40, 40)), KegelDay(19, 5, 19, listOf(41, 41, 40)), KegelDay(20, 5, 20, listOf(41, 41, 41)), KegelDay(20, 5, 20, listOf(42, 41, 41)), KegelDay(20, 5, 20, listOf(42, 42, 41)), KegelDay(20, 5, 20, listOf(42, 42, 42)), KegelDay(20, 5, 20, listOf(45, 44, 43)), KegelDay(20, 5, 20, listOf(45, 45, 45))), // level 20
    )

    val totalDays: Int get() = PROGRAMME.sumOf { it.size }

    fun daysInLevel(level: Int): Int = PROGRAMME[level.coerceIn(1, LEVELS) - 1].size

    fun day(level: Int, day: Int): KegelDay {
        val lvl = PROGRAMME[level.coerceIn(1, LEVELS) - 1]
        return lvl[day.coerceIn(1, lvl.size) - 1]
    }

    /**
     * Seconds credited to statistics on completion: Classic including the
     * final relax, plus all Pulses series. Excludes get-ready and rests.
     */
    fun prescribedSeconds(day: KegelDay): Long =
        (day.squeezeSec + day.relaxSec).toLong() * day.repeats + day.pulsesSec.sum()

    /** Classic wall-clock: squeeze/relax alternating, no relax after the last squeeze. */
    fun classicSeconds(day: KegelDay): Long =
        (day.squeezeSec + day.relaxSec).toLong() * day.repeats - day.relaxSec

    /** Pulses wall-clock: series plus 10s rests between them (none after the last). */
    fun pulsesSeconds(day: KegelDay): Long =
        day.pulsesSec.sum().toLong() +
            REST_BETWEEN_PULSES_SEC.toLong() * (day.pulsesSec.size - 1).coerceAtLeast(0)

    /** Full player wall-clock including get-ready and the 30s rest. */
    fun workoutSeconds(day: KegelDay): Long =
        GET_READY_SEC + classicSeconds(day) + REST_AFTER_CLASSIC_SEC + pulsesSeconds(day)

    /**
     * Progression after completing (level, day): next day, else next level
     * day 1, else stay on the final day (re-finishing logs again).
     */
    fun next(level: Int, day: Int): Pair<Int, Int> = when {
        day < daysInLevel(level) -> level to day + 1
        level < LEVELS -> (level + 1) to 1
        else -> LEVELS to daysInLevel(LEVELS)
    }

    enum class LevelStatus { NOT_STARTED, IN_PROGRESS, COMPLETE }

    /**
     * Level status from completed prescribed seconds vs the level's total.
     * Repeats can push completed past the total; that still reads Complete.
     */
    fun levelStatus(level: Int, trainings: List<KegelTraining>): LevelStatus {
        val done = trainings.filter { it.level == level }
            .sumOf { prescribedSeconds(day(it.level, it.day)) }
        if (done == 0L) return LevelStatus.NOT_STARTED
        val total = PROGRAMME[level.coerceIn(1, LEVELS) - 1].sumOf { prescribedSeconds(it) }
        return if (done >= total) LevelStatus.COMPLETE else LevelStatus.IN_PROGRESS
    }

    fun levelCompletedSeconds(level: Int, trainings: List<KegelTraining>): Long =
        trainings.filter { it.level == level }
            .sumOf { prescribedSeconds(day(it.level, it.day)) }

    fun levelTotalSeconds(level: Int): Long =
        PROGRAMME[level.coerceIn(1, LEVELS) - 1].sumOf { prescribedSeconds(it) }

    // ---- Player phase model (pure; UI ticks elapsed time into it) ----

    enum class PhaseKind { GET_READY, SQUEEZE, RELAX, REST, PULSES, FINISHED }

    data class Phase(
        val kind: PhaseKind,
        val durationMs: Long,
        /** 1-based repeat / series index where relevant, else 0. */
        val index: Int = 0,
        /** Vibration cue when this phase starts (ms), 0 = none. */
        val vibrateMs: Long = 0
    )

    /**
     * Full phase sequence: 3s get-ready, Classic squeeze/relax, 30s rest,
     * Pulses series with 10s rests between (none after the last).
     * Vibration: 200ms on phase changes, 500ms at Classic start/end,
     * Pulses entry, and finish (finish cue is on the FINISHED phase).
     */
    fun phases(day: KegelDay): List<Phase> {
        val out = mutableListOf<Phase>()
        out += Phase(PhaseKind.GET_READY, GET_READY_SEC * 1000L, vibrateMs = 200)
        for (rep in 1..day.repeats) {
            out += Phase(
                PhaseKind.SQUEEZE, day.squeezeSec * 1000L, index = rep,
                vibrateMs = if (rep == 1) 500 else 200
            )
            if (rep < day.repeats) {
                out += Phase(PhaseKind.RELAX, day.relaxSec * 1000L, index = rep, vibrateMs = 200)
            }
        }
        out += Phase(PhaseKind.REST, REST_AFTER_CLASSIC_SEC * 1000L, vibrateMs = 500)
        day.pulsesSec.forEachIndexed { i, sec ->
            out += Phase(
                PhaseKind.PULSES, sec * 1000L, index = i + 1,
                vibrateMs = if (i == 0) 500 else 200
            )
            if (i < day.pulsesSec.lastIndex) {
                out += Phase(PhaseKind.REST, REST_BETWEEN_PULSES_SEC * 1000L, vibrateMs = 200)
            }
        }
        out += Phase(PhaseKind.FINISHED, 0L, vibrateMs = 500)
        return out
    }

    data class PhaseState(
        val phaseIndex: Int,
        val phase: Phase,
        val elapsedInPhaseMs: Long,
        val remainingInPhaseMs: Long,
        val totalElapsedMs: Long,
        val totalMs: Long
    ) {
        val finished: Boolean get() = phase.kind == PhaseKind.FINISHED
        /** 0..1 through the current phase (1 when finished). */
        val phaseProgress: Float
            get() = if (phase.durationMs == 0L) 1f
            else (elapsedInPhaseMs.toFloat() / phase.durationMs).coerceIn(0f, 1f)
        val overallProgress: Float
            get() = if (totalMs == 0L) 1f
            else (totalElapsedMs.toFloat() / totalMs).coerceIn(0f, 1f)
        /** Pulses label toggles every 0.5s: true = squeeze half-second. */
        val pulseSqueezing: Boolean get() = (elapsedInPhaseMs / 500) % 2L == 0L
    }

    fun phaseAt(phases: List<Phase>, elapsedMs: Long): PhaseState {
        val total = phases.sumOf { it.durationMs }
        var acc = 0L
        for ((i, phase) in phases.withIndex()) {
            if (phase.durationMs == 0L || elapsedMs < acc + phase.durationMs) {
                val inPhase = (elapsedMs - acc).coerceIn(0L, phase.durationMs)
                return PhaseState(
                    phaseIndex = i, phase = phase,
                    elapsedInPhaseMs = inPhase,
                    remainingInPhaseMs = phase.durationMs - inPhase,
                    totalElapsedMs = elapsedMs.coerceIn(0L, total),
                    totalMs = total
                )
            }
            acc += phase.durationMs
        }
        val last = phases.last()
        return PhaseState(phases.lastIndex, last, 0, 0, total, total)
    }

    // ---- Statistics aggregates ----

    fun lifetimeSeconds(stats: List<KegelStatistics>): Long = stats.sumOf { it.seconds }

    fun workoutDays(stats: List<KegelStatistics>): Int =
        stats.count { it.seconds > 0 }

    /** Seconds for each of the last [days] days ending [today], oldest first. */
    fun lastDays(
        stats: List<KegelStatistics>,
        today: LocalDate,
        days: Int = 14
    ): List<Pair<LocalDate, Long>> {
        val byDate = stats.associate { it.date to it.seconds }
        return (days - 1 downTo 0).map { back ->
            val date = today.minusDays(back.toLong())
            date to (byDate[date.toString()] ?: 0L)
        }
    }
}
