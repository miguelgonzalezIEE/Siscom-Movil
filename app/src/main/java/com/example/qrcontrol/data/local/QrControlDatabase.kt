package com.example.qrcontrol.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Punto de acceso único a la base de datos local de QR Control.
 */
@Database(
    entities = [ScanHistoryEntity::class],
    version = 4,
    exportSchema = false,
)
abstract class QrControlDatabase : RoomDatabase() {

    /**
     * Expone las consultas del historial de escaneos.
     */
    abstract fun scanHistoryDao(): ScanHistoryDao

    companion object {
        private const val DATABASE_NAME = "qr_control.db"

        /**
         * Migra los registros creados cuando el QR se interpretaba como producto.
         *
         * La estructura anterior no contenía todos los campos del acta. Se
         * conservan sus datos disponibles: ID como folio, categoría como tipo de
         * elección y número de serie como distrito. Los tres campos inexistentes
         * se almacenan vacíos para no eliminar el historial local del usuario.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `scan_history_new` (
                        `scan_id` TEXT NOT NULL,
                        `act_type` TEXT NOT NULL,
                        `section_code` TEXT NOT NULL,
                        `polling_station` TEXT NOT NULL,
                        `election_type` TEXT NOT NULL,
                        `folio` TEXT NOT NULL,
                        `district` TEXT NOT NULL,
                        `scanned_by` TEXT NOT NULL,
                        `scan_date` TEXT NOT NULL,
                        `scan_time` TEXT NOT NULL,
                        `scanned_at_millis` INTEGER NOT NULL,
                        `latitude` REAL,
                        `longitude` REAL,
                        `address` TEXT,
                        `city` TEXT,
                        `state` TEXT,
                        `country` TEXT,
                        PRIMARY KEY(`scan_id`)
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    INSERT INTO `scan_history_new` (
                        `scan_id`,
                        `act_type`,
                        `section_code`,
                        `polling_station`,
                        `election_type`,
                        `folio`,
                        `district`,
                        `scanned_by`,
                        `scan_date`,
                        `scan_time`,
                        `scanned_at_millis`,
                        `latitude`,
                        `longitude`,
                        `address`,
                        `city`,
                        `state`,
                        `country`
                    )
                    SELECT
                        `scan_id`,
                        '',
                        '',
                        '',
                        `category`,
                        `product_id`,
                        `serial_number`,
                        `scanned_by`,
                        `scan_date`,
                        `scan_time`,
                        `scanned_at_millis`,
                        `latitude`,
                        `longitude`,
                        `address`,
                        `city`,
                        `state`,
                        `country`
                    FROM `scan_history`
                    """.trimIndent(),
                )
                db.execSQL("DROP TABLE `scan_history`")
                db.execSQL(
                    "ALTER TABLE `scan_history_new` RENAME TO `scan_history`",
                )
            }
        }

        /**
         * Agrega el municipio sin perder los escaneos existentes de la versión 2.
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `scan_history` ADD COLUMN `municipality` TEXT",
                )
            }
        }

        /**
         * Agrega metadatos para sincronizar Room con la API sin borrar historial.
         */
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `scan_history` ADD COLUMN `sync_status` TEXT NOT NULL DEFAULT 'PENDING'",
                )
                db.execSQL(
                    "ALTER TABLE `scan_history` ADD COLUMN `remote_id` TEXT",
                )
                db.execSQL(
                    "ALTER TABLE `scan_history` ADD COLUMN `last_sync_attempt_at` INTEGER",
                )
                db.execSQL(
                    "ALTER TABLE `scan_history` ADD COLUMN `synced_at` INTEGER",
                )
                db.execSQL(
                    "ALTER TABLE `scan_history` ADD COLUMN `sync_error` TEXT",
                )
            }
        }

        @Volatile
        private var instance: QrControlDatabase? = null

        /**
         * Devuelve una instancia única de la base de datos durante la vida de la app.
         */
        fun getInstance(context: Context): QrControlDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    QrControlDatabase::class.java,
                    DATABASE_NAME,
                ).addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                ).build().also { database ->
                    instance = database
                }
            }
        }
    }
}
