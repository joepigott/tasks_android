package com.example.taskscheduler

import android.icu.util.Calendar
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.taskscheduler.ui.theme.TaskSchedulerTheme
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@Composable
fun TaskCard(
    task: Task,
    isActive: Boolean,
    onTitleEdit: () -> Unit,
    onDeadlineEdit: () -> Unit,
    onDurationEdit: () -> Unit,
    onPriorityEdit: () -> Unit,
    onDeleteTask: () -> Unit,
    onCompleteTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(),
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
                    fontWeight = if (isActive) FontWeight.Black else FontWeight.SemiBold,
                    maxLines = if (isExpanded) 3 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTitleEdit() }
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Icon(
                        painter = if (isExpanded) {
                            painterResource(R.drawable.keyboard_arrow_up_24px)
                        } else {
                            painterResource(R.drawable.keyboard_arrow_down_24px)
                        },
                        contentDescription = if (isExpanded) "Collapse Card" else "Expand Card",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.padding(4.dp),
                        thickness = 2.dp
                    )

                    val dateFormatter = DateTimeFormatter.ofPattern("M/dd/yyyy hh:mm a")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.calendar_today_24px),
                            contentDescription = "Deadline",
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "${task.deadline.format(dateFormatter)}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onDeadlineEdit() }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.edit_24px),
                                contentDescription = "Edit Deadline",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.timer_24px),
                            contentDescription = "Duration",
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "${task.duration}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onDurationEdit() }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.edit_24px),
                                contentDescription = "Edit Duration",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.priority_high_24px),
                            contentDescription = "Priority",
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "${task.priority}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onPriorityEdit() }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.edit_24px),
                                contentDescription = "Edit Priority",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { onDeleteTask() },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.delete_24px),
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                        IconButton(
                            onClick = { onCompleteTask() },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.check_24px),
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompletedTaskCard(
    task: Task,
    onDeleteTask: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(),
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = if (isExpanded) 3 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Icon(
                        painter = if (isExpanded) {
                            painterResource(R.drawable.keyboard_arrow_up_24px)
                        } else {
                            painterResource(R.drawable.keyboard_arrow_down_24px)
                        },
                        contentDescription = if (isExpanded) "Collapse Card" else "Expand Card",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.padding(4.dp),
                        thickness = 2.dp
                    )

                    val dateFormatter = DateTimeFormatter.ofPattern("M/dd/yyyy hh:mm a")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.calendar_today_24px),
                            contentDescription = "Deadline",
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "${task.deadline.format(dateFormatter)}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.timer_24px),
                            contentDescription = "Duration",
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "${task.duration}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.priority_high_24px),
                            contentDescription = "Priority",
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = "${task.priority}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        IconButton(
                            onClick = { onDeleteTask() },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.delete_24px),
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusIndicator(color: Color, statusText: String, modifier: Modifier = Modifier) {
    val tooltipState = rememberTooltipState(isPersistent = true)
    val coroutineScope = rememberCoroutineScope()

    TooltipBox(
        positionProvider = TooltipDefaults.rememberRichTooltipPositionProvider(),
        tooltip = {
            PlainTooltip {
                Text(text = statusText)
            }
        },
        state = tooltipState,
    ) {
        Box(
            modifier = modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(color)
                .clickable {
                    coroutineScope.launch {
                        tooltipState.show()
                    }
                }
        )
    }
}

@Composable
fun ScreenTitleWithIndicator(title: String, indicatorColor: Color, indicatorText: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, modifier = Modifier.weight(1f))
        StatusIndicator(indicatorColor, indicatorText)
        Spacer(Modifier.width(16.dp))
    }
}

sealed class AddTaskStep {
    object Title : AddTaskStep()
    data class DeadlineDate(val title: String) : AddTaskStep()
    data class DeadlineTime(val title: String, val date: LocalDateTime) : AddTaskStep()
    data class Duration(val title: String, val date: LocalDateTime, val time: Pair<Int, Int>) : AddTaskStep()
    data class Priority(val title: String, val date: LocalDateTime, val time: Pair<Int, Int>, val duration: kotlin.time.Duration) : AddTaskStep()
    object Done : AddTaskStep()
}

