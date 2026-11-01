package nil.eval.risk.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import nil.eval.risk.data.entity.ContextSnapshotEntity

@Dao
interface ContextSnapshotDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contextSnapshot: ContextSnapshotEntity)

    @Query("SELECT * FROM context_snapshots")
    suspend fun getAll(): List<ContextSnapshotEntity>

    @Delete
    suspend fun delete(contextSnapshot: ContextSnapshotEntity)
}