import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.navigation.compose.*
import com.kizitonwose.calendar.compose.*
import com.kizitonwose.calendar.core.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.math.roundToInt
import kotlin.random.Random

private val pageBackgroundColor: Color = Colors.example5PageBgColor
private val itemBackgroundColor: Color = Colors.example5ItemViewBgColor
private val toolbarColor: Color = Colors.example5ToolbarColor
private val selectedItemColor: Color = Colors.example5TextGrey
private val inActiveTextColor: Color = Colors.example5TextGreyLight

data class Task(
    var id: String = Random.nextLong().toString(),
    var content: String = "",
    var durationHours: Float = 1.0f,
    var assignedDate: LocalDate? = null,
)

fun helperLogPrinter(msg: String) {
    println("[APP_LOG_TRACE] " + msg)
}

fun checkIfDateMatches(t: Task, targetDate: LocalDate?): Boolean {
    if (t.assignedDate == null && targetDate == null) return true
    if (t.assignedDate != null && targetDate != null) {
        if (t.assignedDate == targetDate) return true
    }
    return false
}

fun formatDuration(hours: Float): String {
    var resultStr = ""
    val hoursInt: Int = hours.toInt()
    val isExact: Boolean = (hours - hoursInt.toFloat() == 0f)
    if (isExact) {
        resultStr = hoursInt.toString()
    } else {
        resultStr = hours.toString()
    }

    if (hours == 1.0f) {
        resultStr = resultStr + " hr"
    } else {
        resultStr = resultStr + " hrs"
    }
    return resultStr
}

fun findTargetDateFromCoordinates(
    px: Float,
    py: Float,
    boundsMap: Map<LocalDate, Rect>,
): LocalDate? {
    val point = Offset(px, py)
    var foundDate: LocalDate? = null
    val iterator = boundsMap.entries.iterator()
    while (iterator.hasNext()) {
        val entry = iterator.next()
        val rect = entry.value
        if (rect.contains(point)) {
            foundDate = entry.key
            break
        }
    }
    return foundDate
}

