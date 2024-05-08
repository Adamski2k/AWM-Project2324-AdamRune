package com.janssensadam.takenbeheer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.janssensadam.takenbeheer.ui.theme.TakenBeheerTheme

// Data Classes
data class NavigationItem(val route: String, val label: String, val icon: ImageVector) // Navigation Item
data class Group(val id: Int, val name: String) // Group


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
        NavigationItem("groepen", "Groepen", Icons.Filled.Build),
        NavigationItem("taken", "Taken", Icons.Filled.Menu),
        NavigationItem("profile", "Profile", Icons.Filled.AccountCircle)
    )

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(item.label) },
                selected = navController.currentBackStackEntry?.destination?.route == item.route,
                onClick = {
                    navController.navigate(item.route) {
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

// WORDT ALLEMAAL NOG AANGEPAST - ADAM
@Composable
fun GroupItem(group: Group) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = group.name, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { /* TODO: Handle click */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Select")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { /* TODO: Handle click */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add User")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { /* TODO: Handle click */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Remove User")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { /* TODO: Handle click */ },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("View Tasks")
            }
        }
    }
}

@Composable
fun GroepenScreen() {
    // (TEMPORARY, IK MOET DE DATABASE EN PHPS NOG OPZETTEN IN KOTLIN) - ADAM
    val groups = remember { listOf(Group(1, "Groep 1"), Group(2, "Groep 2")) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(8.dp)
    ) {
        items(groups) { group ->
            GroupItem(group)
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun TakenScreen() {
    Text("WIP Taken")
}

@Composable
fun ProfileScreen() {
    Text("WIP Profile")
}
