package nil.eval.risk.data

import androidx.room.Database
import androidx.room.RoomDatabase
import nil.eval.risk.data.dao.ContextSnapshotDao
import nil.eval.risk.data.entity.ContextSnapshotEntity

@Database(
    entities = [ContextSnapshotEntity::class],
    version = 1
)

abstract class EvalDatabase : RoomDatabase() {
    abstract fun contextSnapshotDao(): ContextSnapshotDao
}