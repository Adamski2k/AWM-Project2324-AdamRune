package com.janssensadam.takenbeheer.screens

import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.janssensadam.takenbeheer.network.Group
import com.janssensadam.takenbeheer.network.GroupsResponse
import com.janssensadam.takenbeheer.network.LoginRequest
import com.janssensadam.takenbeheer.network.RetrofitClient
import com.janssensadam.takenbeheer.network.Task
import com.janssensadam.takenbeheer.network.TasksResponse
import com.janssensadam.takenbeheer.network.UpdateTaskStatusRequest
import com.janssensadam.takenbeheer.network.fetchProfileImage
import androidx.lifecycle.viewmodel.compose.viewModel
import com.janssensadam.takenbeheer.models.TakenViewModel
import com.janssensadam.takenbeheer.ui.theme.BodyLarge18
import com.janssensadam.takenbeheer.ui.theme.BodyLargeBold20
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Locale

// Status Colors
val ToDoColor = Color(0xFFc44949)
val DoingColor = Color(0xFFCC8400)

fun getStatusColor(status: String): Color {
    return when (status) {
        "doing" -> DoingColor
        "to do" -> ToDoColor
        else -> Color.Black // Default color for when the status is UNKNOWN.
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TakenScreen(username: String, password: String) {
    LocalContext.current
    val takenViewModel: TakenViewModel = viewModel()

    var groups by remember { mutableStateOf<List<Group>>(emptyList()) }
    var showDialog by remember { mutableStateOf(false) }
    var profileImage by remember { mutableStateOf<String?>(null) }

    val tasks = takenViewModel.tasks

    LaunchedEffect(Unit) {
        fetchTasks { fetchedTasks ->
            takenViewModel.updateTasks(fetchedTasks)
        }
        fetchGroups(username, password) { fetchedGroups ->
            groups = fetchedGroups
        }
        fetchProfileImage(username, onSuccess = { image ->
            profileImage = image
        },
            onFailure = { error ->
                Log.e("TakenScreen", "Failed to fetch profile image: $error")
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
                        "Uw taken",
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
                TaskItem(task = task) { task, newStatus ->
                    updateTaskStatus(task.task_id, newStatus) { success ->
                        if (success) {
                            fetchTasks { fetchedTasks ->
                                takenViewModel.updateTasks(fetchedTasks)
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AddTaskDialog(
                groups = groups,
                onDismiss = { showDialog = false },
                onTaskAdded = {
                    fetchTasks { fetchedTasks ->
                        takenViewModel.updateTasks(fetchedTasks)
                    }
                }
            )
        }
    }
}

private fun updateTaskStatus(taskId: Int, statusId: Int, onResult: (Boolean) -> Unit) {
    val request = UpdateTaskStatusRequest(taskId, statusId)
    RetrofitClient.apiService.updateTaskStatus(request).enqueue(object : Callback<ResponseBody> {
        override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
            onResult(response.isSuccessful)
        }

        override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
            onResult(false)
        }
    })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CenteredTopAppBar(
    username: String,
    profileImage: String?,
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    colors: TopAppBarColors = TopAppBarDefaults.centerAlignedTopAppBarColors()
) {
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
                    title()
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .padding(end = 16.dp) // Padding toegevoegd aan de profielfoto en naam
                ) {
                    if (profileImage != null) {
                        val imageBytes = Base64.decode(profileImage, Base64.DEFAULT)
                        val bitmap = try {
                            BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                        } catch (e: Exception) {
                            Log.e("TakenScreen", "Error decoding profile image", e)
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
        },
        colors = colors,
        modifier = modifier
    )
}

// functie voor datums
fun formatDate(dateString: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val formatter = SimpleDateFormat("dd MMMM yyyy", Locale("nl"))
        val date = parser.parse(dateString)
        if (date != null) formatter.format(date) else "Onbekende datum"
    } catch (e: Exception) {
        "Onbekende datum"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskItem(task: Task, onStatusChange: (Task, Int) -> Unit) {
    val (showDialog, setShowDialog) = remember { mutableStateOf(false) }

    val statusColor = getStatusColor(task.status)

    // Splits de datetime in datum en tijd
    val datetimeParts = task.datetime.split(" ")
    val date = formatDate(datetimeParts.getOrNull(0) ?: "Onbekende datum")
    val timeParts = datetimeParts.getOrNull(1)?.split(":") ?: listOf("Onbekende tijd")
    val time = if (timeParts.size >= 2) "${timeParts[0]}u${timeParts[1]}" else "Onbekende tijd"

    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF202A44)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { setShowDialog(true) }
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            Text(
                text = task.taskname,
                style = BodyLargeBold20.copy(color = statusColor)
            )
            Text(
                text = "Gemaakt op $date om $time.",
                style = BodyLarge18.copy(color = Color.White)
            )
            Text(
                text = "Status: ${task.status}",
                style = BodyLarge18.copy(color = Color.White)
            )
            Text(
                text = "Deze taak behoort tot ${task.group_name}.",
                style = BodyLarge18.copy(color = Color.White)
            )
        }
    }

    if (showDialog) {
        StatusChangeDialog(
            task = task,
            onDismiss = { setShowDialog(false) },
            onStatusChange = { newStatus ->
                onStatusChange(task, newStatus)
            }
        )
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

@Composable
fun StatusChangeDialog(
    task: Task,
    onDismiss: () -> Unit,
    onStatusChange: (Int) -> Unit
) {
    val statusOptions = listOf("To Do", "Doing", "Done")
    val statusIds = listOf(1, 2, 3)
    var selectedStatus by remember { mutableIntStateOf(task.status_id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                onStatusChange(selectedStatus)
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
        title = { Text("Wijzig status van ${task.taskname}") },
        text = {
            Column {
                statusOptions.forEachIndexed { index, status ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedStatus = statusIds[index]
                            }
                            .padding(8.dp)
                    ) {
                        RadioButton(
                            selected = selectedStatus == statusIds[index],
                            onClick = { selectedStatus = statusIds[index] }
                        )
                        Text(status, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        }
    )
}