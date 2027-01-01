package com.example.walklogger.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.DeleteColumn
import androidx.room.RenameColumn
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.AutoMigrationSpec
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.walklogger.core.database.entity.BehaviourIssueEntity
import com.example.walklogger.core.database.entity.DogEntity
import com.example.walklogger.core.database.entity.HandlerEntity
import com.example.walklogger.core.database.entity.MedicalConcernEntity
import com.example.walklogger.core.database.entity.RoutePointEntity
import com.example.walklogger.core.database.entity.StoolEventEntity
import com.example.walklogger.core.database.entity.WalkBehaviourIssueEntity
import com.example.walklogger.core.database.entity.WalkEntity
import com.example.walklogger.core.database.entity.WalkMedicalConcernEntity

@Database(
    entities = [
        WalkEntity::class,
        DogEntity::class,
        HandlerEntity::class,
        BehaviourIssueEntity::class,
        WalkBehaviourIssueEntity::class,
        MedicalConcernEntity::class,
        WalkMedicalConcernEntity::class,
        RoutePointEntity::class,
        StoolEventEntity::class,
    ],
    version = 15,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2, spec = WalkLoggerDatabase.Migration1To2::class),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4, spec = WalkLoggerDatabase.Migration3To4::class),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6, spec = WalkLoggerDatabase.Migration5To6::class),
        AutoMigration(from = 6, to = 7, spec = WalkLoggerDatabase.Migration6To7::class),
        AutoMigration(from = 7, to = 8),
        AutoMigration(from = 8, to = 9),
        AutoMigration(from = 9, to = 10),
        AutoMigration(from = 10, to = 11, spec = WalkLoggerDatabase.Migration10To11::class),
        AutoMigration(from = 11, to = 12),
        AutoMigration(from = 12, to = 13, spec = WalkLoggerDatabase.Migration12To13::class),
        AutoMigration(from = 13, to = 14, spec = WalkLoggerDatabase.Migration13To14::class),
        AutoMigration(from = 14, to = 15, spec = WalkLoggerDatabase.Migration14To15::class),
    ],
)
@TypeConverters(StringListConverter::class, StoolListConverters::class)
abstract class WalkLoggerDatabase : RoomDatabase() {
    abstract fun walkDao(): WalkDao
    abstract fun dogDao(): DogDao
    abstract fun handlerDao(): HandlerDao
    abstract fun behaviourIssueDao(): BehaviourIssueDao
    abstract fun medicalConcernDao(): MedicalConcernDao
    abstract fun routePointDao(): RoutePointDao

    @RenameColumn(
        tableName = "walks",
        fromColumnName = "startedAtMillis",
        toColumnName = "startTime",
    )
    @RenameColumn(tableName = "walks", fromColumnName = "endedAtMillis", toColumnName = "endTime")
    class Migration1To2 : AutoMigrationSpec

    /** The single `handler` string is replaced by a `handlers` JSON list; walks also gain a `dogId`. */
    @DeleteColumn(tableName = "walks", columnName = "handler")
    class Migration3To4 : AutoMigrationSpec

    /** Existing installs get the same default issues a fresh database is created with. */
    class Migration5To6 : AutoMigrationSpec {
        override fun onPostMigrate(db: SupportSQLiteDatabase) = db.seedDefaultBehaviourIssuesV6()
    }

    /**
     * Adds medical concerns, and gives behaviour issues a localisation `key` plus soft-delete `isHidden`
     * in place of `isDefault`. Existing installs get the same defaults a fresh database is created with.
     */
    @DeleteColumn(tableName = "behaviour_issues", columnName = "isDefault")
    class Migration6To7 : AutoMigrationSpec {
        override fun onPostMigrate(db: SupportSQLiteDatabase) {
            db.keyDefaultBehaviourIssues()
            db.seedDefaultMedicalConcerns()
        }
    }

    /** The coarse, hand-picked weather is dropped for the fetched values; old answers are not carried over. */
    @DeleteColumn(tableName = "walks", columnName = "rain")
    @DeleteColumn(tableName = "walks", columnName = "temperature")
    @DeleteColumn(tableName = "walks", columnName = "wind")
    @DeleteColumn(tableName = "walks", columnName = "snow")
    class Migration10To11 : AutoMigrationSpec

    /**
     * A stool can now have several textures, colours and special cases. The single values are renamed
     * to the list columns, which hold the same names. Blood and white specks were colours, so they move
     * to special cases and leave the colour empty.
     */
    @RenameColumn(
        tableName = "walks",
        fromColumnName = "stoolTexture",
        toColumnName = "stoolTextures",
    )
    @RenameColumn(
        tableName = "walks",
        fromColumnName = "stoolColour",
        toColumnName = "stoolColours",
    )
    class Migration12To13 : AutoMigrationSpec {
        override fun onPostMigrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "UPDATE walks SET stoolSpecialCases = 'BLOOD' WHERE stoolColours = 'RED_STREAKED'",
            )
            db.execSQL(
                "UPDATE walks SET stoolSpecialCases = 'WHITE_SPECKS' WHERE stoolColours = 'WHITE_SPECKED'",
            )
            db.execSQL(
                "UPDATE walks SET stoolColours = '' WHERE stoolColours IN ('RED_STREAKED', 'WHITE_SPECKED')",
            )
        }
    }

    /**
     * Each walk's single stool becomes a row in stool_events, so a walk can have several.
     * A Yes without any description becomes an undescribed stool, so it still counts.
     */
    class Migration13To14 : AutoMigrationSpec {
        override fun onPostMigrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "INSERT INTO stool_events (walkId, quantity, textures, colours, specialCases) " +
                    "SELECT id, stoolQuantity, stoolTextures, stoolColours, stoolSpecialCases " +
                    "FROM walks WHERE stoolPassed = 1",
            )
        }
    }

    /**
     * Drops the stool columns [Migration13To14] has copied. A step of its own, since an auto migration
     * drops columns before its spec can read them.
     */
    @DeleteColumn(tableName = "walks", columnName = "stoolQuantity")
    @DeleteColumn(tableName = "walks", columnName = "stoolTextures")
    @DeleteColumn(tableName = "walks", columnName = "stoolColours")
    @DeleteColumn(tableName = "walks", columnName = "stoolSpecialCases")
    class Migration14To15 : AutoMigrationSpec

    /** Seeds the default issues and concerns when the database is first created. */
    class SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            db.seedDefaultBehaviourIssues()
            db.seedDefaultMedicalConcerns()
        }
    }
}
