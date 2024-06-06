package com.janssensadam.takenbeheer.screens

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FractionalThreshold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.rememberSwipeableState
import androidx.compose.material.swipeable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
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
import com.janssensadam.takenbeheer.network.deleteGroup
import com.janssensadam.takenbeheer.network.fetchProfileImage
import com.janssensadam.takenbeheer.network.updateGroupName
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroepenScreen(username: String, password: String) {
    val groepenViewModel: GroepenViewModel = viewModel()

    var showDialog by remember { mutableStateOf(false) }
    var selectedGroup by remember { mutableStateOf<Group?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showAddUserDialog by remember { mutableStateOf(false) }
    var profileImage by remember { mutableStateOf<String?>(null) }
    val groups = groepenViewModel.groups

    LaunchedEffect(Unit) {
        fetchGroups(username, password) { fetchedGroups ->
            groepenViewModel.updateGroups(fetchedGroups)
        }
        fetchProfileImage(username, onSuccess = { image ->
            profileImage = image
        },
            onFailure = { error ->
                Log.e("OverzichtScreen", "Failed to fetch profile image: $error")
            }
        )
    }

    Scaffold(
        topBar = {
            CenteredTopAppBar(
                username = username,
                profileImage = profileImage,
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
                    onSwipeLeft = {
                        selectedGroup = group
                        showEditDialog = true
                        showAddUserDialog = false
                    },
                    onSwipeRight = {
                        selectedGroup = group
                        showAddUserDialog = true
                        showEditDialog = false
                    },
                    onDelete = {
                        deleteGroup(group.groep_id) { success ->
                            if (success) {
                                fetchGroups(username, password) { fetchedGroups ->
                                    groepenViewModel.updateGroups(fetchedGroups)
                                }
                            }
                        }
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

        if (showEditDialog && selectedGroup != null) {
            EditGroupDialog(
                group = selectedGroup!!,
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

        if (showAddUserDialog && selectedGroup != null) {
            AddUserToGroupDialog(
                group = selectedGroup!!,
                onDismiss = { showAddUserDialog = false },
                onUserAdded = { username ->
                    // Handle user added to group
                    fetchGroups(username, password) { fetchedGroups ->
                        groepenViewModel.updateGroups(fetchedGroups)
                    }
                }
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupItem(group: Group, onSwipeLeft: () -> Unit, onSwipeRight: () -> Unit, onDelete: () -> Unit) {
    var offsetX by remember { mutableStateOf(0f) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val maxSwipePx = with(density) { 300.dp.toPx() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .background(MaterialTheme.colorScheme.surface)
            .draggable(
                orientation = Orientation.Horizontal,
                state = rememberDraggableState { delta ->
                    offsetX += delta
                },
                onDragStopped = {
                    when {
                        offsetX > maxSwipePx / 2 -> {
                            onSwipeRight()
                        }
                        offsetX < -maxSwipePx / 2 -> {
                            onSwipeLeft()
                        }
                    }
                    offsetX = 0f
                }
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = {
                        showDeleteDialog = true
                    }
                )
            }
    ) {
        // Right swipe icon
        if (offsetX > 0) {
            Icon(
                imageVector = Icons.Default.PersonAdd,
                contentDescription = "Add User",
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp)
                    .graphicsLayer(alpha = minOf(1f, offsetX / maxSwipePx))
            )
        }

        // Left swipe icon
        if (offsetX < 0) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit Group",
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 16.dp)
                    .graphicsLayer(alpha = minOf(1f, -offsetX / maxSwipePx))
            )
        }

        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.roundToInt(), 0) },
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

    if (showDeleteDialog) {
        DeleteGroupDialog(
            group = group,
            onDismiss = { showDeleteDialog = false },
            onConfirm = onDelete
        )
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
                            val newGroup = Group(name = groupName, groep_id = 0)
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

@Composable
fun DeleteGroupDialog(
    group: Group,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                onConfirm()
                onDismiss()
            }) {
                Text("Bevestigen")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Annuleren")
            }
        },
        title = { Text("Groep verwijderen") },
        text = { Text("Weet je zeker dat je de groep '${group.name}' wilt verwijderen?") }
    )
}