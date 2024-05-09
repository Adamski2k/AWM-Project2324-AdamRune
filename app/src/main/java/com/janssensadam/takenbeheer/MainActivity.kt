package com.janssensadam.takenbeheer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Task
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.janssensadam.takenbeheer.screens.GroepenScreen
import com.janssensadam.takenbeheer.screens.OverzichtScreen
import com.janssensadam.takenbeheer.screens.ProfileScreen
import com.janssensadam.takenbeheer.screens.TakenScreen
import com.janssensadam.takenbeheer.ui.theme.TakenBeheerTheme

data class NavigationItem(val route: String, val label: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TakenBeheerTheme {
                // A surface container using the 'background' color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TakenBeheer()
                }
            }
        }
    }
}

@Composable
fun TakenBeheer() {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = { BottomNavigationBar(navController) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(navController, startDestination = "groepen") {
                composable("groepen") { GroepenScreen() }
                composable("taken") { TakenScreen() }
                composable("overzicht") { OverzichtScreen() }
                composable("profile") { ProfileScreen() }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        NavigationItem("groepen", "Groepen", Icons.Outlined.Groups),
        NavigationItem("taken", "Taken", Icons.Outlined.Task),
        NavigationItem("overzicht", "Overzicht", Icons.Default.Dashboard),
        NavigationItem("profile", "Profile", Icons.Outlined.AccountCircle)
    )
    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(item.label) },
                selected = navController.currentBackStackEntry?.destination?.route == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        // Configuration for the navigation action
                        popUpTo(navController.graph.startDestinationRoute!!) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}