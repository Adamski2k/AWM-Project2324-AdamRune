package com.janssensadam.takenbeheer.screens

import android.graphics.BitmapFactory
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.janssensadam.takenbeheer.network.Group
import com.janssensadam.takenbeheer.network.GroupsResponse
import com.janssensadam.takenbeheer.network.LoginRequest
import com.janssensadam.takenbeheer.network.RetrofitClient
import com.janssensadam.takenbeheer.network.createGroup
import com.janssensadam.takenbeheer.network.fetchProfileImage
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroepenScreen(username: String, password: String) {
    var showDialog by remember { mutableStateOf(false) }
    var groups by remember { mutableStateOf<List<Group>>(emptyList()) }
    var profileImage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        Log.d("GroepenScreen", "Fetching groups for user: $username")
        fetchGroups(username, password) { fetchedGroups ->
            Log.d("GroepenScreen", "Fetched groups: $fetchedGroups")
            groups = fetchedGroups
        }
        fetchProfileImage(context, username,
            onSuccess = { image ->
                profileImage = image
            },
            onFailure = { error ->
                Log.e("GroepenScreen", "Failed to fetch profile image: $error")
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Text(
                                "Je groepen",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp
                                )
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .padding(end = 16.dp) // Padding toegevoegd aan de profielfoto en naam
                        ) {
                            if (profileImage != null) {
                                val imageBytes = android.util.Base64.decode(profileImage, android.util.Base64.DEFAULT)
                                val bitmap = try {
                                    BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                                } catch (e: Exception) {
                                    Log.e("GroepenScreen", "Error decoding profile image", e)
                                    null
                                }
                                bitmap?.let {
                                    Image(
                                        bitmap = it.asImageBitmap(),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(Color.Gray)
                                    )
                                }
                            }
                            Text(
                                text = username,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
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
