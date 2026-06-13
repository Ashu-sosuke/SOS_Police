package com.astrasos.police

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.astrasos.police.data.local.SessionManager
import com.astrasos.police.data.remote.SupabaseClientProvider
import com.astrasos.police.data.repository.IncidentRepository
import com.astrasos.police.ui.auth.AuthScreen
import com.astrasos.police.ui.auth.AuthViewModel
import com.astrasos.police.ui.cases.CaseDetailScreen
import com.astrasos.police.ui.cases.CasesScreen
import com.astrasos.police.ui.cases.CasesViewModel
import com.astrasos.police.ui.components.AstraBottomBar
import com.astrasos.police.ui.components.BottomTab
import com.astrasos.police.ui.map.RouteScreen
import com.astrasos.police.ui.notifications.NotificationsScreen
import com.astrasos.police.ui.profile.ProfileScreen
import com.astrasos.police.ui.theme.AstraPoliceTheme
import com.astrasos.police.ui.theme.AppBlack
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        val sessionManager = SessionManager(this)
        val repository = IncidentRepository()
        
        val initialToken = runBlocking { sessionManager.sessionToken.first() }
        val startDestination = if (initialToken != null) "main" else "auth"

        setContent {
            AstraPoliceTheme {
                val navController = rememberNavController()
                
                NavHost(navController = navController, startDestination = startDestination) {
                    composable("auth") {
                        val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(sessionManager))
                        AuthScreen(
                            viewModel = authViewModel,
                            onNavigateToMain = {
                                navController.navigate("main") {
                                    popUpTo("auth") { inclusive = true }
                                }
                            }
                        )
                    }
                    
                    composable("main") {
                        MainScreen(navController, sessionManager, repository)
                    }
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    rootNavController: androidx.navigation.NavController,
    sessionManager: SessionManager,
    repository: IncidentRepository
) {
    val navController = rememberNavController()
    var currentTab by remember { mutableStateOf(BottomTab.CASES) }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        bottomBar = {
            AstraBottomBar(
                currentTab = currentTab,
                onTabSelected = { tab ->
                    currentTab = tab
                    val route = when (tab) {
                        BottomTab.CASES -> "cases"
                        BottomTab.PROFILE -> "profile"
                    }
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        },
        containerColor = AppBlack
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            NavHost(navController = navController, startDestination = "cases") {
                composable("cases") {
                    val casesViewModel: CasesViewModel = viewModel(factory = CasesViewModelFactory(repository))
                    CasesScreen(
                        viewModel = casesViewModel,
                        onNavigateToDetail = { id -> navController.navigate("case_detail/$id") },
                        onNavigateToMap = { id -> navController.navigate("route/$id") },
                        onNavigateToNotifications = { navController.navigate("notifications") }
                    )
                }
                
                composable("profile") {
                    ProfileScreen(
                        onLogout = {
                            coroutineScope.launch {
                                sessionManager.clearSession()
                                SupabaseClientProvider.client.auth.signOut()
                                rootNavController.navigate("auth") {
                                    popUpTo("main") { inclusive = true }
                                }
                            }
                        }
                    )
                }
                
                composable(
                    route = "case_detail/{incidentId}",
                    arguments = listOf(navArgument("incidentId") { type = NavType.StringType }),
                    deepLinks = listOf(navDeepLink { uriPattern = "astrapolice://case/{incidentId}" })
                ) {
                    val incidentId = it.arguments?.getString("incidentId") ?: ""
                    val caseDetailViewModel: com.astrasos.police.ui.cases.CaseDetailViewModel = viewModel(
                        factory = CaseDetailViewModelFactory(incidentId, repository)
                    )
                    CaseDetailScreen(
                        viewModel = caseDetailViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToMap = { id -> navController.navigate("route/$id") }
                    )
                }
                
                composable(
                    route = "route/{incidentId}",
                    arguments = listOf(navArgument("incidentId") { type = NavType.StringType })
                ) {
                    val incidentId = it.arguments?.getString("incidentId") ?: ""
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val routeViewModel: com.astrasos.police.ui.map.RouteViewModel = viewModel(
                        factory = RouteViewModelFactory(incidentId, repository, context)
                    )
                    RouteScreen(
                        viewModel = routeViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
                
                composable("notifications") {
                    val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as android.app.Application
                    val notificationsViewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.astrasos.police.ui.notifications.NotificationsViewModel>(
                        factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory(app)
                    )
                    NotificationsScreen(
                        viewModel = notificationsViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToCase = { id -> navController.navigate("case_detail/$id") }
                    )
                }
            }
        }
    }
}