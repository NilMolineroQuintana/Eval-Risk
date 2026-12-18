package nil.eval.risk.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import nil.eval.risk.data.entity.AlertEntity

@Dao
interface AlertDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(alert: AlertEntity): Long

    @Query("SELECT * FROM alerts ORDER BY detectedAt DESC")
    fun observeAll(): Flow<List<AlertEntity>>

    @Query("SELECT * FROM alerts WHERE sent = 0 AND detectedAt > :since ORDER BY detectedAt")
    suspend fun getPending(since: Long): List<AlertEntity>

    @Query("UPDATE alerts SET sent = 1 WHERE id = :id")
    suspend fun markSent(id: String)

    @Query("DELETE FROM alerts WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM alerts")
    suspend fun deleteAll()
}
