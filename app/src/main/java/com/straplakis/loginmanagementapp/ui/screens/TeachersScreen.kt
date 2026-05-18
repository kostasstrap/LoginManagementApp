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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.straplakis.loginmanagementapp.data.model.TeacherItem
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeachersScreen(
    teachers: List<TeacherItem>,
    onOpenProfile: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenTeachers: () -> Unit,
    onOpenLessons: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit,
    onSubscriptionClick: (Int) -> Unit
) {
    var selectedSort by remember { mutableStateOf("A-Z") }
    var expandedSort by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var moreMenuExpanded by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val filteredTeachers = remember(teachers, searchText, selectedSort) {
        var result = if (searchText.isBlank()) {
            teachers
        } else {
            teachers.filter { teacher ->
                teacher.name.contains(searchText, ignoreCase = true) ||
                        teacher.details.specialty.contains(searchText, ignoreCase = true) ||
                        teacher.details.shortBio.contains(searchText, ignoreCase = true) ||
                        teacher.lessons.any { lesson ->
                            lesson.title.contains(searchText, ignoreCase = true)
                        }
            }
        }

        result = when (selectedSort) {
            "Z-A" -> result.sortedByDescending { it.name.lowercase() }
            else -> result.sortedBy { it.name.lowercase() }
        }

        result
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
                        selected = true,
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
                        selected = false,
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
                            text = "My Teachers",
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
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Search teacher or subscription") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                ExposedDropdownMenuBox(
                    expanded = expandedSort,
                    onExpandedChange = { expandedSort = !expandedSort }
                ) {
                    OutlinedTextField(
                        value = selectedSort,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Sort") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSort)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = expandedSort,
                        onDismissRequest = { expandedSort = false }
                    ) {
                        listOf("A-Z", "Z-A").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    selectedSort = option
                                    expandedSort = false
                                }
                            )
                        }
                    }
                }

                if (filteredTeachers.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No teachers found.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredTeachers) { teacher ->
                            TeacherCard(
                                teacher = teacher,
                                onSubscriptionClick = onSubscriptionClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherCard(
    teacher: TeacherItem,
    onSubscriptionClick: (Int) -> Unit
) {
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (teacher.details.icon.isNotBlank()) {
                    AsyncImage(
                        model = teacher.details.icon,
                        contentDescription = teacher.name,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )

                    Spacer(modifier = Modifier.width(12.dp))
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = teacher.details.name.ifBlank { teacher.name },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (teacher.details.specialty.isNotBlank()) {
                        Text(
                            text = teacher.details.specialty,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (teacher.details.shortBio.isNotBlank()) {
                Text(
                    text = teacher.details.shortBio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (teacher.details.bio.isNotBlank()) {
                Text(
                    text = teacher.details.bio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (teacher.lessons.isNotEmpty()) {
                HorizontalDivider()

                Text(
                    text = "Subscriptions",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                teacher.lessons.forEach { lesson ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "• ${lesson.title}",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.clickable {
                                onSubscriptionClick(lesson.productId)
                            }
                        )

                        Text(
                            text = "Days: ${lesson.schedule.ifBlank { "No schedule available" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
            }
        }
    }
}