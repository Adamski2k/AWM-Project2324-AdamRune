package com.janssensadam.takenbeheer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Task
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.janssensadam.takenbeheer.models.LoginViewModel
import com.janssensadam.takenbeheer.models.performLogin
import com.janssensadam.takenbeheer.screens.GroepenScreen
import com.janssensadam.takenbeheer.screens.LoginScreen
import com.janssensadam.takenbeheer.screens.OverzichtScreen
import com.janssensadam.takenbeheer.screens.ProfileScreen
import com.janssensadam.takenbeheer.screens.TakenScreen
import com.janssensadam.takenbeheer.ui.theme.TakenBeheerTheme

data class NavigatieItem(val route: String, val label: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val loginViewModel: LoginViewModel = viewModel()
            TakenBeheerApp(loginViewModel)
        }
    }
}

@Composable
fun TakenBeheerApp(loginViewModel: LoginViewModel) {
    TakenBeheerTheme {
        val navController = rememberNavController()
        var loginResultaat by remember { mutableStateOf<Pair<Boolean, String?>?>(null) }

        Scaffold(
            bottomBar = {
                if (loginResultaat?.first == true) {
                    BottomNavigationBar(navController, loginViewModel)
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                NavHost(navController = navController, startDestination = "login") {
                    composable("login") {
                        LoginScreen { username, password ->
                            performLogin(username, password) { success, message ->
                                loginResultaat = Pair(success, message)
                                if (success) {
                                    loginViewModel.setLoginDetails(username, password)
                                    navController.navigate("groepen/$username/$password") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }
                            }
                        }
                    }
                    composable(
                        route = "groepen/{username}/{password}",
                        arguments = listOf(
                            navArgument("username") { type = NavType.StringType },
                            navArgument("password") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val username = backStackEntry.arguments?.getString("username") ?: ""
                        val password = backStackEntry.arguments?.getString("password") ?: ""
                        GroepenScreen(username, password)
                    }
                    composable(
                        route = "taken/{username}/{password}",
                        arguments = listOf(
                            navArgument("username") { type = NavType.StringType },
                            navArgument("password") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val username = backStackEntry.arguments?.getString("username") ?: ""
                        val password = backStackEntry.arguments?.getString("password") ?: ""
                        TakenScreen(username, password)
                    }
                    composable(
                        route = "overzicht/{username}/{password}",
                        arguments = listOf(
                            navArgument("username") { type = NavType.StringType },
                            navArgument("password") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val username = backStackEntry.arguments?.getString("username") ?: ""
                        val password = backStackEntry.arguments?.getString("password") ?: ""
                        OverzichtScreen(username, password)
                    }
                    composable(
                        route = "profile/{username}",
                        arguments = listOf(
                            navArgument("username") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val username = backStackEntry.arguments?.getString("username") ?: ""
                        ProfileScreen(username)
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController, loginViewModel: LoginViewModel) {
    val items = listOf(
        NavigatieItem("groepen", "Groepen", Icons.Outlined.Groups),
        NavigatieItem("taken", "Taken", Icons.Outlined.Task),
        NavigatieItem("overzicht", "Overzicht", Icons.Filled.Dashboard),
        NavigatieItem("profile", "Profiel", Icons.Outlined.AccountCircle)
    )

    val huidigeRoute by navController.currentBackStackEntryAsState()

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(item.label) },
                selected = huidigeRoute?.destination?.route?.startsWith(item.route) == true,
                onClick = {
                    if (huidigeRoute?.destination?.route != item.route) {
                        val route = when (item.route) {
                            "groepen" -> {
                                val username = loginViewModel.username
                                val password = loginViewModel.password
                                if (username != null && password != null) {
                                    "groepen/$username/$password"
                                } else {
                                    "login"
                                }
                            }
                            "taken" -> {
                                val username = loginViewModel.username
                                val password = loginViewModel.password
                                if (username != null && password != null) {
                                    "taken/$username/$password"
                                } else {
                                    "login"
                                }
                            }
                            "overzicht" -> {
                                val username = loginViewModel.username
                                val password = loginViewModel.password
                                if (username != null && password != null) {
                                    "overzicht/$username/$password"
                                } else {
                                    "login"
                                }
                            }
                            "profile" -> {
                                val username = loginViewModel.username
                                if (username != null) {
                                    "profile/$username"
                                } else {
                                    "login"
                                }
                            }
                            else -> item.route
                        }
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationRoute!!) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}