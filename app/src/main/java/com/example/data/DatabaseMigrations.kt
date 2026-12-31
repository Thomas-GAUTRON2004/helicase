package com.example.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Registre central des migrations Room.
 * Chaque évolution de schéma doit incrémenter `AppDatabase.version`, ajouter une `Migration`
 * dédiée ici et être couverte par un test de migration automatisé.
 */
object DatabaseMigrations {

    /**
     * v1 → v2 : ajoute un index sur `custom_levels.updatedAt` pour accélérer le tri
     * chronologique de l'atelier sans altérer les données existantes des joueurs.
     */
    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_custom_levels_updatedAt` ON `custom_levels` (`updatedAt`)"
            )
        }
    }

    val ALL: Array<Migration> = arrayOf(
        MIGRATION_1_2
    )
}
