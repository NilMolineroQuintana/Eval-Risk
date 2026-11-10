package nil.eval.risk.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import nil.eval.risk.data.entity.ContextSnapshotEntity

@Dao
interface ContextSnapshotDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contextSnapshot: ContextSnapshotEntity): Long

    @Query("SELECT * FROM context_snapshots")
    suspend fun getAll(): List<ContextSnapshotEntity>

    @Query("SELECT * FROM context_snapshots ORDER BY timestamp DESC LIMIT 1")
    fun observeLatest(): Flow<ContextSnapshotEntity?>

    @Delete
    suspend fun delete(contextSnapshot: ContextSnapshotEntity)
}