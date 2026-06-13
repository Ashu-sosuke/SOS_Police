package com.astrasos.police.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.astrasos.police.ui.theme.AppBlack
import com.astrasos.police.ui.theme.ElectricBlue
import com.astrasos.police.ui.theme.SurfaceElevated
import com.astrasos.police.ui.theme.TextMuted
import com.astrasos.police.ui.theme.Typography

enum class BottomTab(val title: String, val icon: ImageVector) {
    CASES("Cases", Icons.Default.List),
    PROFILE("Profile", Icons.Default.Person)
}

@Composable
fun AstraBottomBar(
    currentTab: BottomTab,
    onTabSelected: (BottomTab) -> Unit
) {
    NavigationBar(
        containerColor = SurfaceElevated,
        contentColor = TextMuted
    ) {
        BottomTab.values().forEach { tab ->
            val selected = currentTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(imageVector = tab.icon, contentDescription = tab.title)
                },
                label = {
                    Text(text = tab.title, style = Typography.labelSmall)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ElectricBlue,
                    selectedTextColor = ElectricBlue,
                    indicatorColor = AppBlack,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                )
            )
        }
    }
}
