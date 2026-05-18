package com.straplakis.loginmanagementapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.straplakis.loginmanagementapp.data.model.CalendarEvent
import com.straplakis.loginmanagementapp.data.model.CalendarLesson
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    lessons: List<CalendarLesson>,
    onOpenProfile: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenTeachers: () -> Unit,
    onOpenLessons: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val events = remember(lessons) { buildCalendarEvents(lessons) }

    val todayCalendar = remember { Calendar.getInstance() }
    var visibleMonth by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDate by remember {
        mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.US).format(todayCalendar.time))
    }

    var moreMenuExpanded by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val monthTitleFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.US) }

    val selectedDayEvents = remember(events, selectedDate) {
        events.filter { it.date == selectedDate }
    }

    val gradient = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
            MaterialTheme.colorScheme.background
        )
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(horizontal = 14.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = "Main Menu",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    NavigationDrawerItem(
                        label = { Text("Profile") },
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        selected = false,
                        shape = RoundedCornerShape(16.dp),
                        onClick = {
                            scope.launch { drawerState.close() }
                            onOpenProfile()
                        }
                    )

                    NavigationDrawerItem(
                        label = { Text("My Orders") },
                        icon = { Icon(Icons.Default.ReceiptLong, contentDescription = null) },
                        selected = false,
                        shape = RoundedCornerShape(16.dp),
                        onClick = {
                            scope.launch { drawerState.close() }
                            onOpenOrders()
                        }
                    )

                    NavigationDrawerItem(
                        label = { Text("My Teachers") },
                        icon = { Icon(Icons.Default.Person, contentDescription = null) },
                        selected = false,
                        shape = RoundedCornerShape(16.dp),
                        onClick = {
                            scope.launch { drawerState.close() }
                            onOpenTeachers()
                        }
                    )

                    NavigationDrawerItem(
                        label = { Text("My Subscriptions") },
                        icon = { Icon(Icons.Default.Subscriptions, contentDescription = null) },
                        selected = false,
                        shape = RoundedCornerShape(16.dp),
                        onClick = {
                            scope.launch { drawerState.close() }
                            onOpenLessons()
                        }
                    )

                    NavigationDrawerItem(
                        label = { Text("My Calendar") },
                        icon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
                        selected = true,
                        shape = RoundedCornerShape(16.dp),
                        onClick = {
                            scope.launch { drawerState.close() }
                            onOpenCalendar()
                        }
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "Login Management App",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "My Calendar",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch { drawerState.open() }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu"
                            )
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { moreMenuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More"
                                )
                            }

                            DropdownMenu(
                                expanded = moreMenuExpanded,
                                onDismissRequest = { moreMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Settings, contentDescription = null)
                                    },
                                    onClick = {
                                        moreMenuExpanded = false
                                        onOpenSettings()
                                    }
                                )

                                HorizontalDivider()

                                DropdownMenuItem(
                                    text = { Text("Logout") },
                                    leadingIcon = {
                                        Icon(Icons.Default.Logout, contentDescription = null)
                                    },
                                    onClick = {
                                        moreMenuExpanded = false
                                        onLogout()
                                    }
                                )
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(gradient)
                    .padding(innerPadding)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(5.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    val newMonth = visibleMonth.clone() as Calendar
                                    newMonth.add(Calendar.MONTH, -1)
                                    visibleMonth = newMonth
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ChevronLeft,
                                    contentDescription = "Previous month"
                                )
                            }

                            Text(
                                text = monthTitleFormat.format(visibleMonth.time),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            IconButton(
                                onClick = {
                                    val newMonth = visibleMonth.clone() as Calendar
                                    newMonth.add(Calendar.MONTH, 1)
                                    visibleMonth = newMonth
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = "Next month"
                                )
                            }
                        }

                        CalendarMonthGrid(
                            visibleMonth = visibleMonth,
                            selectedDate = selectedDate,
                            eventDates = events.map { it.date }.toSet(),
                            onDateSelected = { selectedDate = it }
                        )
                    }
                }

                Text(
                    text = "Events for $selectedDate",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                if (selectedDayEvents.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Text(
                            text = "No events for this day.",
                            modifier = Modifier.padding(14.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(selectedDayEvents) { event ->
                            CalendarEventCard(event = event)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarMonthGrid(
    visibleMonth: Calendar,
    selectedDate: String,
    eventDates: Set<String>,
    onDateSelected: (String) -> Unit
) {
    val displayDateFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.US) }

    val calendar = visibleMonth.clone() as Calendar
    calendar.set(Calendar.DAY_OF_MONTH, 1)

    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

    val mondayBasedOffset = when (firstDayOfWeek) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        Calendar.SUNDAY -> 6
        else -> 0
    }

    val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val totalCells = mondayBasedOffset + daysInMonth
    val rows = (totalCells + 6) / 7

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            dayLabels.forEach { label ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        for (row in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val cellIndex = row * 7 + col
                    val dayNumber = cellIndex - mondayBasedOffset + 1

                    if (dayNumber in 1..daysInMonth) {
                        val dayCalendar = visibleMonth.clone() as Calendar
                        dayCalendar.set(Calendar.DAY_OF_MONTH, dayNumber)
                        val dateString = displayDateFormat.format(dayCalendar.time)

                        CalendarDayCell(
                            dayNumber = dayNumber,
                            isSelected = dateString == selectedDate,
                            hasEvent = eventDates.contains(dateString),
                            onClick = { onDateSelected(dateString) },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarDayCell(
    dayNumber: Int,
    isSelected: Boolean,
    hasEvent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor =
        if (isSelected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surface

    val textColor =
        if (isSelected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier
            .height(42.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = dayNumber.toString(),
            color = textColor,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )

        Spacer(modifier = Modifier.height(2.dp))

        if (hasEvent) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.primary
                    )
            )
        } else {
            Spacer(modifier = Modifier.height(5.dp))
        }
    }
}

@Composable
fun CalendarEventCard(event: CalendarEvent) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = "Calendar Event",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Text(
                        text = event.dayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = event.date,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = event.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Time: ${event.startTime} - ${event.endTime}",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "Order: #${event.orderId}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = "Status: ${event.status.replaceFirstChar { it.uppercase() }}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun buildCalendarEvents(lessons: List<CalendarLesson>): List<CalendarEvent> {
    val events = mutableListOf<CalendarEvent>()

    val dbDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val displayDateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.US)
    val dayNameFormat = SimpleDateFormat("EEEE", Locale.US)

    lessons.forEach { lesson ->
        if (
            lesson.startDate.isBlank() ||
            lesson.endDate.isBlank() ||
            lesson.startTime.isBlank() ||
            lesson.endTime.isBlank() ||
            lesson.schedule.isBlank()
        ) {
            return@forEach
        }

        try {
            val startDate = dbDateFormat.parse(lesson.startDate) ?: return@forEach
            val endDate = dbDateFormat.parse(lesson.endDate) ?: return@forEach

            val selectedDays = lesson.schedule
                .split(",")
                .map { it.trim().lowercase(Locale.US) }
                .filter { it.isNotBlank() }

            val calendar = Calendar.getInstance()
            calendar.time = startDate

            while (!calendar.time.after(endDate)) {
                val currentDayName = dayNameFormat.format(calendar.time).lowercase(Locale.US)

                if (selectedDays.any { it == currentDayName }) {
                    events.add(
                        CalendarEvent(
                            date = displayDateFormat.format(calendar.time),
                            dayName = dayNameFormat.format(calendar.time),
                            title = lesson.title,
                            startTime = lesson.startTime,
                            endTime = lesson.endTime,
                            orderId = lesson.orderId,
                            status = lesson.status
                        )
                    )
                }

                calendar.add(Calendar.DAY_OF_MONTH, 1)
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    return events.sortedBy { parseDisplayDateForSort(it.date) }
}

private fun parseDisplayDateForSort(date: String): String {
    return try {
        val parts = date.split("/")
        "${parts[2]}${parts[1]}${parts[0]}"
    } catch (e: Exception) {
        date
    }
}