@Composable
fun Example3Page(close: () -> Unit = {}) {
    val myNavigationController = rememberNavController()
    var globalChangeTrigger by remember { mutableStateOf(0) }
    val my_master_task_list: MutableList<Task> = remember { mutableStateListOf<Task>() }

    NavHost(navController = myNavigationController, startDestination = "calendar") {
        composable("calendar") {
            val _dummyVal = globalChangeTrigger

            var active_dragged_item: Task? by remember { mutableStateOf<Task?>(null) }
            var current_pointer_x: Float by remember { mutableStateOf(0f) }
            var current_pointer_y: Float by remember { mutableStateOf(0f) }

            var splitRatioWeight: Float by remember { mutableStateOf(0.45f) }
            var mainContainerHeightPixels: Float by remember { mutableStateOf(1f) }

            val dayCellScreenBoundsMap = remember { mutableStateMapOf<LocalDate, Rect>() }

            val initialCurrentMonth = remember { YearMonth.now() }
            val minStartMonth = remember { initialCurrentMonth.minusMonths(500) }
            val maxEndMonth = remember { initialCurrentMonth.plusMonths(500) }
            var selectedDayState: CalendarDay? by remember { mutableStateOf<CalendarDay?>(null) }
            val daysOfWeekList = remember { daysOfWeek() }

            var isAddDialogOpen: Boolean by remember { mutableStateOf(false) }
            var textFieldNewTaskValue: String by remember { mutableStateOf("") }

            var currentEditingTaskObj: Task? by remember { mutableStateOf<Task?>(null) }
            var textFieldEditTaskValue: String by remember { mutableStateOf("") }

            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(pageBackgroundColor)
                        .applyScaffoldHorizontalPaddings()
                        .applyScaffoldBottomPadding()
                        .onGloballyPositioned { coordinates ->
                            val h = coordinates.size.height
                            if (h > 0) {
                                mainContainerHeightPixels = h.toFloat()
                            }
                        },
                ) {
                    val calendarStateObj = rememberCalendarState(
                        startMonth = minStartMonth,
                        endMonth = maxEndMonth,
                        firstVisibleMonth = initialCurrentMonth,
                        firstDayOfWeek = daysOfWeekList.first(),
                        outDateStyle = OutDateStyle.EndOfGrid,
                    )
                    val scope = rememberCoroutineScope()
                    val currentVisibleMonthInfo = rememberFirstCompletelyVisibleMonth(calendarStateObj)
                    LaunchedEffect(currentVisibleMonthInfo) {
                        selectedDayState = null
                    }

                    CompositionLocalProvider(LocalContentColor provides Color.White) {
                        SimpleCalendarTitle(
                            modifier = Modifier
                                .background(toolbarColor)
                                .padding(horizontal = 8.dp, vertical = 12.dp)
                                .applyScaffoldTopPadding(),
                            currentMonth = currentVisibleMonthInfo.yearMonth,
                            goToPrevious = {
                                scope.launch {
                                    calendarStateObj.animateScrollToMonth(calendarStateObj.firstVisibleMonth.yearMonth.previous)
                                }
                            },
                            goToNext = {
                                scope.launch {
                                    calendarStateObj.animateScrollToMonth(calendarStateObj.firstVisibleMonth.yearMonth.next)
                                }
                            },
                        )

                        Spacer(Modifier.height(2.dp))

                        // 1️⃣ TOP: Calendar Grid
                        HorizontalCalendar(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight((1f - splitRatioWeight).coerceAtLeast(0.15f)),
                            state = calendarStateObj,
                            contentHeightMode = ContentHeightMode.Fill,
                            dayContent = { day ->
                                val dayAssignedTasks = ArrayList<Task>()
                                var idxCounter = 0
                                while (idxCounter < my_master_task_list.size) {
                                    val candidateTask = my_master_task_list[idxCounter]
                                    if (checkIfDateMatches(candidateTask, day.date)) {
                                        dayAssignedTasks.add(candidateTask)
                                    }
                                    idxCounter = idxCounter + 1
                                }

                                val isThisDaySelected = (selectedDayState == day)

                                Box(
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .border(
                                            width = if (isThisDaySelected) 1.dp else 0.dp,
                                            color = if (isThisDaySelected) selectedItemColor else Color.Transparent,
                                        )
                                        .padding(1.dp)
                                        .background(color = itemBackgroundColor)
                                        .onGloballyPositioned { cellCoords ->
                                            if (day.position == DayPosition.MonthDate) {
                                                dayCellScreenBoundsMap[day.date] = cellCoords.boundsInWindow()
                                            }
                                        }
                                        .clickable(
                                            enabled = (day.position == DayPosition.MonthDate),
                                            onClick = {
                                                selectedDayState = day
                                                myNavigationController.navigate("day_detail/" + day.date.toString())
                                            },
                                        ),
                                ) {
                                    val cellTextColor = when (day.position) {
                                        DayPosition.MonthDate -> Color.Unspecified
                                        else -> inActiveTextColor
                                    }
                                    Text(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(top = 3.dp, end = 4.dp),
                                        text = day.date.dayOfMonth.toString(),
                                        color = cellTextColor,
                                        fontSize = 12.sp,
                                    )
                                    if (dayAssignedTasks.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 4.dp)
                                                .background(toolbarColor, shape = CircleShape)
                                                .border(0.5.dp, Color(0xFFFFD54F), shape = CircleShape)
                                                .padding(horizontal = 6.dp, vertical = 2.dp),
                                        ) {
                                            Text(
                                                text = "" + dayAssignedTasks.size,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                            )
                                        }
                                    }
                                }
                            },
                            monthHeader = {
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                    for (dayOfWeekItem in daysOfWeekList) {
                                        Text(
                                            modifier = Modifier.weight(1f),
                                            textAlign = TextAlign.Center,
                                            fontSize = 12.sp,
                                            color = Color.White,
                                            text = dayOfWeekItem.displayText(uppercase = true),
                                            fontWeight = FontWeight.Light,
                                        )
                                    }
                                }
                            },
                        )

                        // ↔️ RESIZABLE SPLITTER BAR
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                                .background(toolbarColor)
                                .pointerInput(Unit) {
                                    detectDragGestures { changeEvt, dragDelta ->
                                        changeEvt.consume()
                                        if (mainContainerHeightPixels > 0f) {
                                            val deltaW = dragDelta.y / mainContainerHeightPixels
                                            splitRatioWeight = (splitRatioWeight - deltaW).coerceIn(0.15f, 0.85f)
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

                        // 2️⃣ BOTTOM: Unassigned Tasks Section
                        val unassignedTasksList = ArrayList<Task>()
                        var loopIdx = 0
                        while (loopIdx < my_master_task_list.size) {
                            val curr = my_master_task_list[loopIdx]
                            if (checkIfDateMatches(curr, null)) {
                                unassignedTasksList.add(curr)
                            }
                            loopIdx++
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(splitRatioWeight.coerceAtLeast(0.15f))
                                .background(pageBackgroundColor)
                                .padding(16.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Unassigned Tasks (" + unassignedTasksList.size + ")",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f),
                                )
                                Button(
                                    onClick = { isAddDialogOpen = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = toolbarColor),
                                ) {
                                    Text("+ Add Task", color = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            if (unassignedTasksList.isEmpty()) {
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
                                    items(unassignedTasksList, key = { item -> item.id }) { task ->
                                        var itemOriginX by remember { mutableStateOf(0f) }
                                        var itemOriginY by remember { mutableStateOf(0f) }

                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .onGloballyPositioned { itemCoords ->
                                                    val screenPos = itemCoords.positionInWindow()
                                                    itemOriginX = screenPos.x
                                                    itemOriginY = screenPos.y
                                                }
                                                .pointerInput(task) {
                                                    detectDragGesturesAfterLongPress(
                                                        onDragStart = { startOffset ->
                                                            active_dragged_item = task
                                                            current_pointer_x = itemOriginX + startOffset.x
                                                            current_pointer_y = itemOriginY + startOffset.y
                                                            helperLogPrinter("Long press drag triggered on task: " + task.content)
                                                        },
                                                        onDrag = { dragChange, amount ->
                                                            dragChange.consume()
                                                            current_pointer_x += amount.x
                                                            current_pointer_y += amount.y
                                                        },
                                                        onDragEnd = {
                                                            if (active_dragged_item != null) {
                                                                val dropTargetDate = findTargetDateFromCoordinates(
                                                                    current_pointer_x,
                                                                    current_pointer_y,
                                                                    dayCellScreenBoundsMap,
                                                                )

                                                                if (dropTargetDate != null) {
                                                                    val searchIndex = my_master_task_list.indexOf(active_dragged_item)
                                                                    if (searchIndex != -1) {
                                                                        my_master_task_list[searchIndex] = task.copy(assignedDate = dropTargetDate)
                                                                        globalChangeTrigger = globalChangeTrigger + 1
                                                                    }
                                                                }
                                                            }
                                                            active_dragged_item = null
                                                        },
                                                        onDragCancel = { active_dragged_item = null },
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
                                                    // Drag handle icon box
                                                    Box(
                                                        modifier = Modifier
                                                            .pointerInput(task) {
                                                                detectDragGestures(
                                                                    onDragStart = { startOffset ->
                                                                        active_dragged_item = task
                                                                        current_pointer_x = itemOriginX + startOffset.x
                                                                        current_pointer_y = itemOriginY + startOffset.y
                                                                        helperLogPrinter("Handle drag triggered on task: " + task.content)
                                                                    },
                                                                    onDrag = { dragChange, amount ->
                                                                        dragChange.consume()
                                                                        current_pointer_x += amount.x
                                                                        current_pointer_y += amount.y
                                                                    },
                                                                    onDragEnd = {
                                                                        if (active_dragged_item != null) {
                                                                            val dropTargetDate = findTargetDateFromCoordinates(
                                                                                current_pointer_x,
                                                                                current_pointer_y,
                                                                                dayCellScreenBoundsMap,
                                                                            )

                                                                            if (dropTargetDate != null) {
                                                                                val searchIndex = my_master_task_list.indexOf(active_dragged_item)
                                                                                if (searchIndex != -1) {
                                                                                    my_master_task_list[searchIndex] = task.copy(assignedDate = dropTargetDate)
                                                                                    globalChangeTrigger = globalChangeTrigger + 1
                                                                                }
                                                                            }
                                                                        }
                                                                        active_dragged_item = null
                                                                    },
                                                                    onDragCancel = { active_dragged_item = null },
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
                                                            currentEditingTaskObj = task
                                                            textFieldEditTaskValue = task.content
                                                        },
                                                    ) {
                                                        Text("Edit", color = Color(0xFF90CAF9))
                                                    }
                                                    TextButton(
                                                        onClick = {
                                                            my_master_task_list.remove(task)
                                                            globalChangeTrigger++
                                                        },
                                                    ) {
                                                        Text("Delete", color = Color(0xFFEF9A9A))
                                                    }
                                                }

                                                Spacer(Modifier.height(1.dp))

                                                // Slider row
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
                                                        onValueChange = { sliderVal ->
                                                            val findIdx = my_master_task_list.indexOf(task)
                                                            if (findIdx != -1) {
                                                                my_master_task_list[findIdx] = task.copy(durationHours = sliderVal)
                                                                globalChangeTrigger++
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

                        if (!isMobile()) {
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = close,
                                colors = ButtonDefaults.buttonColors(containerColor = toolbarColor),
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                            ) {
                                Text("Close")
                            }
                        }
                    }
                }

                // Floating Overlay Preview
                if (active_dragged_item != null) {
                    val draggedObj: Task = active_dragged_item!!
                    Card(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    current_pointer_x.roundToInt() - 100,
                                    current_pointer_y.roundToInt() - 50,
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
                            text = draggedObj.content + " (" + formatDuration(draggedObj.durationHours) + ")",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            // ADD DIALOG
            if (isAddDialogOpen) {
                AlertDialog(
                    onDismissRequest = { isAddDialogOpen = false },
                    title = { Text("Add Unassigned Task") },
                    text = {
                        OutlinedTextField(
                            value = textFieldNewTaskValue,
                            onValueChange = { textFieldNewTaskValue = it },
                            label = { Text("Task description") },
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                if (textFieldNewTaskValue.isNotBlank()) {
                                    my_master_task_list.add(Task(content = textFieldNewTaskValue))
                                    globalChangeTrigger++
                                    textFieldNewTaskValue = ""
                                    isAddDialogOpen = false
                                }
                            },
                        ) {
                            Text("Save")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { isAddDialogOpen = false }) {
                            Text("Cancel")
                        }
                    },
                )
            }

            // EDIT DIALOG
            if (currentEditingTaskObj != null) {
                AlertDialog(
                    onDismissRequest = { currentEditingTaskObj = null },
                    title = { Text("Edit Task") },
                    text = {
                        OutlinedTextField(
                            value = textFieldEditTaskValue,
                            onValueChange = { textFieldEditTaskValue = it },
                            label = { Text("Task description") },
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                if (textFieldEditTaskValue.isNotBlank()) {
                                    val editingObj = currentEditingTaskObj
                                    if (editingObj != null) {
                                        val editIdx = my_master_task_list.indexOf(editingObj)
                                        if (editIdx != -1) {
                                            my_master_task_list[editIdx] = editingObj.copy(content = textFieldEditTaskValue)
                                            globalChangeTrigger++
                                        }
                                    }
                                    currentEditingTaskObj = null
                                }
                            },
                        ) {
                            Text("Save")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { currentEditingTaskObj = null }) {
                            Text("Cancel")
                        }
                    },
                )
            }
        }

        composable("day_detail/{date}") { backStackEntry ->
            val _dummyVal2 = globalChangeTrigger
            val rawDateStr = backStackEntry.savedStateHandle.get<String>("date")
            val targetParsedDate = rawDateStr?.let { LocalDate.parse(it) } ?: LocalDate.now()

            val dayDetailTasks = ArrayList<Task>()
            var searchCounter = 0
            while (searchCounter < my_master_task_list.size) {
                val candidate = my_master_task_list[searchCounter]
                if (checkIfDateMatches(candidate, targetParsedDate)) {
                    dayDetailTasks.add(candidate)
                }
                searchCounter++
            }

            var isDetailAddOpen: Boolean by remember { mutableStateOf(false) }
            var textFieldDetailTaskValue: String by remember { mutableStateOf("") }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .applyScaffoldHorizontalPaddings()
                    .applyScaffoldBottomPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                        .applyScaffoldTopPadding(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = { myNavigationController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black,
                        )
                    }
                    Text(
                        text = "Tasks for " + targetParsedDate.toString(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Assigned Tasks (" + dayDetailTasks.size + ")",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black,
                            modifier = Modifier.weight(1f),
                        )
                        Button(onClick = { isDetailAddOpen = true }) {
                            Text("+ Add Task")
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    if (dayDetailTasks.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "No tasks assigned to this day yet.",
                                color = Color.Gray,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                        ) {
                            items(dayDetailTasks, key = { item -> item.id }) { task ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = task.content + " (" + formatDuration(task.durationHours) + ")",
                                            fontSize = 14.sp,
                                            color = Color.Black,
                                            modifier = Modifier.weight(1f),
                                        )
                                        TextButton(onClick = {
                                            val targetIdx = my_master_task_list.indexOf(task)
                                            if (targetIdx != -1) {
                                                my_master_task_list[targetIdx] = task.copy(assignedDate = null)
                                                globalChangeTrigger++
                                            }
                                        }) {
                                            Text("Unassign", color = Color.Blue)
                                        }
                                        TextButton(onClick = {
                                            my_master_task_list.remove(task)
                                            globalChangeTrigger++
                                        }) {
                                            Text("Delete", color = Color.Red)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isDetailAddOpen) {
                AlertDialog(
                    onDismissRequest = { isDetailAddOpen = false },
                    title = { Text("Add Task for " + targetParsedDate.toString()) },
                    text = {
                        OutlinedTextField(
                            value = textFieldDetailTaskValue,
                            onValueChange = { textFieldDetailTaskValue = it },
                            label = { Text("Task description") },
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                if (textFieldDetailTaskValue.isNotBlank()) {
                                    my_master_task_list.add(Task(content = textFieldDetailTaskValue, assignedDate = targetParsedDate))
                                    globalChangeTrigger++
                                    textFieldDetailTaskValue = ""
                                    isDetailAddOpen = false
                                }
                            },
                        ) {
                            Text("Save")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { isDetailAddOpen = false }) {
                            Text("Cancel")
                        }
                    },
                )
            }
        }
    }
}

@Preview
@Composable
private fun Example3Preview() {
    Example3Page()
}
