package nil.eval.risk.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import nil.eval.risk.data.dao.AlertDao
import nil.eval.risk.data.dao.ContextSnapshotDao
import nil.eval.risk.data.entity.AlertEntity
import nil.eval.risk.data.entity.ContextSnapshotEntity

@Database(
    entities = [ContextSnapshotEntity::class, AlertEntity::class],
    version = 2
)

abstract class EvalDatabase : RoomDatabase() {
    abstract fun contextSnapshotDao(): ContextSnapshotDao
    abstract fun alertDao(): AlertDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `alerts` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, " +
                        "`description` TEXT NOT NULL, `riskLevel` TEXT NOT NULL, `method` TEXT NOT NULL, " +
                        "`detectedAt` INTEGER NOT NULL, `sent` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }
    }
}
