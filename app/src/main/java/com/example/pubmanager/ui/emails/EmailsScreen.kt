package com.example.pubmanager.ui.emails

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pubmanager.R
import com.example.pubmanager.ui.common.CrudScaffold
import kotlinx.coroutines.launch

@Composable
fun EmailsScreen(
    emails: List<EmailUi>,
    onBackClick: () -> Unit,
    onSaveNewEmail: (String) -> Unit,
    onUpdateEmail: (Long, String) -> Unit,
    onDeleteEmailClick: (Long) -> Unit,
) {
    var isAdding by remember { mutableStateOf(false) }
    var newEmail by remember { mutableStateOf("") }

    var selectedEmailId by remember { mutableStateOf<Long?>(null) }

    var isEditMode by remember { mutableStateOf(false) }
    var editingEmailId by remember { mutableStateOf<Long?>(null) }

    var emailError by remember { mutableStateOf<String?>(null) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var pendingDeleteEmail by remember { mutableStateOf<EmailUi?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val txtTitle = stringResource(R.string.emails_title)
    val txtAddEmail = stringResource(R.string.add_email)
    val txtEmailUpdate = stringResource(R.string.email_update)
    val txtEmailAddress = stringResource(R.string.email_address)
    val txtUpdate = stringResource(R.string.update)
    val txtSave = stringResource(R.string.save)
    val txtCancel = stringResource(R.string.cancel)
    val txtDelete = stringResource(R.string.delete)
    val txtDeleteEmail = stringResource(R.string.delete_email)
    val txtDeleteEmailQuestion =
        stringResource(R.string.are_you_sure_you_want_to_delete_the_email)
    val txtYes = stringResource(R.string.yes)
    val txtNo = stringResource(R.string.no)

    val msgNoEmailForUpdate = stringResource(R.string.no_email_selected_for_update)
    val msgNoEmailForDelete = stringResource(R.string.no_email_selected_for_delete)
    val msgEmailAdded = stringResource(R.string.email_added_successfully)
    val msgEmailUpdated = stringResource(R.string.email_updated_successfully)
    val msgEmailDeleted = stringResource(R.string.email_deleted_successfully)
    val msgInvalidEmail = stringResource(R.string.invalid_email_address)
    val msgEmailRequired = stringResource(R.string.valid_email_must_be_filled_in)

    CrudScaffold(
        title = txtTitle,
        onBackClick = onBackClick,
        items = emails,
        selectedId = selectedEmailId,
        onSelectId = { selectedEmailId = it },
        snackbarHostState = snackbarHostState,

        sidePanel = {
            if (!isAdding) {
                Button(
                    onClick = {
                        isEditMode = false
                        editingEmailId = null
                        newEmail = ""
                        emailError = null
                        isAdding = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(text = txtAddEmail, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Text(
                    text = if (isEditMode) txtEmailUpdate else txtAddEmail,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = newEmail,
                    onValueChange = {
                        newEmail = it
                        emailError = null
                    },
                    label = { Text(txtEmailAddress) },
                    isError = emailError != null,
                    supportingText = {
                        if (emailError != null) {
                            Text(
                                text = emailError!!,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            val trimmed = newEmail.trim()

                            if (trimmed.isBlank()) {
                                emailError = msgEmailRequired
                                return@Button
                            }
                            if (!trimmed.contains("@") || !trimmed.contains(".")) {
                                emailError = msgInvalidEmail
                                return@Button
                            }

                            if (isEditMode && editingEmailId != null) {
                                onUpdateEmail(editingEmailId!!, trimmed)
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = msgEmailUpdated,
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            } else {
                                onSaveNewEmail(trimmed)
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = msgEmailAdded,
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            }

                            newEmail = ""
                            isAdding = false
                            isEditMode = false
                            editingEmailId = null
                            emailError = null
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (isEditMode) Icons.Default.Edit else Icons.Default.Save,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (isEditMode) txtUpdate else txtSave,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            newEmail = ""
                            isAdding = false
                            isEditMode = false
                            editingEmailId = null
                            emailError = null
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                    ) {
                        Text(text = txtCancel, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },

        tableHeader = { hasSelection ->
            Text(
                text = txtEmailAddress,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(2f)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        val id = selectedEmailId
                        val emailToEdit = emails.firstOrNull { it.id == id }

                        if (emailToEdit == null) {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = msgNoEmailForUpdate,
                                    duration = SnackbarDuration.Short
                                )
                            }
                            return@Button
                        }

                        isAdding = true
                        isEditMode = true
                        editingEmailId = emailToEdit.id
                        newEmail = emailToEdit.email
                        emailError = null
                    },
                    enabled = hasSelection,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFA726)
                    )
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(text = txtUpdate, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        val id = selectedEmailId
                        val emailToDelete = emails.firstOrNull { it.id == id }

                        if (emailToDelete == null) {
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = msgNoEmailForDelete,
                                    duration = SnackbarDuration.Short
                                )
                            }
                            return@Button
                        }

                        pendingDeleteEmail = emailToDelete
                        showDeleteDialog = true
                    },
                    enabled = hasSelection,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE53935)
                    )
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(text = txtDelete, fontWeight = FontWeight.SemiBold)
                }
            }
        },

        rowContent = { email: EmailUi, isSelected, onClick ->
            val bg = if (isSelected)
                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
            else
                Color.Transparent

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg, RoundedCornerShape(12.dp))
                    .clickable { onClick() }
                    .padding(vertical = 10.dp, horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = email.email,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(2f)
                )
                Spacer(modifier = Modifier.weight(1f))
            }
        },

        deleteDialog = {
            if (showDeleteDialog && pendingDeleteEmail != null) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text(text = txtDeleteEmail) },
                    text = {
                        Text(
                            text = txtDeleteEmailQuestion + " \"${pendingDeleteEmail!!.email}\"?"
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val id = pendingDeleteEmail!!.id
                                onDeleteEmailClick(id)

                                showDeleteDialog = false
                                pendingDeleteEmail = null
                                selectedEmailId = null

                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = msgEmailDeleted,
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            }
                        ) {
                            Text(text = txtYes)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                pendingDeleteEmail = null
                            }
                        ) {
                            Text(text = txtNo)
                        }
                    }
                )
            }
        }
    )
}