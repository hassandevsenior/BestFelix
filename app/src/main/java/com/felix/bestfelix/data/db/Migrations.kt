package com.felix.bestfelix.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** v1 → v2 : ajout de la table des vidéos « boost ». Aucune donnée existante n'est touchée. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `boost_videos` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`title` TEXT NOT NULL, " +
                "`why` TEXT, " +
                "`fileName` TEXT NOT NULL, " +
                "`addedAt` INTEGER NOT NULL)",
        )
    }
}

val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2)
