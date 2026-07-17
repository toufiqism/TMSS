package com.banglatrac.tmss.presentation.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.banglatrac.tmss.R
import com.banglatrac.tmss.presentation.common.TmsLogoMark
import com.banglatrac.tmss.ui.theme.PillShape
import com.banglatrac.tmss.ui.theme.TmsDestructiveRed
import com.banglatrac.tmss.ui.theme.TmsDivider
import com.banglatrac.tmss.ui.theme.TmsGreen
import com.banglatrac.tmss.ui.theme.TmsGreenDark
import com.banglatrac.tmss.ui.theme.TmsGreenLight
import com.banglatrac.tmss.ui.theme.TmsLoginAccentGreen
import com.banglatrac.tmss.ui.theme.TmsSurfaceWhite
import com.banglatrac.tmss.ui.theme.TmsTextDark
import com.banglatrac.tmss.ui.theme.TmsTextMutedAlt
import kotlinx.coroutines.launch

private val honorifics = setOf("md", "md.", "mr", "mr.", "mrs", "mrs.", "ms", "ms.", "dr", "dr.")

private fun initialsOf(name: String): String {
    val words = name.split(" ").filter { it.isNotBlank() && it.lowercase() !in honorifics }
    return words.take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppShell(
    currentRoute: Route,
    userName: String?,
    userDesignation: String?,
    onNavigate: (Route) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    topBarTitle: @Composable () -> Unit = {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TmsLogoMark(badgeColor = TmsGreenLight, glyphColor = TmsGreen, size = 24.dp, cornerRadius = 7.dp)
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium,
                color = TmsTextDark
            )
        }
    },
    showNotificationBell: Boolean = true,
    content: @Composable () -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = TmsSurfaceWhite,
                modifier = Modifier.fillMaxWidth(0.82f).fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(TmsGreenDark, TmsGreen)))
                        .padding(24.dp)
                ) {
                    TmsLogoMark(
                        badgeColor = TmsSurfaceWhite.copy(alpha = 0.14f),
                        glyphColor = TmsLoginAccentGreen,
                        size = 26.dp,
                        cornerRadius = 8.dp
                    )
                    if (userName != null) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(TmsGreenLight, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initialsOf(userName),
                                    color = TmsGreen,
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = userName, style = MaterialTheme.typography.titleMedium, color = TmsSurfaceWhite)
                                if (userDesignation != null) {
                                    Text(
                                        text = userDesignation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TmsSurfaceWhite.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    DrawerItem(
                        icon = Icons.Default.Dashboard,
                        label = stringResource(R.string.nav_dashboard),
                        selected = currentRoute == Route.Dashboard,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onNavigate(Route.Dashboard)
                        }
                    )
                    DrawerItem(
                        icon = Icons.Default.Assignment,
                        label = stringResource(R.string.nav_my_requisition),
                        selected = currentRoute == Route.RequisitionList,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onNavigate(Route.RequisitionList)
                        }
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                HorizontalDivider(color = TmsDivider)
                Column(modifier = Modifier.padding(16.dp)) {
                    DrawerItem(
                        icon = Icons.AutoMirrored.Filled.Logout,
                        label = stringResource(R.string.nav_logout),
                        selected = false,
                        tint = TmsDestructiveRed,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onLogout()
                        }
                    )
                }
            }
        },
        modifier = modifier
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.nav_open_menu), tint = TmsTextDark)
                        }
                    },
                    title = topBarTitle,
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Person, contentDescription = stringResource(R.string.nav_profile), tint = TmsTextMutedAlt)
                        }
                        if (showNotificationBell) {
                            IconButton(onClick = {}) {
                                BadgedBox(badge = { Badge(containerColor = TmsDestructiveRed) { Text("0") } }) {
                                    Icon(Icons.Default.Notifications, contentDescription = stringResource(R.string.nav_notifications), tint = TmsTextMutedAlt)
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = TmsSurfaceWhite)
                )
            },
            containerColor = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxWidth()
        ) { innerPadding ->
            Column(modifier = Modifier.padding(innerPadding)) {
                content()
            }
        }
    }
}

@Composable
private fun DrawerItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = if (selected) TmsGreen else TmsTextMutedAlt
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (selected) TmsGreenLight else Color.Transparent, PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            color = if (selected) TmsTextDark else tint,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 14.5.sp
            )
        )
    }
}
