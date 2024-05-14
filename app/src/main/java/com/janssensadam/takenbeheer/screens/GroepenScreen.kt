package com.janssensadam.takenbeheer.screens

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.janssensadam.takenbeheer.network.ApiService
import com.janssensadam.takenbeheer.network.Group
import com.janssensadam.takenbeheer.network.GroupsResponse
import com.janssensadam.takenbeheer.network.LoginRequest
import com.janssensadam.takenbeheer.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroepenScreen(username: String, password: String) {
    var showDialog by remember { mutableStateOf(false) }
    var groups by remember { mutableStateOf<List<Group>>(emptyList()) }

    LaunchedEffect(Unit) {
        fetchGroups(username, password) { fetchedGroups ->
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
            FloatingActionButton(onClick = { showDialog = true }) {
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
                Button(onClick = { /* Handle click */ }, modifier = Modifier.fillMaxWidth()) {
                    Text(groups[index].name)
                }
            }
        }
        if (showDialog) {
            MaakGroepAanDialog { showDialog = false }
        }
    }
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

@Composable
fun MaakGroepAanDialog(onDismiss: () -> Unit) {
    var groupName by remember { mutableStateOf("") }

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
                    onValueChange = { groupName = it },
                    label = { Text("Groepsnaam") }
                )
                Spacer(Modifier.height(20.dp))
                Button(onClick = onDismiss) {
                    Text("Aanmaken")
                }
            }
        }
    }
}