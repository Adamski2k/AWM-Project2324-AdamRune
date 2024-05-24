package com.janssensadam.takenbeheer.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.janssensadam.takenbeheer.network.Group
import com.janssensadam.takenbeheer.network.GroupsResponse
import com.janssensadam.takenbeheer.network.LoginRequest
import com.janssensadam.takenbeheer.network.RetrofitClient
import com.janssensadam.takenbeheer.network.Task
import com.janssensadam.takenbeheer.network.TasksResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TakenScreen(username: String, password: String) {
    var tasks by remember { mutableStateOf<List<Task>>(emptyList()) }
    var groups by remember { mutableStateOf<List<Group>>(emptyList()) }
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        fetchTasks { fetchedTasks ->
            tasks = fetchedTasks
        }
        fetchGroups(username, password) { fetchedGroups ->
            groups = fetchedGroups
        }
    }

    Scaffold(
        topBar = {
            CenteredTopAppBar(
                title = {
                    Text(
                        "Uw taken",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Taak Toevoegen")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(innerPadding)
        ) {
            items(tasks) { task ->
                TaskItem(task = task)
            }
        }

        if (showDialog) {
            AddTaskDialog(
                groups = groups,
                onDismiss = { showDialog = false },
                onTaskAdded = {
                    fetchTasks { fetchedTasks ->
                        tasks = fetchedTasks
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenteredTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    colors: TopAppBarColors = TopAppBarDefaults.centerAlignedTopAppBarColors()
) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        TopAppBar(
            title = title,
            colors = colors,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
fun TaskItem(task: Task) {
    val datetimeParts = task.datetime.split(" ")
    val date = datetimeParts.getOrNull(0) ?: "Onbekende datum"
    val time = datetimeParts.getOrNull(1) ?: "Onbekende tijd"

    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFBBDEFB)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            Text(
                text = "${task.taskname}",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            )
            Text(
                text = "Gemaakt op $date om $time.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 18.sp
                )
            )
            Text(
                text = "Status: ${task.status}",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 18.sp
                )
            )
            Text(
                text = "Deze taak behoort tot ${task.group_name}.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 18.sp
                )
            )
        }
    }
}

private fun fetchTasks(onTasksFetched: (List<Task>) -> Unit) {
    val apiService = RetrofitClient.apiService
    val call = apiService.getTasks()

    call.enqueue(object : Callback<TasksResponse> {
        override fun onResponse(call: Call<TasksResponse>, response: Response<TasksResponse>) {
            if (response.isSuccessful) {
                val tasksResponse = response.body()
                if (tasksResponse != null) {
                    onTasksFetched(tasksResponse.data ?: emptyList())
                }
            }
        }

        override fun onFailure(call: Call<TasksResponse>, t: Throwable) {
            // Handle failure
        }
    })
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