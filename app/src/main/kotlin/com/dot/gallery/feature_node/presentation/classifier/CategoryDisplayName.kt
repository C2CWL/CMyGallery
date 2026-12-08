package com.dot.gallery.feature_node.presentation.classifier

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.dot.gallery.R

/** Localize only the presentation of built-in categories; stored names and model prompts stay stable. */
@Composable
internal fun categoryDisplayName(name: String, isUserCreated: Boolean): String {
    if (isUserCreated) return name
    val label = when (name) {
        "Nature" -> R.string.category_builtin_nature
        "Animals" -> R.string.category_builtin_animals
        "People" -> R.string.category_builtin_people
        "Food" -> R.string.category_builtin_food
        "Travel" -> R.string.category_builtin_travel
        "Architecture" -> R.string.category_builtin_architecture
        "Art" -> R.string.category_builtin_art
        "Sports" -> R.string.category_builtin_sports
        "Events" -> R.string.category_builtin_events
        "Documents" -> R.string.category_builtin_documents
        "Vehicles" -> R.string.category_builtin_vehicles
        "Night" -> R.string.category_builtin_night
        "Beach" -> R.string.category_builtin_beach
        "Mountains" -> R.string.category_builtin_mountains
        "Sunset" -> R.string.category_builtin_sunset
        else -> return name
    }
    return stringResource(label)
}
