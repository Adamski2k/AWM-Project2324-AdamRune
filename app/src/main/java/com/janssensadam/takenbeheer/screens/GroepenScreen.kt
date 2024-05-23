package com.janssensadam.takenbeheer.screens

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.janssensadam.takenbeheer.network.ApiService
import com.janssensadam.takenbeheer.network.Group
import com.janssensadam.takenbeheer.network.GroupsResponse
import com.janssensadam.takenbeheer.network.LoginRequest
import com.janssensadam.takenbeheer.network.RetrofitClient
import com.janssensadam.takenbeheer.network.createGroup
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroepenScreen(username: String, password: String) {
    var showDialog by remember { mutableStateOf(false) }
    var groups by remember { mutableStateOf<List<Group>>(emptyList()) }

    LaunchedEffect(Unit) {
        Log.d("GroepenScreen", "Fetching groups for user: $username")
        fetchGroups(username, password) { fetchedGroups ->
            Log.d("GroepenScreen", "Fetched groups: $fetchedGroups")
            groups = fetchedGroups
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Je groepen") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                Log.d("GroepenScreen", "Floating action button clicked")
                showDialog = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Groep Toevoegen")
            }
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            items(groups.size) { index ->
                Button(onClick = {
                    Log.d("GroepenScreen", "Group clicked: ${groups[index].name}")
                }, modifier = Modifier.fillMaxWidth()) {
                    Text(groups[index].name)
                }
            }
        }
        if (showDialog) {
            Log.d("GroepenScreen", "Showing dialog to add group")
            MaakGroepAanDialog(
                username = username,
                onDismiss = {
                    Log.d("GroepenScreen", "Dialog dismissed")
                    showDialog = false
                },
                onGroupCreated = {
                    Log.d("GroepenScreen", "Group created, fetching groups again")
                    fetchGroups(username, password) { fetchedGroups ->
                        Log.d("GroepenScreen", "Fetched groups after creation: $fetchedGroups")
                        groups = fetchedGroups
                    }
                }
            )
        }
    }
}

private fun fetchGroups(username: String, password: String, onGroupsFetched: (List<Group>) -> Unit) {
    Log.d("fetchGroups", "Fetching groups for user: $username")
    val apiService = RetrofitClient.apiService
    val call = apiService.getGroups(LoginRequest(username = username, password = password))

    call.enqueue(object : Callback<GroupsResponse> {
        override fun onResponse(call: Call<GroupsResponse>, response: Response<GroupsResponse>) {
            Log.d("fetchGroups", "Response received: ${response.isSuccessful}")
            if (response.isSuccessful) {
                val groupsResponse = response.body()
                Log.d("fetchGroups", "Groups response: $groupsResponse")
                if (groupsResponse != null && groupsResponse.success) {
                    onGroupsFetched(groupsResponse.groups ?: emptyList())
                }
            } else {
                Log.e("fetchGroups", "Error response: ${response.errorBody()?.string()}")
            }
        }

        override fun onFailure(call: Call<GroupsResponse>, t: Throwable) {
            Log.e("fetchGroups", "Failed to fetch groups", t)
        }
    })
}

@Composable
fun MaakGroepAanDialog(
    username: String,
    onDismiss: () -> Unit,
    onGroupCreated: () -> Unit
) {
    var groupName by remember { mutableStateOf("") }
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = MaterialTheme.shapes.medium) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Nieuwe Groep Aanmaken")
                Spacer(Modifier.height(20.dp))
                OutlinedTextField(
                    value = groupName,
                    onValueChange = {
                        groupName = it
                        Log.d("MaakGroepAanDialog", "Group name changed: $groupName")
                    },
                    label = { Text("Groepsnaam") }
                )
                Spacer(Modifier.height(20.dp))
                Button(onClick = {
                    Log.d("MaakGroepAanDialog", "Create group button clicked")
                    createGroup(
                        context = context,
                        groupName = groupName,
                        username = username,
                        onSuccess = {
                            Log.d("MaakGroepAanDialog", "Group successfully created")
                            Toast.makeText(context, "Groep succesvol aangemaakt", Toast.LENGTH_SHORT).show()
                            onDismiss()
                            onGroupCreated()
                        },
                        onFailure = { errorMessage ->
                            Log.e("MaakGroepAanDialog", "Failed to create group: $errorMessage")
                            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    )
                }) {
                    Text("Aanmaken")
                }
            }
        }
    }
}