@Composable
fun AddTaskFlow(
    onTaskAdded: (NaiveTask) -> Unit,
    onDismiss: () -> Unit
) {
    var currentStep by remember { mutableStateOf<AddTaskStep>(AddTaskStep.Title)}

    when (val step = currentStep) {
        is AddTaskStep.Title -> {
            TitleDialog(
                onNext = { title ->
                    currentStep = AddTaskStep.DeadlineDate(title)
                },
                onDismiss = onDismiss
            )
        }
        is AddTaskStep.DeadlineDate -> {
            DeadlineDateDialog(
                onNext = { date ->
                    currentStep = AddTaskStep.DeadlineTime(step.title, date)
                },
                onDismiss = onDismiss
            )
        }
        is AddTaskStep.DeadlineTime -> {
            DeadlineTimeDialog(
                onNext = { time ->
                    currentStep = AddTaskStep.Duration(step.title, step.date, time)
                },
                onDismiss = onDismiss
            )
        }
        is AddTaskStep.Duration -> {
            DurationDialog(
                onNext = { duration ->
                    currentStep = AddTaskStep.Priority(step.title, step.date, step.time, duration)
                },
                onDismiss = onDismiss
            )
        }
        is AddTaskStep.Priority -> {
            PriorityDialog(
                onConfirm = { priority ->
                    val (hours, minutes) = step.time
                    val deadline = step.date
                        .withHour(hours)
                        .withMinute(minutes)
                    val newTask = NaiveTask(
                        title = step.title,
                        deadline = deadline,
                        duration = step.duration,
                        priority = priority
                    )
                    onTaskAdded(newTask)
                },
                onDismiss = onDismiss
            )
        }
        is AddTaskStep.Done -> {
            onDismiss()
        }
    }
}

