package com.example.pubmanager.ui.events

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pubmanager.R
import com.example.pubmanager.ui.common.CrudScaffold
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun EventsScreen(
    events: List<EventUi>,
    onBackClick: () -> Unit,
    onSaveNewEvent: (String, LocalDate) -> Unit,
    onUpdateEvent: (Long, String, LocalDate) -> Unit,
    onDeleteEventClick: (Long) -> Unit,
    onOpenOrder: (eventId: Long, eventName: String, eventDateText: LocalDate) -> Unit
) {
    var isAdding by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    var newDate by remember { mutableStateOf<LocalDate?>(null) }
    var newDateText by remember { mutableStateOf("") }

    var selectedEventId by remember { mutableStateOf<Long?>(null) }

    var isEditMode by remember { mutableStateOf(false) }
    var editingEventId by remember { mutableStateOf<Long?>(null) }

    var formError by remember { mutableStateOf<String?>(null) }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var pendingDeleteEvent by remember { mutableStateOf<EventUi?>(null) }

    var showDatePicker by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.getDefault())
    }

    val txtTitle = stringResource(R.string.events_title)
    val txtAddEvent = stringResource(R.string.add_event)
    val txtEventUpdate = stringResource(R.string.event_update)
    val txtEventName = stringResource(R.string.event_name)
    val txtEventDate = stringResource(R.string.event_date)
    val txtUpdate = stringResource(R.string.update)
    val txtSave = stringResource(R.string.save)
    val txtCancel = stringResource(R.string.cancel)
    val txtDelete = stringResource(R.string.delete)
    val txtDeleteEvent = stringResource(R.string.delete_event)
    val txtDeleteEventQuestion =
        stringResource(R.string.are_you_sure_you_want_to_delete_the_event)
    val txtYes = stringResource(R.string.yes)
    val txtNo = stringResource(R.string.no)

    val msgNoEventForUpdate = stringResource(R.string.no_event_selected_for_update)
    val msgNoEventForDelete = stringResource(R.string.no_event_selected_for_delete)
    val msgEventAdded = stringResource(R.string.event_added_successfully)
    val msgEventUpdated = stringResource(R.string.event_updated_successfully)
    val msgEventDeleted = stringResource(R.string.event_deleted_successfully)
    val msgEventFormInvalid = stringResource(R.string.valid_event_name_and_date_required)

    val nameW = 1f
    val dateW = 1f
    val actionsW = 2f

    CrudScaffold(
        title = txtTitle,
        onBackClick = onBackClick,
        items = events,
        selectedId = selectedEventId,
        onSelectId = { selectedEventId = it },
        snackbarHostState = snackbarHostState,

        sidePanel = {
            if (!isAdding) {
                Button(
                    onClick = {
                        isEditMode = false
                        editingEventId = null
                        newName = ""
                        newDate = null
                        newDateText = ""
                        formError = null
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
                    Text(text = txtAddEvent, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Text(
                    text = if (isEditMode) txtEventUpdate else txtAddEvent,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = newName,
                    onValueChange = {
                        newName = it
                        formError = null
                    },
                    label = { Text(txtEventName) },
                    isError = formError != null,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions.Default,
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = newDateText,
                    onValueChange = { /* readOnly */ },
                    label = { Text(txtEventDate) },
                    readOnly = true,
                    isError = formError != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            showDatePicker = true
                            formError = null
                        },
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        IconButton(onClick = {
                            showDatePicker = true
                            formError = null
                        }) {
                            Icon(
                                imageVector = Icons.Filled.DateRange,
                                contentDescription = "Pick date"
                            )
                        }
                    }
                )

                if (showDatePicker) {
                    val pickerState = rememberDatePickerState()

                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                val millis = pickerState.selectedDateMillis
                                if (millis != null) {
                                    val pickedDate = Instant.ofEpochMilli(millis)
                                        .atZone(ZoneId.systemDefault())
                                        .toLocalDate()

                                    newDate = pickedDate
                                    newDateText = pickedDate.format(dateFormatter)
                                    formError = null
                                }
                                showDatePicker = false
                            }) { Text(txtSave) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDatePicker = false }) { Text(txtCancel) }
                        }
                    ) {
                        DatePicker(state = pickerState)
                    }
                }

                if (formError != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = formError!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            val name = newName.trim()
                            val date = newDate

                            if (name.isBlank() || date == null) {
                                formError = msgEventFormInvalid
                                return@Button
                            }

                            if (isEditMode && editingEventId != null) {
                                onUpdateEvent(editingEventId!!, name, date)
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = msgEventUpdated,
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            } else {
                                onSaveNewEvent(name, date)
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = msgEventAdded,
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            }

                            newName = ""
                            newDate = null
                            newDateText = ""
                            isAdding = false
                            isEditMode = false
                            editingEventId = null
                            formError = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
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
                            newName = ""
                            newDate = null
                            newDateText = ""
                            isAdding = false
                            isEditMode = false
                            editingEventId = null
                            formError = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(text = txtCancel, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },

        tableHeader = { hasSelection ->
            Text(
                text = txtEventName,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(nameW)
            )
            Text(
                text = txtEventDate,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(dateW)
            )

            Row(
                modifier = Modifier
                    .weight(actionsW)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {

                    Button(
                        onClick = {
                            val id = selectedEventId
                            val eventToEdit = events.firstOrNull { it.id == id }

                            if (eventToEdit == null) {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = msgNoEventForUpdate,
                                        duration = SnackbarDuration.Short
                                    )
                                }
                                return@Button
                            }

                            isAdding = true
                            isEditMode = true
                            editingEventId = eventToEdit.id
                            newName = eventToEdit.name
                            newDate = eventToEdit.date
                            newDateText = eventToEdit.date.format(dateFormatter)
                            formError = null
                        },
                        enabled = hasSelection,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA726)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = txtUpdate,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = {
                            val id = selectedEventId
                            val eventToDelete = events.firstOrNull { it.id == id }

                            if (eventToDelete == null) {
                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = msgNoEventForDelete,
                                        duration = SnackbarDuration.Short
                                    )
                                }
                                return@Button
                            }

                            pendingDeleteEvent = eventToDelete
                            showDeleteDialog = true
                        },
                        enabled = hasSelection,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = txtDelete,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        },

        rowContent = { event: EventUi, isSelected, onClick ->
            val bg =
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                else Color.Transparent

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg, RoundedCornerShape(12.dp))
                    .pointerInput(event.id) {
                        detectTapGestures(
                            onTap = { onClick() },
                            onDoubleTap = {
                                onOpenOrder(event.id, event.name, event.date)
                            }
                        )
                    }
                    .padding(vertical = 10.dp, horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.name,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(nameW)
                )

                Text(
                    text = event.date.format(dateFormatter),
                    fontSize = 18.sp,
                    modifier = Modifier.weight(dateW)
                )

                Row(
                    modifier = Modifier
                        .weight(actionsW)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) { }
            }
        },

        deleteDialog = {
            if (showDeleteDialog && pendingDeleteEvent != null) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text(text = txtDeleteEvent) },
                    text = {
                        Text(
                            text = txtDeleteEventQuestion +
                                    " \"${pendingDeleteEvent!!.name}\"?"
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val id = pendingDeleteEvent!!.id
                                onDeleteEventClick(id)

                                showDeleteDialog = false
                                pendingDeleteEvent = null
                                selectedEventId = null

                                scope.launch {
                                    snackbarHostState.showSnackbar(
                                        message = msgEventDeleted,
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            }
                        ) { Text(text = txtYes) }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showDeleteDialog = false
                                pendingDeleteEvent = null
                            }
                        ) { Text(text = txtNo) }
                    }
                )
            }
        }
    )
}
