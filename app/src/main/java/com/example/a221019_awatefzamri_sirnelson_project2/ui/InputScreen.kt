package ui

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import data.Action
import viewmodel.ActionViewModel

// Screen for reviewing and editing a custom action before saving
@Composable
fun InputScreen(navController: NavController, viewModel: ActionViewModel) {
    // Detect screen orientation for responsive layout
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Get selected action from ViewModel
    val selectedAction = viewModel.selectedAction

    // Editable form fields that survive rotation
    var editableName by rememberSaveable { mutableStateOf(selectedAction?.name ?: "") }
    var editableDescription by rememberSaveable { mutableStateOf("") }
    var selectedImageUri by rememberSaveable { mutableStateOf<String?>(null) }
    var capturedImageBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Landscape layout: header and form side by side
    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primary)
                .statusBarsPadding()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            InputHeader(
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxHeight(),
                title = "Action Details",
                subtitle = "Review and edit the selected action before logging it"
            )

            InputForm(
                modifier = Modifier.weight(0.6f),
                editableName = editableName,
                onNameChange = { editableName = it },
                editableDescription = editableDescription,
                onDescriptionChange = { editableDescription = it },
                selectedImageUri = selectedImageUri,
                onImageSelected = { selectedImageUri = it },
                capturedImageBitmap = capturedImageBitmap,
                onImageCaptured = { capturedImageBitmap = it },
                onBack = { navController.popBackStack() },
                onConfirm = {
                    // Save action only when required fields are filled
                    if (editableName.isNotBlank()) {
                        viewModel.addAction(
                            Action(
                                name = editableName,
                                category = selectedAction?.category ?: "Manual",
                                description = if (editableDescription.trim().isEmpty()) "Custom action entered manually" else editableDescription,
                                imageUri = selectedImageUri ?: if (capturedImageBitmap != null) "camera_photo_captured" else null
                            )
                        )
                        navController.popBackStack()
                    }
                }
            )
        }
    // Portrait layout: header above form
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primary)
                .statusBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {
            InputHeader(
                modifier = Modifier.fillMaxWidth(),
                title = "Action Details",
                subtitle = "Review and edit the selected action before logging it"
            )

            Spacer(modifier = Modifier.height(16.dp))

            InputForm(
                modifier = Modifier.fillMaxWidth(),
                editableName = editableName,
                onNameChange = { editableName = it },
                editableDescription = editableDescription,
                onDescriptionChange = { editableDescription = it },
                selectedImageUri = selectedImageUri,
                onImageSelected = { selectedImageUri = it },
                capturedImageBitmap = capturedImageBitmap,
                onImageCaptured = { capturedImageBitmap = it },
                onBack = { navController.popBackStack() },
                onConfirm = {
                    // Save action only when required fields are filled
                    if (editableName.isNotBlank()) {
                        viewModel.addAction(
                            Action(
                                name = editableName,
                                category = selectedAction?.category ?: "Manual",
                                description = if (editableDescription.trim().isEmpty()) "Custom action entered manually" else editableDescription,
                                imageUri = selectedImageUri ?: if (capturedImageBitmap != null) "camera_photo_captured" else null
                            )
                        )
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}

// Header card for the input screen
@Composable
private fun InputHeader(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String
) {
    Column(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(20.dp)
            )
            .border(1.dp, Color(0xFFE3EBCB), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

// Form section for editing action details
@Composable
private fun InputForm(
    modifier: Modifier = Modifier,
    editableName: String,
    onNameChange: (String) -> Unit,
    editableDescription: String,
    onDescriptionChange: (String) -> Unit,
    selectedImageUri: String?,
    onImageSelected: (String) -> Unit,
    capturedImageBitmap: Bitmap?,
    onImageCaptured: (Bitmap) -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            onImageSelected(uri.toString())
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            onImageCaptured(bitmap)
        }
    }

    Column(modifier = modifier) {
        // Action name field
        OutlinedTextField(
            value = editableName,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Action name") },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.tertiary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
                cursorColor = MaterialTheme.colorScheme.tertiary
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Action description field
        OutlinedTextField(
            value = editableDescription,
            onValueChange = onDescriptionChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Description") },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.tertiary,
                unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
                cursorColor = MaterialTheme.colorScheme.tertiary
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Photo evidence section for Project 2 camera/gallery integration
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp)
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(16.dp)
        ) {
            Text(
                text = "Photo Evidence",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = when {
                    capturedImageBitmap != null -> "Photo captured using camera"
                    selectedImageUri != null -> "Photo selected from gallery"
                    else -> "No photo selected yet"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (capturedImageBitmap != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Image(
                    bitmap = capturedImageBitmap.asImageBitmap(),
                    contentDescription = "Captured photo preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        cameraLauncher.launch(null)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Take Photo")
                }

                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch("image/*")
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Choose Gallery")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Back and confirm buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Text(
                    text = "Back",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFE3EBCB)
                )
            ) {
                Text(
                    text = "Confirm Action",
                    color = Color(0xFF243019)
                )
            }
        }
    }
}