package com.janssensadam.takenbeheer.screens

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.janssensadam.takenbeheer.models.GroepenViewModel
import com.janssensadam.takenbeheer.network.Group
import com.janssensadam.takenbeheer.network.GroupsResponse
import com.janssensadam.takenbeheer.network.LoginRequest
import com.janssensadam.takenbeheer.network.RetrofitClient
import com.janssensadam.takenbeheer.network.addUserToGroup
import com.janssensadam.takenbeheer.network.createGroup
import com.janssensadam.takenbeheer.network.updateGroupName
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroepenScreen(username: String, password: String) {
    val groepenViewModel: GroepenViewModel = viewModel()

    var showDialog by remember { mutableStateOf(false) }
    var selectedGroup by remember { mutableStateOf<Group?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    val groups = groepenViewModel.groups

    LaunchedEffect(Unit) {
        fetchGroups(username, password) { fetchedGroups ->
            groepenViewModel.updateGroups(fetchedGroups)
        }
    }

    Scaffold(
        topBar = {
            CenteredTopAppBar(
                title = {
                    Text(
                        "Groepen",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        )
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Groep Toevoegen")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(innerPadding)
        ) {
            items(groups) { group ->
                GroupItem(
                    group = group,
                    onClick = {
                        selectedGroup = group
                        showEditDialog = false
                    },
                    onLongClick = {
                        selectedGroup = group
                        showEditDialog = true
                    }
                )
            }
        }

        if (showDialog) {
            AddGroupDialog(
                username = username,
                onDismiss = { showDialog = false },
                onGroupAdded = { newGroup ->
                    groepenViewModel.addGroup(newGroup)
                }
            )
        }

        if (showEditDialog) {
            selectedGroup?.let { group ->
                EditGroupDialog(
                    group = group,
                    onDismiss = { showEditDialog = false },
                    onGroupUpdated = { updatedGroup ->
                        groepenViewModel.updateGroups(
                            groups.map {
                                if (it.groep_id == updatedGroup.groep_id) updatedGroup else it
                            }
                        )
                    }
                )
            }
        }

        selectedGroup?.let { group ->
            AddUserToGroupDialog(
                group = group,
                onDismiss = { selectedGroup = null },
                onUserAdded = { username ->
                    groepenViewModel.updateGroups(groups) // Update groups as necessary
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GroupItem(group: Group, onClick: () -> Unit, onLongClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .combinedClickable(
                onClick = {
                    onClick()
                },
                onLongClick = {
                    onLongClick()
                }
            )
    ) {
        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = group.name,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 20.sp
                    )
                )
            }
        }
    }
}

@Composable
fun AddGroupDialog(
    username: String,
    onDismiss: () -> Unit,
    onGroupAdded: (Group) -> Unit
) {
    var groupName by remember { mutableStateOf("") }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                if (groupName.isNotBlank()) {
                    createGroup(context, groupName, username,
                        onSuccess = {
                            val newGroup = Group(name = groupName, groep_id = 0) // Adjust as necessary
                            onGroupAdded(newGroup)
                            onDismiss()
                            Toast.makeText(context, "Groep succesvol toegevoegd", Toast.LENGTH_SHORT).show()
                        },
                        onFailure = { errorMessage ->
                            Log.e("AddGroupDialog", "Failed to create group: $errorMessage")
                            Toast.makeText(context, "Fout bij toevoegen van groep: $errorMessage", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }) {
                Text("Bevestigen")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Annuleren")
            }
        },
        title = { Text("Nieuwe Groep Toevoegen") },
        text = {
            Column {
                TextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Groep Naam") }
                )
            }
        }
    )
}

@Composable
fun EditGroupDialog(
    group: Group,
    onDismiss: () -> Unit,
    onGroupUpdated: (Group) -> Unit
) {
    var groupName by remember { mutableStateOf(group.name) }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                if (groupName.isNotBlank()) {
                    updateGroupName(context, group.groep_id, groupName,
                        onSuccess = {
                            val updatedGroup = group.copy(name = groupName)
                            onGroupUpdated(updatedGroup)
                            onDismiss()
                            Toast.makeText(context, "Groepsnaam succesvol gewijzigd", Toast.LENGTH_SHORT).show()
                        },
                        onFailure = { errorMessage ->
                            Log.e("EditGroupDialog", "Failed to update group: $errorMessage")
                            Toast.makeText(context, "Fout bij wijzigen van groep: $errorMessage", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }) {
                Text("Bevestigen")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Annuleren")
            }
        },
        title = { Text("Groepsnaam Wijzigen") },
        text = {
            Column {
                TextField(
                    value = groupName,
                    onValueChange = { groupName = it },
                    label = { Text("Groep Naam") }
                )
            }
        }
    )
}

@Composable
fun AddUserToGroupDialog(
    group: Group,
    onDismiss: () -> Unit,
    onUserAdded: (String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                if (username.isNotBlank()) {
                    addUserToGroup(context, group.groep_id, username,
                        onSuccess = {
                            onUserAdded(username)
                            onDismiss()
                            Toast.makeText(context, "Gebruiker succesvol toegevoegd", Toast.LENGTH_SHORT).show()
                        },
                        onFailure = { errorMessage ->
                            Log.e("AddUserToGroupDialog", "Failed to add user to group: $errorMessage")
                            Toast.makeText(context, errorMessage, Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }) {
                Text("Bevestigen")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Annuleren")
            }
        },
        title = { Text("Gebruiker Toevoegen aan Groep") },
        text = {
            Column {
                TextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Gebruikersnaam") }
                )
            }
        }
    )
}

private fun fetchGroups(username: String, password: String, onGroupsFetched: (List<Group>) -> Unit) {
    val apiService = RetrofitClient.apiService
    val call = apiService.getGroups(LoginRequest(username = username, password = password))

    call.enqueue(object : Callback<GroupsResponse> {
        override fun onResponse(call: Call<GroupsResponse>, response: Response<GroupsResponse>) {
            if (response.isSuccessful) {
                val groupsResponse = response.body()
                if (groupsResponse != null && groupsResponse.success) {
                    onGroupsFetched(groupsResponse.groups ?: emptyList())
                }
            }
        }

        override fun onFailure(call: Call<GroupsResponse>, t: Throwable) {
            // Handle failure
        }
    })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenteredTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    colors: TopAppBarColors = TopAppBarDefaults.centerAlignedTopAppBarColors()
) {
    TopAppBar(
        title = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                title()
            }
        },
        colors = colors,
        modifier = modifier
    )
}