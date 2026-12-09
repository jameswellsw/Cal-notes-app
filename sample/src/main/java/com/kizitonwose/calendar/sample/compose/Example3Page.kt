package com.kizitonwose.calendar.sample.compose

import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.*
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import com.kizitonwose.calendar.compose.*
import com.kizitonwose.calendar.core.*
import com.kizitonwose.calendar.sample.R
import com.kizitonwose.calendar.sample.shared.displayText
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID
import kotlin.math.roundToInt

data class Task(
    var id: String = UUID.randomUUID().toString(),
    var content: String = "",
    var durationHours: Float = 1.0f,
    var assignedDate: LocalDate? = null,
)

fun formatDuration(hours: Float): String {
    val formatted: String = if (hours % 1f == 0f) {
        hours.toInt().toString()
    } else {
        hours.toString()
    }
    if (hours == 1.0f) {
        return formatted + " hr"
    } else {
        return formatted + " hrs"
    }
}

private val pageBackgroundColor: Color @Composable get() = colorResource(R.color.example_5_page_bg_color)
private val itemBackgroundColor: Color @Composable get() = colorResource(R.color.example_5_item_view_bg_color)


private val toolbarColor: Color @Composable get() = colorResource(R.color.example_5_toolbar_color)
private val selectedItemColor: Color @Composable get() = colorResource(R.color.example_5_text_grey)
private val inActiveTextColor: Color @Composable get() = colorResource(R.color.example_5_text_grey_light)

