package com.yoursamay.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppLimitDao {
    @Query("SELECT * FROM app_limits ORDER BY appName ASC")
    fun observeAll(): Flow<List<AppLimitEntity>>

    @Query("SELECT * FROM app_limits WHERE enabled = 1")
    fun observeEnabled(): Flow<List<AppLimitEntity>>

    @Query("SELECT * FROM app_limits WHERE platformAppToken = :packageName LIMIT 1")
    suspend fun getByPackage(packageName: String): AppLimitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(limit: AppLimitEntity)

    @Update
    suspend fun update(limit: AppLimitEntity)

    @Query("SELECT * FROM app_limits WHERE synced = 0")
    suspend fun getUnsynced(): List<AppLimitEntity>

    @Query("UPDATE app_limits SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)
}

@Dao
interface UsageSessionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(session: UsageSessionEntity): Long

    @Query("SELECT * FROM usage_sessions WHERE synced = 0 ORDER BY startedAt ASC")
    suspend fun getUnsynced(): List<UsageSessionEntity>

    @Query("UPDATE usage_sessions SET synced = 1 WHERE eventId IN (:ids)")
    suspend fun markSynced(ids: List<String>)

    @Query("""
        SELECT platformAppToken, appName, SUM(durationSeconds) as total
        FROM usage_sessions
        WHERE startedAt >= :dayStart AND startedAt < :dayEnd
        GROUP BY platformAppToken, appName
    """)
    suspend fun getDailyTotals(dayStart: Long, dayEnd: Long): List<DailyTotal>

    @Query("""
        SELECT SUM(durationSeconds) FROM usage_sessions
        WHERE startedAt >= :dayStart AND startedAt < :dayEnd
    """)
    suspend fun getTotalForDay(dayStart: Long, dayEnd: Long): Int?
}

data class DailyTotal(
    val platformAppToken: String,
    val appName: String,
    val total: Int
)

@Dao
interface SyncQueueDao {
    @Insert
    suspend fun enqueue(item: SyncQueueEntity): Long

    @Query("SELECT * FROM sync_queue ORDER BY createdAt ASC LIMIT :limit")
    suspend fun peek(limit: Int): List<SyncQueueEntity>

    @Query("DELETE FROM sync_queue WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)
}
