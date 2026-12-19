package com.felix.bestfelix.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * v1 → v2 : arrivée du fil Boost (`feed_videos`). Aucune table existante n'est touchée, donc
 * la migration se contente de créer la table et son index. Le SQL doit être identique à celui
 * que Room génère (voir app/schemas/…/2.json), sinon la vérification d'identité échoue.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `feed_videos` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `uri` TEXT NOT NULL,
                `title` TEXT NOT NULL,
                `durationMs` INTEGER NOT NULL,
                `thumbName` TEXT,
                `addedAt` INTEGER NOT NULL,
                `favorite` INTEGER NOT NULL,
                `playCount` INTEGER NOT NULL,
                `lastPlayedAt` INTEGER
            )
            """.trimIndent(),
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_feed_videos_uri` ON `feed_videos` (`uri`)",
        )
    }
}