@Composable
fun TitleDialog(onNext: (String) -> Unit, onDismiss: () -> Unit) {
    var newTitle by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Task Title")
        },
        text = {
            OutlinedTextField(
                value = newTitle,
                onValueChange = { newTitle = it },
                label = { Text("Title") }
            )
        },
        confirmButton = {
            IconButton(
                onClick = {
                    onNext(newTitle)
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                ),
                enabled = newTitle.isNotEmpty()
            ) {
                Icon(
                    painterResource(R.drawable.check_24px),
                    contentDescription = "Confirm",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        },
        dismissButton = {
            IconButton(
                onClick = {
                    onDismiss()
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            ) {
                Icon(
                    painterResource(R.drawable.close_24px),
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeadlineDateDialog(onNext: (LocalDateTime) -> Unit, onDismiss: () -> Unit) {
    val datePickerState = rememberDatePickerState()

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            IconButton(
                onClick = {
                    val selectedDate = Instant
                        .ofEpochMilli(datePickerState.selectedDateMillis!!)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDateTime()
                    onNext(selectedDate)
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                ),
                enabled = datePickerState.selectedDateMillis != null
            ) {
                Icon(
                    painterResource(R.drawable.check_24px),
                    contentDescription = "Confirm",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        },
        dismissButton = {
            IconButton(
                onClick = {
                    onDismiss()
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            ) {
                Icon(
                    painterResource(R.drawable.close_24px),
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeadlineTimeDialog(onNext: (Pair<Int, Int>) -> Unit, onDismiss: () -> Unit) {
    val currentTime = Calendar.getInstance()
    val timePickerState = rememberTimePickerState(
        initialHour = currentTime.get(Calendar.HOUR_OF_DAY),
        initialMinute = currentTime.get(Calendar.MINUTE),
        is24Hour = false
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier
                .width(IntrinsicSize.Min)
                .height(IntrinsicSize.Min)
                .background(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainer
                )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    text = "Select Time",
                    style = MaterialTheme.typography.labelMedium
                )
                TimePicker(state = timePickerState)
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { onDismiss() }
                    ) {
                        Text("Cancel")
                    }
                    TextButton(
                        onClick = {
                            val hours = timePickerState.hour
                            val minutes = timePickerState.minute
                            onNext(Pair(hours, minutes))
                        }
                    ) {
                        Text("Next")
                    }
                }
            }
        }
    }
}

data class DurationState(
    val days: String = "",
    val hours: String = "",
    val minutes: String = "",
    val seconds: String = ""
)

@Composable
fun DurationDialog(onNext: (Duration) -> Unit, onDismiss: () -> Unit) {
    var durationState by remember { mutableStateOf(DurationState()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Task Duration") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceAround
            ) {
                DurationInputField(
                    value = durationState.days,
                    label = "Days",
                    onValueChange = { durationState = durationState.copy(days = it) }
                )
                DurationInputField(
                    value = durationState.hours,
                    label = "Hours",
                    onValueChange = { durationState = durationState.copy(hours = it) }
                )
                DurationInputField(
                    value = durationState.minutes,
                    label = "Minutes",
                    onValueChange = { durationState = durationState.copy(minutes = it) }
                )
                DurationInputField(
                    value = durationState.seconds,
                    label = "Seconds",
                    onValueChange = { durationState = durationState.copy(seconds = it) }
                )
            }
        },
        confirmButton = {
            IconButton(
                onClick = {
                    val totalDuration =
                        (durationState.days.toLongOrNull() ?: 0) * 24 * 60 * 60 +
                        (durationState.hours.toLongOrNull() ?: 0) * 60 * 60 +
                        (durationState.minutes.toLongOrNull() ?: 0) * 60 +
                        (durationState.seconds.toLongOrNull() ?: 0)
                    onNext(totalDuration.toDuration(DurationUnit.SECONDS))
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                ),
                enabled = durationState.days.isNotBlank() ||
                        durationState.hours.isNotBlank() ||
                        durationState.minutes.isNotBlank() ||
                        durationState.seconds.isNotBlank()
            ) {
                Icon(
                    painterResource(R.drawable.check_24px),
                    contentDescription = "Confirm",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        },
        dismissButton = {
            IconButton(
                onClick = {
                    onDismiss()
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            ) {
                Icon(
                    painterResource(R.drawable.close_24px),
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
    )
}

@Composable
fun DurationInputField(value: String, label: String, onValueChange: (String) -> Unit) {
    TextField(
        value = value,
        label = { Text(label) },
        onValueChange = onValueChange
    )
}

@Composable
fun PriorityDialog(onConfirm: (PriorityLevel) -> Unit, onDismiss: () -> Unit) {
    var newPriority by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Task Priority") },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    PriorityBox(
                        label = "Urgent",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        selected = newPriority == "Urgent",
                        onSelect = { newPriority = "Urgent" }
                    )
                    PriorityBox(
                        label = "High",
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        selected = newPriority == "High",
                        onSelect = { newPriority = "High" }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    PriorityBox(
                        label = "Normal",
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        selected = newPriority == "Normal",
                        onSelect = { newPriority = "Normal" }
                    )
                    PriorityBox(
                        label = "Low",
                        color = MaterialTheme.colorScheme.outline,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        selected = newPriority == "Low",
                        onSelect = { newPriority = "Low" }
                    )
                }
            }
        },
        confirmButton = {
            IconButton(
                onClick = {
                    onConfirm(PriorityLevel.valueOf(newPriority!!))
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                ),
                enabled = newPriority != null
            ) {
                Icon(
                    painterResource(R.drawable.check_24px),
                    contentDescription = "Confirm",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        },
        dismissButton = {
            IconButton(
                onClick = {
                    onDismiss()
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            ) {
                Icon(
                    painterResource(R.drawable.close_24px),
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    )
}

@Composable
fun PriorityBox(label: String, color: Color, containerColor: Color, selected: Boolean, onSelect: () -> Unit) {
    Surface(
        color = if (selected) containerColor else MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(12.dp),
        border = if (selected) BorderStroke(4.dp, color) else null,
        modifier = Modifier
            .padding(12.dp)
            .clickable { onSelect() }
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 24.sp,
                color = if (selected) color else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun EditTitleDialog(task: Task, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var newTitle by remember { mutableStateOf(task.title) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Edit Task Title")
        },
        text = {
            OutlinedTextField(
                value = newTitle,
                onValueChange = { newTitle = it},
                label = { Text("New Title") }
            )
        },
        confirmButton = {
            IconButton(
                onClick = {
                    onConfirm(newTitle)
                    onDismiss()
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            ) {
                Icon(
                    painterResource(R.drawable.check_24px),
                    contentDescription = "Confirm",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        },
        dismissButton = {
            IconButton(
                onClick = {
                    onDismiss()
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            ) {
                Icon(
                    painterResource(R.drawable.close_24px),
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
    )
}

@Composable
fun DeleteDialog(task: Task, onConfirm: (Int) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Delete Task")
        },
        text = {
            Text("Delete this task?")
        },
        confirmButton = {
            IconButton(
                onClick = {
                    onConfirm(task.id)
                    onDismiss()
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            ) {
                Icon(
                    painterResource(R.drawable.delete_24px),
                    contentDescription = "Confirm",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            IconButton(
                onClick = {
                    onDismiss()
                },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            ) {
                Icon(
                    painterResource(R.drawable.close_24px),
                    contentDescription = "Dismiss",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
fun PreviewTaskCard() {
    TaskSchedulerTheme(darkTheme = true) {
        val task = Task(
            id = 1,
            title = "this is a task",
            deadline = LocalDateTime.parse("2025-08-18T23:59:00"),
            duration = Duration.parse("3h"),
            priority = PriorityLevel.High
        )

        TaskCard(
            task, true,
            {},
            {},
            {},
            {},
            {},
            {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewDeadlineDialog() {
    TaskSchedulerTheme(darkTheme = true) {
        DeadlineDateDialog(
            onNext = {},
            onDismiss = {}
        )
    }
}