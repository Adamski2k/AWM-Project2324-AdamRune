package com.janssensadam.takenbeheer.screens

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import androidx.navigation.NavController
import com.janssensadam.takenbeheer.network.fetchProfileImage
import com.janssensadam.takenbeheer.network.uploadProfileImage
import com.janssensadam.takenbeheer.models.LoginViewModel
import com.yalantis.ucrop.UCrop
import java.io.ByteArrayOutputStream
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun ProfileScreen(navController: NavController, loginViewModel: LoginViewModel) {

    val username = loginViewModel.username ?: ""
    val password = loginViewModel.password ?: ""

    var profileImage by remember { mutableStateOf<String?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(username) {
        fetchProfileImage(context, username,
            onSuccess = { image ->
                profileImage = image
            },
            onFailure = { error ->
                Log.e("ProfileScreen", "Failed to fetch profile image: $error")
            }
        )
    }

    val cropImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val resultUri = UCrop.getOutput(result.data!!)
            resultUri?.let { uri ->
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    val selectedImage = BitmapFactory.decodeStream(inputStream)
                    uploadCroppedImage(selectedImage, username, context) { newProfileImage ->
                        profileImage = newProfileImage // Update de profielfoto direct na het uploaden
                    }
                }
            }
        } else if (result.resultCode == Activity.RESULT_CANCELED) {
            val cropError = UCrop.getError(result.data!!)
            Log.e("ProfileScreen", "Crop error: ${cropError?.message}")
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            val destinationUri = Uri.fromFile(File(context.cacheDir, "cropped_${System.currentTimeMillis()}.jpg"))
            val cropIntent = UCrop.of(it, destinationUri)
                .withAspectRatio(1f, 1f)
                .getIntent(context)
            cropImageLauncher.launch(cropIntent)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            selectedImageUri?.let {
                val destinationUri = Uri.fromFile(File(context.cacheDir, "cropped_${System.currentTimeMillis()}.jpg"))
                val cropIntent = UCrop.of(it, destinationUri)
                    .withAspectRatio(1f, 1f)
                    .getIntent(context)
                cropImageLauncher.launch(cropIntent)
            }
        }
    }

    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)
    val storagePermissionsState = rememberMultiplePermissionsState(
        listOf(
            android.Manifest.permission.READ_EXTERNAL_STORAGE,
            android.Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "User Info",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Profile image
            profileImage?.let {
                val imageBytes = android.util.Base64.decode(it, android.util.Base64.DEFAULT)

                // Handle potential decoding error
                val bitmap = try {
                    BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                } catch (e: Exception) {
                    // Log or show placeholder image
                    Log.e("ProfileScreen", "Error decoding profile image", e)
                    null
                }

                bitmap?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(Color.Gray)
                    )
                } ?: run {
                    // Placeholder for profile image
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(Color.Gray)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // User name
            Text(
                text = username,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Button to show completed tasks
            Button(
                onClick = {
                    navController.navigate("overzicht/$username/$password")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Toon uw afgewerkte taken")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Button to upload profile image
            Button(
                onClick = {
                    showDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Upload profielfoto")
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text(text = "Kies een optie") },
                text = { Text("Selecteer een foto uit uw galerij of maak een nieuwe foto met uw camera.") },
                confirmButton = {
                    Button(
                        onClick = {
                            showDialog = false
                            if (storagePermissionsState.allPermissionsGranted) {
                                imagePickerLauncher.launch("image/*")
                            } else {
                                storagePermissionsState.launchMultiplePermissionRequest()
                            }
                        }
                    ) {
                        Text("Galerij")
                    }
                },
                dismissButton = {
                    Button(
                        onClick = {
                            showDialog = false
                            if (cameraPermissionState.status.isGranted) {
                                val file = File(context.cacheDir, "camera_${System.currentTimeMillis()}.jpg")
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                selectedImageUri = uri
                                cameraLauncher.launch(uri)
                            } else {
                                cameraPermissionState.launchPermissionRequest()
                            }
                        }
                    ) {
                        Text("Camera")
                    }
                }
            )
        }
    }
}

fun uploadCroppedImage(bitmap: Bitmap, username: String, context: Context, onSuccess: (String) -> Unit) {
    val outputStream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
    val byteArray = outputStream.toByteArray()
    val base64String = android.util.Base64.encodeToString(byteArray, android.util.Base64.DEFAULT)

    uploadProfileImage(context, username, base64String,
        onSuccess = {
            onSuccess(base64String) // Roep de callback aan met de nieuwe profielfoto
        },
        onFailure = { error ->
            Log.e("ProfileScreen", "Failed to upload profile image: $error")
        }
    )
}