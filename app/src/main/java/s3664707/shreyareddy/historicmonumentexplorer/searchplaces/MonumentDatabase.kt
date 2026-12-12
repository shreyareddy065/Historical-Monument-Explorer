package s3664707.shreyareddy.historicmonumentexplorer.searchplaces

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorite_monuments")
data class FavoriteMonumentEntity(
    @PrimaryKey val monumentName: String,
    val location: String,
    val imageUrl: String,
    val articleUrl: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "planned_visits")
data class PlannedVisitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val monumentName: String,
    val location: String,
    val startDateMillis: Long,
    val endDateMillis: Long,
    val notes: String,
    val imageUrl: String,
    val createdAtMillis: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0") val isVisited: Boolean = false
)

@Dao
interface MonumentDao {
    @Query("SELECT * FROM favorite_monuments ORDER BY savedAtMillis DESC")
    fun observeFavorites(): Flow<List<FavoriteMonumentEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_monuments WHERE monumentName = :name)")
    suspend fun isFavorite(name: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveFavorite(favorite: FavoriteMonumentEntity)

    @Query("DELETE FROM favorite_monuments WHERE monumentName = :name")
    suspend fun deleteFavorite(name: String)

    @Query("SELECT * FROM planned_visits ORDER BY startDateMillis ASC")
    fun observePlannedVisits(): Flow<List<PlannedVisitEntity>>

    @Insert
    suspend fun savePlannedVisit(visit: PlannedVisitEntity)

    @Query("DELETE FROM planned_visits WHERE id = :visitId")
    suspend fun deletePlannedVisit(visitId: Long)

    @Query("UPDATE planned_visits SET isVisited = :isVisited WHERE id = :visitId")
    suspend fun updatePlannedVisitStatus(visitId: Long, isVisited: Boolean)
}

@Database(
    entities = [FavoriteMonumentEntity::class, PlannedVisitEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MonumentDatabase : RoomDatabase() {
    abstract fun monumentDao(): MonumentDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE planned_visits ADD COLUMN isVisited INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        @Volatile
        private var INSTANCE: MonumentDatabase? = null

        fun getInstance(context: Context): MonumentDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MonumentDatabase::class.java,
                    "historical_monuments.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
    }
}