@Composable
fun Example3Page() {
    var refreshCounter by remember { mutableStateOf(0) }
    val tasks: MutableList<Task> = remember { mutableStateListOf<Task>() }
    var draggedTask: Task? by remember { mutableStateOf<Task?>(null) }
    var dragPositionX: Float by remember { mutableStateOf(0f) }
    var dragPositionY: Float by remember { mutableStateOf(0f) }
    var bottomSectionWeight: Float by remember { mutableStateOf(0.45f) }
    var columnHeight: Float by remember { mutableStateOf(1f) }
    val dayBoundsMap = remember { mutableStateMapOf<LocalDate, Rect>() }
    val currentMonth = remember { YearMonth.now() }
    val startMonth = remember { currentMonth.minusMonths(500) }
    val endMonth = remember { currentMonth.plusMonths(500) }
    val daysOfWeek = remember { daysOfWeek() }
    val state = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = currentMonth,
        firstDayOfWeek = daysOfWeek.first(),
        outDateStyle = OutDateStyle.EndOfGrid,
    )
    val coroutineScope = rememberCoroutineScope()
    val visibleMonth = rememberFirstCompletelyVisibleMonth(state)
    var showAddDialog: Boolean by remember { mutableStateOf(false) }
    var newTaskText: String by remember { mutableStateOf("") }
    var editingTask: Task? by remember { mutableStateOf<Task?>(null) }
    var editTaskText: String by remember { mutableStateOf("") }

    StatusBarColorUpdateEffect(toolbarColor)
    val dummy = refreshCounter
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBackgroundColor)
                .applyScaffoldHorizontalPaddings()
                .applyScaffoldBottomPadding()
                .onGloballyPositioned { coords ->
                    if (coords.size.height > 0) {
                        columnHeight = coords.size.height.toFloat()
                    }
                },
        ) {


            CompositionLocalProvider(LocalContentColor provides Color.White) {
                SimpleCalendarTitle(
                    modifier = Modifier
                        .background(toolbarColor)
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                        .applyScaffoldTopPadding(),
                    currentMonth = visibleMonth.yearMonth,
                    goToPrevious = {
                        coroutineScope.launch { state.animateScrollToMonth(state.firstVisibleMonth.yearMonth.previousMonth)
                        }
                    },
                    goToNext = {
                        coroutineScope.launch { state.animateScrollToMonth(state.firstVisibleMonth.yearMonth.nextMonth)
                        }
                    },
                )

                HorizontalCalendar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight((1f - bottomSectionWeight).coerceAtLeast(0.15f)),
                    state = state,
                    contentHeightMode = ContentHeightMode.Fill,
                    dayContent = { day ->
                        val dayTasks = ArrayList<Task>()
                        for (i in 0 until tasks.size) {
                            val t = tasks[i]
                            if (t.assignedDate == day.date) {
                                dayTasks.add(t)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .border(
                                    width = 0.5.dp,
                                    color = selectedItemColor,
                                )
                                .background(color = itemBackgroundColor)
                                .onGloballyPositioned { coordinates ->
                                    if (day.position == DayPosition.MonthDate) {
                                        dayBoundsMap[day.date] = coordinates.boundsInWindow()
                                    }
                                },
                        ) {
                            val textColor = if (day.position == DayPosition.MonthDate) {
                                Color.Unspecified
                            } else { inActiveTextColor
                            }
                            Text(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 3.dp, end = 4.dp),
                                text = day.date.dayOfMonth.toString(),
                                color = textColor,
                                fontSize = 12.sp,
                            )

                            if (dayTasks.size > 0) { Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 4.dp)
                                        .background(toolbarColor, shape = CircleShape)
                                        .border(0.5.dp, Color(0xFFFFD54F), shape = CircleShape)
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = dayTasks.size.toString(),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }, monthHeader = {
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            for (dayOfWeek in daysOfWeek) {
                                Text(

                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 12.sp,
                                    color = Color.White,
                                    text = dayOfWeek.displayText(uppercase = true),
                                    fontWeight = FontWeight.Light,
                                )
                            }
                        }
                    },
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .background(toolbarColor)
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                if (columnHeight > 0f) {
                                    val deltaWeight = dragAmount.y / columnHeight
                                    bottomSectionWeight = (bottomSectionWeight - deltaWeight).coerceIn(0.15f, 0.85f)
                                }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.20f)
                            .height(4.dp)
                            .background(
                                color = Color.White.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(2.dp),
                            ),
                    )
                }

                val unassignedTasks = ArrayList<Task>()
                for (i in 0 until tasks.size) {
                    val t = tasks[i]
                    if (t.assignedDate == null) {
                        unassignedTasks.add(t)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(bottomSectionWeight.coerceAtLeast(0.15f))
                        .background(pageBackgroundColor)
                        .padding(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Unassigned Tasks (" + unassignedTasks.size.toString() + ")",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = toolbarColor),
                        ) {
                            Text("+ Add Task", color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (unassignedTasks.size == 0) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No unassigned tasks. Click '+ Add Task' to create one!\nDrag tasks using the handle (⋮⋮) or long-press.",
                                color = inActiveTextColor,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(unassignedTasks, key = { it.id }) { task ->
                                var itemWindowX by remember { mutableStateOf(0f) }
                                var itemWindowY by remember { mutableStateOf(0f) }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .onGloballyPositioned { coords ->
                                            val pos = coords.positionInWindow()
                                            itemWindowX = pos.x
                                            itemWindowY = pos.y
                                        }
                                        .pointerInput(task) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = { offset ->
                                                    draggedTask = task
                                                    dragPositionX = itemWindowX + offset.x
                                                    dragPositionY = itemWindowY + offset.y
                                                    println("Started long press drag for: " + task.content)
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragPositionX += dragAmount.x
                                                    dragPositionY += dragAmount.y
                                                },
                                                onDragEnd = {
                                                    if (draggedTask != null) {
                                                        val currentPos = Offset(dragPositionX, dragPositionY)
                                                        val droppedDate = dayBoundsMap.entries.firstOrNull { (_, bounds) ->
                                                            bounds.contains(currentPos)
                                                        }?.key

                                                        if (droppedDate != null) {
                                                            val idx = tasks.indexOf(draggedTask)
                                                            if (idx != -1) {
                                                                tasks[idx] = task.copy(assignedDate = droppedDate)
                                                                refreshCounter++
                                                            }
                                                        }
                                                    }
                                                    draggedTask = null
                                                },
                                                onDragCancel = { draggedTask = null },
                                            )
                                        },
                                    colors = CardDefaults.cardColors(containerColor = itemBackgroundColor),
                                    border = BorderStroke(0.5.dp, selectedItemColor),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .pointerInput(task) {
                                                        detectDragGestures(
                                                            onDragStart = { offset ->
                                                                draggedTask = task
                                                                dragPositionX = itemWindowX + offset.x
                                                                dragPositionY = itemWindowY + offset.y
                                                                println("Started handle drag for: " + task.content)
                                                            },
                                                            onDrag = { change, dragAmount ->
                                                                change.consume()
                                                                dragPositionX += dragAmount.x
                                                                dragPositionY += dragAmount.y
                                                            },
                                                            onDragEnd = {
                                                                if (draggedTask != null) {
                                                                    val currentPos = Offset(dragPositionX, dragPositionY)
                                                                    val droppedDate = dayBoundsMap.entries.firstOrNull { (_, bounds) ->
                                                                        bounds.contains(currentPos)
                                                                    }?.key

                                                                    if (droppedDate != null) {
                                                                        val idx = tasks.indexOf(draggedTask)
                                                                        if (idx != -1) {
                                                                            tasks[idx] = task.copy(assignedDate = droppedDate)
                                                                            refreshCounter++
                                                                        }
                                                                    }
                                                                }
                                                                draggedTask = null
                                                            },
                                                            onDragCancel = { draggedTask = null },
                                                        )
                                                    }
                                                    .padding(end = 10.dp),
                                            ) {
                                                Text(
                                                    text = "⋮⋮",
                                                    fontSize = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White.copy(alpha = 0.7f),
                                                )
                                            }

                                            Text(
                                                text = task.content,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White,
                                                modifier = Modifier.weight(1f),
                                            )

                                            Text(
                                                text = formatDuration(task.durationHours),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFFFD54F),
                                                modifier = Modifier.padding(horizontal = 8.dp),
                                            )

                                            TextButton(
                                                onClick = {
                                                    editingTask = task
                                                    editTaskText = task.content
                                                },
                                            ) {
                                                Text("Edit", color = Color(0xFF90CAF9))
                                            }
                                            TextButton(onClick = {
                                                tasks.remove(task)
                                                refreshCounter++
                                            }) {
                                                Text("Delete", color = Color(0xFFEF9A9A))
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Est. Time:",
                                                fontSize = 11.sp,
                                                color = inActiveTextColor,
                                                modifier = Modifier.padding(end = 4.dp),
                                            )
                                            Slider(
                                                value = task.durationHours,
                                                onValueChange = { newDuration ->
                                                    val idx = tasks.indexOf(task)
                                                    if (idx != -1) {
                                                        tasks[idx] = task.copy(durationHours = newDuration)
                                                        refreshCounter++
                                                    }
                                                },
                                                valueRange = 0.5f..8.0f,
                                                steps = 14,
                                                colors = SliderDefaults.colors(
                                                    thumbColor = Color(0xFFFFD54F),
                                                    activeTrackColor = toolbarColor,
                                                    inactiveTrackColor = Color.White.copy(alpha = 0.2f),
                                                ),
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (draggedTask != null) {
            val currentTask: Task = draggedTask!!
            Card(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            dragPositionX.roundToInt() - 100,
                            dragPositionY.roundToInt() - 50,
                        )
                    }
                    .border(
                        width = 1.5.dp,
                        color = Color(0xFFFFD54F),
                        shape = RoundedCornerShape(8.dp),
                    )
                    .padding(4.dp),
                colors = CardDefaults.cardColors(containerColor = toolbarColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            ) {
                Text(
                    text = currentTask.content + " (" + formatDuration(currentTask.durationHours) + ")",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Unassigned Task") },
            text = {
                OutlinedTextField(
                    value = newTaskText,
                    onValueChange = { newTaskText = it },
                    label = { Text("Task description") },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newTaskText.isNotBlank()) {
                            tasks.add(Task(content = newTaskText))
                            refreshCounter++
                            newTaskText = ""
                            showAddDialog = false
                        }
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (editingTask != null) {
        AlertDialog(
            onDismissRequest = { editingTask = null },
            title = { Text("Edit Task") },
            text = {
                OutlinedTextField(
                    value = editTaskText,
                    onValueChange = { editTaskText = it },
                    label = { Text("Task description") },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editTaskText.isNotBlank()) {
                            val t = editingTask
                            if (t != null) {
                                val idx = tasks.indexOf(t)
                                if (idx != -1) {
                                    tasks[idx] = t.copy(content = editTaskText)
                                    refreshCounter++
                                }
                            }
                            editingTask = null
                        }
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingTask = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

private val Example3RippleConfiguration = RippleConfiguration(
    color = Color.Gray,
    rippleAlpha = RippleAlpha(
        pressedAlpha = 0.10f,
        focusedAlpha = 0.12f,
        draggedAlpha = 0.08f,
        hoveredAlpha = 0.04f,
    ),
)

@Preview(heightDp = 600)
@Composable
private fun Example3Preview() {
    Example3Page()
}
