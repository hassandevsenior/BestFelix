package com.felix.bestfelix.ui.components.mascot

/** Les cinq stades de croissance de la Pousse, calés sur le niveau du système de récompense. */
enum class MascotStage { SEED, SPROUT, PLANT, SHRUB, TREE }

/** L'humeur du jour : récompense d'un côté, douleur de l'autre. */
enum class MascotMood { NEUTRAL, HAPPY, RADIANT, WILTED }

/**
 * Dérivation du stade et de l'humeur, en fonctions pures : aucune dépendance Compose ni Android,
 * uniquement les données que les écrans reçoivent déjà.
 */
object MascotRules {

    /** Niveaux 1–2 graine, 3–4 pousse, 5–7 plante, 8–11 arbuste, 12 et plus arbre. */
    fun stageFor(level: Int): MascotStage = when {
        level <= 2 -> MascotStage.SEED
        level <= 4 -> MascotStage.SPROUT
        level <= 7 -> MascotStage.PLANT
        level <= 11 -> MascotStage.SHRUB
        else -> MascotStage.TREE
    }

    /**
     * La douleur prime sur la récompense : une rechute du jour ou une habitude en dette fane la
     * Pousse même si la journée est par ailleurs réussie.
     */
    fun moodFor(
        validatedToday: Int,
        perfectToday: Boolean,
        relapsedToday: Boolean,
        hasDebt: Boolean,
    ): MascotMood = when {
        relapsedToday || hasDebt -> MascotMood.WILTED
        perfectToday -> MascotMood.RADIANT
        validatedToday > 0 -> MascotMood.HAPPY
        else -> MascotMood.NEUTRAL
    }
}
