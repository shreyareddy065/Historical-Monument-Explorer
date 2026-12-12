package s3664707.shreyareddy.historicmonumentexplorer

import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

enum class MonumentTab {
    EXPLORE,
    SEARCH,
    SAVED,
    NEARBY,
    PROFILE
}

@Composable
fun MonumentBottomNavigationBar(
    selectedTab: MonumentTab,
    onExploreClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSavedClick: () -> Unit,
    onNearbyClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    NavigationBar {
        NavigationBarItem(
            selected = selectedTab == MonumentTab.EXPLORE,
            onClick = onExploreClick,
            icon = { Text("⌂") },
            label = { Text("Explore") }
        )
        NavigationBarItem(
            selected = selectedTab == MonumentTab.SEARCH,
            onClick = onSearchClick,
            icon = { Text("⌕") },
            label = { Text("Search") }
        )
        NavigationBarItem(
            selected = selectedTab == MonumentTab.SAVED,
            onClick = onSavedClick,
            icon = { Text("♡") },
            label = { Text("Saved") }
        )
        NavigationBarItem(
            selected = selectedTab == MonumentTab.NEARBY,
            onClick = onNearbyClick,
            icon = { Text("✈") },
            label = { Text("My Plans") }
        )
        NavigationBarItem(
            selected = selectedTab == MonumentTab.PROFILE,
            onClick = onProfileClick,
            icon = { Text("\uD83D\uDE4D\uD83C\uDFFB\u200D♂\uFE0F") },
            label = { Text("Profile") }
        )
    }
}
