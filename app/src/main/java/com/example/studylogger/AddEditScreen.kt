package com.example.studylogger

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun AddEditScreen(
    form: SessionForm,
    isFormValid: Boolean,
    onFormChange: (SessionForm) -> Unit,
    onAddPhotoClicked: () -> Unit,
    onCancelClicked: () -> Unit,
    onSaveClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    var moduleMenuOpen by remember { mutableStateOf(false) }
    var showErrors by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Module drop down
        Text(text = "Module")
        Box {
            OutlinedButton(onClick = { moduleMenuOpen = true }) {
                Text(text = form.module)
                Icon(imageVector = Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(
                expanded = moduleMenuOpen,
                onDismissRequest = { moduleMenuOpen = false }
            ) {
                modules.forEach { module ->
                    DropdownMenuItem(
                        text = { Text(module) },
                        onClick = {
                            onFormChange(form.copy(module = module))
                            moduleMenuOpen = false
                        }
                    )
                }
            }
        }

        // Title
        val titleError = showErrors && form.title.isBlank()
        OutlinedTextField(
            value = form.title,
            onValueChange = { onFormChange(form.copy(title = it)) },
            label = { Text("Title") },
            singleLine = true,
            isError = titleError,
            supportingText = {
                if (titleError) {
                    Text("Title can't be empty")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        // Minutes and date
        val minutesError = showErrors && (form.minutes.toIntOrNull() ?: 0) <= 0
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = form.minutes,
                onValueChange = { onFormChange(form.copy(minutes = it)) },
                label = { Text("Minutes") },
                singleLine = true,
                isError = minutesError,
                supportingText = {
                    if (minutesError) {
                        Text("Enter a number")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "Date: ${formatDate(form.date)}",
                modifier = Modifier.weight(1f)
            )
        }

        // Notes
        OutlinedTextField(
            value = form.notes,
            onValueChange = { onFormChange(form.copy(notes = it)) },
            label = { Text("Notes") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        // Photo
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SessionPhoto(
                photoPath = form.photoPath,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            OutlinedButton(onClick = onAddPhotoClicked) {
                Text(if (form.photoPath == null) "Add a photo" else "Retake photo")
            }
        }

        // Cancel and Save
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedButton(
                onClick = onCancelClicked,
                modifier = Modifier.weight(1f)
            ) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    if (isFormValid) {
                        onSaveClicked()
                    } else {
                        showErrors = true
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Save")
            }
        }
    }
}