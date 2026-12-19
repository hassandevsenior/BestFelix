package com.felix.bestfelix.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.StickyNote2
import androidx.compose.material.icons.automirrored.rounded.StickyNote2
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import com.felix.bestfelix.domain.model.NoteCategory
import com.felix.bestfelix.ui.notes.NotesViewModel

/** Les 6 onglets de la barre du bas, dans l'ordre d'affichage. */
enum class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val icon: ImageVector,
) {
    TODAY("aujourdhui", "Aujourd'hui", Icons.Rounded.WbSunny, Icons.Outlined.WbSunny),
    HABITS("habitudes", "Habitudes", Icons.Rounded.TaskAlt, Icons.Outlined.TaskAlt),
    PROJECTS("projets", "Projets", Icons.Rounded.Flag, Icons.Outlined.Flag),
    FINANCE("finances", "Finances", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    NOTES("notes", "Notes", Icons.AutoMirrored.Rounded.StickyNote2, Icons.AutoMirrored.Outlined.StickyNote2),
    BOOST("boost", "Boost", Icons.Rounded.Bolt, Icons.Outlined.Bolt),
    ;

    companion object {
        /** L'onglet Notes porte un argument de rubrique : on compare donc aussi le préfixe. */
        fun fromRoute(route: String?): TopLevelDestination? = entries.firstOrNull {
            route == it.route || route?.startsWith("${it.route}?") == true
        }
    }
}

object Routes {
    const val SETTINGS = "reglages"

    /** Ouvre le bloc-notes, éventuellement filtré sur une rubrique. */
    fun notes(category: NoteCategory?): String =
        "${TopLevelDestination.NOTES.route}?${NotesViewModel.CATEGORY_ARG}=" +
            (category?.name ?: NotesViewModel.NO_CATEGORY)
}
