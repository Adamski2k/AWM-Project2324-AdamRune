package com.janssensadam.takenbeheer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.janssensadam.takenbeheer.ui.theme.TakenBeheerTheme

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
                composable("profile") { ProfileScreen() }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: androidx.navigation.NavHostController) {
    val items = listOf(
        "groepen" to "Groepen",
        "taken" to "Taken",
        "profile" to "Profile"
    )
    NavigationBar {
        items.forEach { (route, label) ->
            NavigationBarItem(
                icon = { Icon(Icons.Outlined.Favorite, contentDescription = null) },
                label = { Text(label) },
                selected = navController.currentBackStackEntry?.destination?.route == route,
                onClick = {
                    navController.navigate(route) {
                        navController.graph.startDestinationRoute?.let { startRoute ->
                            popUpTo(startRoute) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun GroepenScreen() {
    Text("WIP Groepen")
}

@Composable
fun TakenScreen() {
    Text("WIP Taken")
}

@Composable
fun ProfileScreen() {
    Text("WIP Profile")
}
