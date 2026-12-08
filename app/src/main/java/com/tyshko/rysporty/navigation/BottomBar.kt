package com.tyshko.rysporty.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import com.tyshko.rysporty.R
import com.tyshko.rysporty.ui.theme.AccentOrange
import com.tyshko.rysporty.ui.theme.Surface
import com.tyshko.rysporty.ui.theme.TextSecondary
import com.tyshko.rysporty.ui.theme.soft

enum class TopLevelTab(val route: Any, @StringRes val label: Int, val icon: ImageVector) {
    FEED(Feed, R.string.tab_feed, Icons.Filled.Home),
    MAP(MapTab, R.string.tab_map, Icons.Filled.Map),
    BOOKMARKS(Bookmarks, R.string.tab_bookmarks, Icons.Filled.Bookmarks),
    PROFILE(MyProfile, R.string.tab_profile, Icons.Filled.Person)
}

fun NavDestination?.isTopLevelTab(): Boolean =
    this != null && TopLevelTab.entries.any { hasRoute(it.route::class) }

@Composable
fun AppBottomBar(
    currentDestination: NavDestination?,
    onTabClick: (TopLevelTab) -> Unit,
    onCreateClick: () -> Unit
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = AccentOrange,
        selectedTextColor = AccentOrange,
        indicatorColor = AccentOrange.soft(),
        unselectedIconColor = TextSecondary,
        unselectedTextColor = TextSecondary
    )

    NavigationBar(containerColor = Surface) {
        TopLevelTab.entries.forEachIndexed { index, tab ->
            // "Create" sits in the middle of the bar, between Map and Bookmarks
            if (index == 2) {
                NavigationBarItem(
                    selected = false,
                    onClick = onCreateClick,
                    icon = {
                        Icon(
                            Icons.Filled.AddCircle,
                            contentDescription = stringResource(R.string.tab_create),
                            tint = AccentOrange,
                            modifier = Modifier.size(36.dp)
                        )
                    },
                    colors = itemColors
                )
            }
            NavigationBarItem(
                selected = currentDestination?.hasRoute(tab.route::class) == true,
                onClick = { onTabClick(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
                colors = itemColors
            )
        }
    }
}
