package com.janssensadam.takenbeheer

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Task
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.janssensadam.takenbeheer.models.performLogin
import com.janssensadam.takenbeheer.screens.LoginScreen
import com.janssensadam.takenbeheer.screens.GroepenScreen
import com.janssensadam.takenbeheer.screens.OverzichtScreen
import com.janssensadam.takenbeheer.screens.ProfileScreen
import com.janssensadam.takenbeheer.screens.TakenScreen
import com.janssensadam.takenbeheer.ui.theme.TakenBeheerTheme

data class NavigatieItem(val route: String, val label: String, val icon: ImageVector)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TakenBeheerApp()
        }
    }
}

@Composable
fun TakenBeheerApp() {
    TakenBeheerTheme {
        val navController = rememberNavController()
        var loginResultaat by remember { mutableStateOf<Pair<Boolean, String?>?>(null) }

        Scaffold(
            bottomBar = {
                if (loginResultaat?.first == true) {
                    BottomNavigationBar(navController)
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                NavHost(navController = navController, startDestination = "login") {
                    composable("login") {
                        LoginScreen { username, password ->
                            performLogin(username, password) { success, message ->
                                Log.d("TakenBeheer", "Login resultaat: $success, bericht: $message")
                                loginResultaat = Pair(success, message)
                                if (success) {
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
                    composable("taken") { TakenScreen() }
                    composable("overzicht") { OverzichtScreen() }
                    composable("profile") { ProfileScreen() }
                }
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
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
                selected = huidigeRoute?.destination?.route == item.route,
                onClick = {
                    if (huidigeRoute?.destination?.route != item.route) {
                        navController.navigate(item.route) {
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

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LoginScreen(onLogin: (String, String) -> Unit) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val username = "adam"
    val password = "adam"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        TextField(
            value = username,
            onValueChange = {},
            label = { Text("Gebruikersnaam") },
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
            enabled = false // Verhinderen dat de gebruiker de waarde kan wijzigen
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = password,
            onValueChange = {},
            label = { Text("Wachtwoord") },
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    onLogin(username, password)
                }
            ),
            enabled = false // Verhinderen dat de gebruiker de waarde kan wijzigen
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onLogin(username, password) }) {
            Text("Login")
        }
    }
}
