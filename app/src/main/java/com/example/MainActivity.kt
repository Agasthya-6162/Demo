package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.*
import com.example.ui.components.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CollegeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Simple sealed classes for lightweight routing
sealed class Screen {
    object Dashboard : Screen()
    object Notes : Screen()
    object Website : Screen()
    object GroupChat : Screen()
    object ClassTodo : Screen()
    object Events : Screen()
    object Chatbot : Screen()
    object Attendance : Screen()
    object Notifications : Screen()
    object Profile : Screen()
    object UserApprovals : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp() {
    val context = LocalContext.current
    val app = context.applicationContext as Application
    val viewModel: CollegeViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return CollegeViewModel(app) as T
        }
    })

    // Navigation Backstack management
    val backstack = remember { mutableStateListOf<Screen>(Screen.Dashboard) }
    val currentScreen = backstack.lastOrNull() ?: Screen.Dashboard

    // Retrieve active logged-in user context
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    // Intercept hardware system back gesture
    BackHandler(enabled = backstack.size > 1) {
        if (backstack.size > 1) {
            backstack.removeLast()
        }
    }

    if (currentUser == null) {
        AuthScreen(viewModel = viewModel)
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Elegant slide & fade transition between sub-screens
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        slideInHorizontally(
                            animationSpec = tween(250),
                            initialOffsetX = { fullWidth -> if (targetState == Screen.Dashboard) -fullWidth else fullWidth }
                        ) + fadeIn(animationSpec = tween(250)) togetherWith
                                slideOutHorizontally(
                                    animationSpec = tween(250),
                                    targetOffsetX = { fullWidth -> if (targetState == Screen.Dashboard) fullWidth else -fullWidth }
                                ) + fadeOut(animationSpec = tween(250))
                    },
                    label = "ScreenTransition"
                ) { screen ->
                    when (screen) {
                        is Screen.Dashboard -> {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigate = { backstack.add(it) }
                            )
                        }
                        is Screen.Notes -> {
                            NotesScreen(
                                viewModel = viewModel,
                                onBack = { backstack.removeLast() }
                            )
                        }
                        is Screen.Website -> {
                            WebsiteScreen(
                                onBack = { backstack.removeLast() }
                            )
                        }
                        is Screen.GroupChat -> {
                            GroupChatScreen(
                                viewModel = viewModel,
                                onBack = { backstack.removeLast() }
                            )
                        }
                        is Screen.ClassTodo -> {
                            ClassTodoScreen(
                                viewModel = viewModel,
                                onBack = { backstack.removeLast() }
                            )
                        }
                        is Screen.Events -> {
                            EventsScreen(
                                viewModel = viewModel,
                                onBack = { backstack.removeLast() }
                            )
                        }
                        is Screen.Chatbot -> {
                            ChatbotScreen(
                                viewModel = viewModel,
                                onBack = { backstack.removeLast() }
                            )
                        }
                        is Screen.Attendance -> {
                            AttendanceScreen(
                                viewModel = viewModel,
                                onBack = { backstack.removeLast() }
                            )
                        }
                        is Screen.Notifications -> {
                            NotificationScreen(
                                viewModel = viewModel,
                                onBack = { backstack.removeLast() }
                            )
                        }
                        is Screen.Profile -> {
                            ProfileScreen(
                                viewModel = viewModel,
                                onBack = { backstack.removeLast() }
                            )
                        }
                        is Screen.UserApprovals -> {
                            UserApprovalsScreen(
                                viewModel = viewModel,
                                onBack = { backstack.removeLast() }
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Screen Component 1: DASHBOARD (Exact Match to Design Image!)
// -------------------------------------------------------------
@Composable
fun DashboardScreen(
    viewModel: CollegeViewModel,
    onNavigate: (Screen) -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val isUserAdmin = currentUser?.role == "ADMIN"
    val profileState by viewModel.profile.collectAsStateWithLifecycle(initialValue = null)
    val currentProfile = profileState ?: Profile(fullName = currentUser?.fullName ?: "Guest", department = "Pharmacy", avatarId = 0)

    var showEditProfileDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6)) // Pleasant greyish light background
    ) {
        // --- 1. Top Vibrant Blue Profile Header Panel ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF03A9F4), Color(0xFF0284C7)) // Matching light blue exactly!
                    )
                )
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth(0.60f)
            ) {
                Text(
                    text = "College App",
                    fontSize = 26.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                // User Customized Name
                Text(
                    text = currentUser?.fullName ?: "Guest User",
                    fontSize = 20.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                // User Department / Role
                Text(
                    text = "Role: ${currentUser?.role ?: "STAFF"}",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Normal
                )
            }

            // High Fidelity action buttons in top-right!
            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isUserAdmin) {
                    Button(
                        onClick = { onNavigate(Screen.UserApprovals) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF59E0B), // Vibrant Gold
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approvals", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                IconButton(
                    onClick = { viewModel.logoutAccount() },
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.2f), shape = CircleShape)
                        .size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Logout",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // --- 2. 9-Item Rounded Grid System ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val notificationsList by viewModel.notifications.collectAsStateWithLifecycle(emptyList())
            val unreadCount = notificationsList.count { !it.isRead }

            val menuItems = listOf(
                DashboardItem("Notes", Screen.Notes) { NotesIcon() },
                DashboardItem("Website", Screen.Website) { WebsiteIcon() },
                DashboardItem("Group Chat", Screen.GroupChat) { GroupChatIcon() },
                DashboardItem("Class TODO", Screen.ClassTodo) { ClassTodoIcon() },
                DashboardItem("Events", Screen.Events) { EventsIcon() },
                DashboardItem("Chatbot", Screen.Chatbot) { ChatbotIcon() },
                DashboardItem("Attendance", Screen.Attendance) { AttendanceIcon() },
                DashboardItem("Notifications", Screen.Notifications) { NotificationsIcon() },
                DashboardItem("My Profile", Screen.Profile) { ProfileIcon() }
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(menuItems) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(154.dp)
                            .shadow(elevation = 6.dp, shape = RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .testTag("dashboard_card_${item.name.lowercase().replace(" ", "_").replace("my_", "")}")
                            .clickable { onNavigate(item.screen) },
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // High Fidelity Icon render
                            Box(
                                modifier = Modifier
                                    .size(76.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                item.iconContent()
                                if (item.name == "Notifications" && unreadCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .align(Alignment.TopEnd)
                                            .background(Color(0xFFEF4444), shape = CircleShape)
                                            .testTag("badge_unread_count"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = unreadCount.toString(),
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            // Label Text
                            Text(
                                text = item.name,
                                fontSize = 15.sp,
                                color = Color(0xFF475569),
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }

    // --- Profile Editor Bottom Dialog ---
    if (showEditProfileDialog) {
        var tempName by remember { mutableStateOf(currentProfile.fullName) }
        var tempDept by remember { mutableStateOf(currentProfile.department) }
        var tempAvatarId by remember { mutableStateOf(currentProfile.avatarId) }

        Dialog(onDismissRequest = { showEditProfileDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Customize Profile",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E3A8A)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Student Full Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_name_field"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = tempDept,
                        onValueChange = { tempDept = it },
                        label = { Text("Department / Branch") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_dept_field"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Choose Avatar Design",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF475569),
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(0, 1, 2).forEach { id ->
                            val color = when (id) {
                                1 -> Color(0xFF10B981)
                                2 -> Color(0xFFEC4899)
                                else -> Color(0xFFF59E0B)
                            }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(color.copy(alpha = if (tempAvatarId == id) 1f else 0.4f))
                                    .clickable { tempAvatarId = id }
                                    .border(
                                        width = if (tempAvatarId == id) 3.dp else 0.dp,
                                        color = Color(0xFF1E3A8A),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (tempAvatarId == id) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { showEditProfileDialog = false }
                        ) {
                            Text("Cancel", color = Color(0xFF64748B))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.updateProfile(tempName, tempDept, tempAvatarId)
                                showEditProfileDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                        ) {
                            Text("Save Changes")
                        }
                    }
                }
            }
        }
    }
}

// Data class representation for lazy grid entries
data class DashboardItem(
    val name: String,
    val screen: Screen,
    val iconContent: @Composable () -> Unit
)

// -------------------------------------------------------------
// Screen Component 2: NOTES MODULE
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    viewModel: CollegeViewModel,
    onBack: () -> Unit
) {
    val notesState by viewModel.notes.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("All") }
    var showAddNoteDialog by remember { mutableStateOf(false) }

    val tagsList = listOf("All", "IT", "Database", "Maths", "General")

    val filteredNotes = notesState.filter {
        (selectedTag == "All" || it.tag.equals(selectedTag, ignoreCase = true)) &&
                (it.title.contains(searchQuery, ignoreCase = true) || it.content.contains(searchQuery, ignoreCase = true))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // App bar
        TopAppBar(
            title = { Text("College Notes Library", fontWeight = FontWeight.Bold, color = Color.White) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("btn_notes_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            actions = {
                IconButton(onClick = { showAddNoteDialog = true }, modifier = Modifier.testTag("btn_add_note")) {
                    Icon(Icons.Default.Add, contentDescription = "Add Note", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0284C7))
        )

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search academic notes...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("notes_search_field"),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF0284C7),
                unfocusedBorderColor = Color(0xFFE2E8F0)
            )
        )

        // Tags flow row
        ScrollableTabRow(
            selectedTabIndex = tagsList.indexOf(selectedTag),
            edgePadding = 16.dp,
            divider = {},
            indicator = {},
            containerColor = Color.Transparent,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            tagsList.forEach { tag ->
                val isSelected = tag == selectedTag
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) Color(0xFF0284C7) else Color(0xFFE2E8F0))
                        .clickable { selectedTag = tag }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("notes_tag_$tag")
                ) {
                    Text(
                        text = tag,
                        color = if (isSelected) Color.White else Color(0xFF475569),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Note lists
        if (filteredNotes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No notes found matching query",
                        fontSize = 16.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredNotes, key = { it.id }) { note ->
                    val tagBgColor = when (note.tag.lowercase()) {
                        "it" -> Color(0xFFE0F2FE)
                        "database" -> Color(0xFFECFDF5)
                        "maths" -> Color(0xFFFAF5FF)
                        else -> Color(0xFFF1F5F9)
                    }
                    val tagTxtColor = when (note.tag.lowercase()) {
                        "it" -> Color(0xFF0369A1)
                        "database" -> Color(0xFF047857)
                        "maths" -> Color(0xFF6B21A8)
                        else -> Color(0xFF475569)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("note_card_${note.id}"),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Subject Tag
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(tagBgColor)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = note.tag.uppercase(),
                                        color = tagTxtColor,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Delete Button
                                IconButton(
                                    onClick = { viewModel.deleteNote(note.id) },
                                    modifier = Modifier
                                        .size(24.dp)
                                        .testTag("delete_note_${note.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = note.title,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = note.content,
                                fontSize = 14.sp,
                                color = Color(0xFF475569),
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            val dateStr = SimpleDateFormat("dd MMM, yyyy - hh:mm a", Locale.getDefault()).format(Date(note.timestamp))
                            Text(
                                text = "Revision saved: $dateStr",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }
        }
    }

    // Add Note Dialog modal
    if (showAddNoteDialog) {
        var tempTitle by remember { mutableStateOf("") }
        var tempTag by remember { mutableStateOf("General") }
        var tempContent by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddNoteDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Add Revision Note", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF1E3A8A))
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = tempTitle,
                        onValueChange = { tempTitle = it },
                        label = { Text("Topic/Title") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_note_title"),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Subject / Category tag", fontSize = 13.sp, color = Color(0xFF475569), modifier = Modifier.align(Alignment.Start))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("General", "IT", "Database", "Maths").forEach { opt ->
                            val isSel = opt == tempTag
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) Color(0xFF0284C7) else Color(0xFFE2E8F0))
                                    .clickable { tempTag = opt }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(opt, color = if (isSel) Color.White else Color(0xFF475569), fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = tempContent,
                        onValueChange = { tempContent = it },
                        label = { Text("Note Summary / Code Summary") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .testTag("input_note_content"),
                        maxLines = 6
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddNoteDialog = false }) {
                            Text("Cancel", color = Color(0xFF475569))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (tempTitle.isNotBlank() && tempContent.isNotBlank()) {
                                    viewModel.addNote(tempTitle, tempTag, tempContent)
                                    showAddNoteDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                        ) {
                            Text("Create Note")
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Screen Component 3: WEBSITE MODULE (Offline Campus Portal)
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebsiteScreen(onBack: () -> Unit) {
    var selectedTabItem by remember { mutableStateOf(0) }
    val portalTabs = listOf("Course Guides", "Staff", "Fees & Admissions", "Campus Contact")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
    ) {
        // App bar
        TopAppBar(
            title = { Text("IT Department Portal", fontWeight = FontWeight.Bold, color = Color.White) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("btn_website_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0284C7))
        )

        // Portal Tab Bar selector
        ScrollableTabRow(
            selectedTabIndex = selectedTabItem,
            divider = {},
            containerColor = Color.White,
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabItem]),
                    color = Color(0xFF0284C7)
                )
            }
        ) {
            portalTabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTabItem == idx,
                    onClick = { selectedTabItem = idx },
                    text = { Text(label, fontWeight = FontWeight.Medium, fontSize = 13.sp) },
                    selectedContentColor = Color(0xFF0284C7),
                    unselectedContentColor = Color(0xFF64748B)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Content panel based on selected index tabs
        Card(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                when (selectedTabItem) {
                    0 -> { // Course guidelines
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item {
                                Text("IT Syllabus & Semester Paths", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1E3A8A))
                                Text("A brief guide to third-year branch credits:", fontSize = 13.sp, color = Color(0xFF64748B))
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            item {
                                CourseRow("Semester 3 (Core Core)", "Data Structures (DS), OOPs using Kotlin, Digital Logic systems")
                            }
                            item {
                                CourseRow("Semester 4 (Software Architecture)", "Embedded IoT development, Computer Networks systems, Database Engine construction")
                            }
                            item {
                                CourseRow("Semester 5 (Specialization)", "Cloud Engineering platforms, Generative AI Application development with Android")
                            }
                        }
                    }
                    1 -> { // Professor list
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item {
                                Text("IT Faculty Directory", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1E3A8A))
                                Text("Reach out to your course instructors:", fontSize = 13.sp, color = Color(0xFF64748B))
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            item {
                                ProfessorItem("Dr. Richard Henderson", "Head of Mobile & Cloud Labs", "r.henderson@campus.edu")
                            }
                            item {
                                ProfessorItem("Prof. Sarah Jenkins", "Lead Data Structures Instructor", "s.jenkins@campus.edu")
                            }
                            item {
                                ProfessorItem("Dr. Alan Turing III", "Database Management Systems", "a.turing@campus.edu")
                            }
                        }
                    }
                    2 -> { // Admissions & Financial eligibility info
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            item {
                                Text("Admissions & Scholarships", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1E3A8A))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Fee Structure FY-2026/27:", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                                Text("• Regular Merit Quota: $2,450 per semester\n• Management Quota: $4,800 per semester", fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("Merit Scholarships eligibility:", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                                Text("Students maintaining a GPA Above 3.75 can apply for a 45% tuition discount. Reach out to Dr. Richard in office #402.", fontSize = 14.sp)
                            }
                        }
                    }
                    3 -> { // Campus Contacts submit simulator
                        var cMessage by remember { mutableStateOf("") }
                        var isSubmitted by remember { mutableStateOf(false) }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Student Online Helpdesk", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1E3A8A))
                            Text("Submit dynamic request or inquiry straight to College Registrar office:", fontSize = 13.sp, color = Color(0xFF64748B))

                            if (isSubmitted) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFECFDF5))
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("✓ Request submitted! The staff will get back to you within 24 hours.", color = Color(0xFF047857), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                }
                            } else {
                                OutlinedTextField(
                                    value = cMessage,
                                    onValueChange = { cMessage = it },
                                    label = { Text("How can we help? (e.g. fee payment issues, semester exams query)") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .testTag("helpdesk_feedback_field"),
                                    maxLines = 6
                                )

                                Button(
                                    onClick = {
                                        if (cMessage.isNotBlank()) {
                                            isSubmitted = true
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                                ) {
                                    Text("Submit Online Ticket")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CourseRow(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(description, color = Color(0xFF475569), fontSize = 13.sp)
        }
    }
}

@Composable
fun ProfessorItem(name: String, role: String, email: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(name, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B), fontSize = 14.sp)
            Text(role, color = Color(0xFF64748B), fontSize = 12.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(email, color = Color(0xFF0284C7), fontSize = 12.sp)
        }
    }
}

// -------------------------------------------------------------
// Screen Component 4: GROUP CHATROOM
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupChatScreen(
    viewModel: CollegeViewModel,
    onBack: () -> Unit
) {
    val messages by viewModel.groupMessages.collectAsStateWithLifecycle()
    val typingUser by viewModel.isGroupTyping.collectAsStateWithLifecycle()
    var inputMsg by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE5E7EB)) // Standard messenger canvas color
    ) {
        // App top header bar
        TopAppBar(
            title = {
                Column {
                    Text("Sem-3 IT Students", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    Text("4 Students online", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("btn_chat_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            actions = {
                IconButton(onClick = { viewModel.clearChat("GROUP") }, modifier = Modifier.testTag("btn_clear_chat")) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear Chat", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0284C7))
        )

        // Text Message streams
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val bubbleColor = if (msg.isUser) Color(0xFF03A9F4) else Color.White
                val textColor = if (msg.isUser) Color.White else Color(0xFF1F2937)
                val alignment = if (msg.isUser) Alignment.End else Alignment.Start

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = alignment
                ) {
                    // Sender info
                    if (!msg.isUser) {
                        Text(
                            text = msg.sender,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4B5563),
                            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                        )
                    }

                    // Text Bubble
                    Card(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (msg.isUser) 16.dp else 0.dp,
                            bottomEnd = if (msg.isUser) 0.dp else 16.dp
                        ),
                        colors = CardDefaults.cardColors(containerColor = bubbleColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .testTag("chat_bubble_${msg.id}")
                    ) {
                        Text(
                            text = msg.text,
                            fontSize = 14.sp,
                            color = textColor,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Simulated typing buddy
            if (typingUser != null) {
                item {
                    Row(
                        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$typingUser is typing...",
                            fontSize = 11.sp,
                            color = Color.DarkGray,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }
        }

        // Input bottom bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 4.dp,
            color = Color.White
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputMsg,
                    onValueChange = { inputMsg = it },
                    placeholder = { Text("Write classmate broadcast...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("group_input_field"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0284C7)
                    )
                )

                IconButton(
                    onClick = {
                        if (inputMsg.trim().isNotBlank()) {
                            viewModel.sendGroupMessage(inputMsg)
                            inputMsg = ""
                            focusManager.clearFocus()
                        }
                    },
                    modifier = Modifier
                        .background(Color(0xFF0284C7), shape = CircleShape)
                        .testTag("send_group_msg_btn")
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Screen Component 5: CLASS TODO SCREEN
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassTodoScreen(
    viewModel: CollegeViewModel,
    onBack: () -> Unit
) {
    val todos by viewModel.todos.collectAsStateWithLifecycle()
    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskPriority by remember { mutableStateOf("Medium") }
    var filterCompletedState by remember { mutableStateOf("All") } // "All", "Active", "Completed"

    val filteredList = todos.filter {
        when (filterCompletedState) {
            "Active" -> !it.isCompleted
            "Completed" -> it.isCompleted
            else -> true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
    ) {
        // App top header
        TopAppBar(
            title = { Text("Assignments Homework", fontWeight = FontWeight.Bold, color = Color.White) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("btn_todo_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0284C7))
        )

        // 1. Create task inline field
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Add Class Task / Lab Goal",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF1E3A8A)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        placeholder = { Text("Enter task summary...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_todo_title"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF0284C7)
                        )
                    )

                    Button(
                        onClick = {
                            if (newTaskTitle.trim().isNotBlank()) {
                                viewModel.addTodo(
                                    title = newTaskTitle,
                                    description = "College Class assignment task",
                                    dueDate = "2026-06-25",
                                    priority = newTaskPriority
                                )
                                newTaskTitle = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        modifier = Modifier.testTag("btn_submit_todo")
                    ) {
                        Text("Add")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Priority switcher
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Priority Level:", fontSize = 12.sp, color = Color(0xFF475569))
                    listOf("High", "Medium", "Low").forEach { prior ->
                        val isPicked = newTaskPriority == prior
                        val priorColor = when (prior) {
                            "High" -> Color(0xFFEF4444)
                            "Medium" -> Color(0xFFF59E0B)
                            else -> Color(0xFF3B82F6)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isPicked) priorColor else Color(0xFFE2E8F0))
                                .clickable { newTaskPriority = prior }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("todo_add_prio_$prior")
                        ) {
                            Text(
                                prior,
                                fontSize = 11.sp,
                                color = if (isPicked) Color.White else Color(0xFF475569),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Toggle state filter
        TabRow(
            selectedTabIndex = when (filterCompletedState) {
                "Active" -> 1
                "Completed" -> 2
                else -> 0
            },
            divider = {},
            containerColor = Color.Transparent,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
        ) {
            listOf("All", "Active", "Completed").forEach { state ->
                Tab(
                    selected = filterCompletedState == state,
                    onClick = { filterCompletedState = state },
                    text = { Text(state, fontSize = 13.sp) },
                    selectedContentColor = Color(0xFF0284C7),
                    unselectedContentColor = Color(0xFF64748B)
                )
            }
        }

        // Todo List details
        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Your task directory is empty!", color = Color(0xFF64748B))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredList, key = { it.id }) { item ->
                    val priorityColor = when (item.priority) {
                        "High" -> Color(0xFFEF4444)
                        "Medium" -> Color(0xFFF59E0B)
                        else -> Color(0xFF3B82F6)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("todo_card_${item.id}"),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Checkbox task
                            Checkbox(
                                checked = item.isCompleted,
                                onCheckedChange = { viewModel.toggleTodo(item) },
                                modifier = Modifier.testTag("checkbox_${item.id}")
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (item.isCompleted) Color(0xFF94A3B8) else Color(0xFF1E293B),
                                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(priorityColor.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            item.priority,
                                            color = priorityColor,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        text = "Due: ${item.dueDate}",
                                        fontSize = 10.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }

                            IconButton(
                                onClick = { viewModel.deleteTodo(item.id) },
                                modifier = Modifier.testTag("btn_delete_todo_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Screen Component 6: EVENTS SCHEDULER BOARD
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    viewModel: CollegeViewModel,
    onBack: () -> Unit
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    var showAddEventDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
    ) {
        // App top bar
        TopAppBar(
            title = { Text("College Events & Calendars", fontWeight = FontWeight.Bold, color = Color.White) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("btn_events_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            actions = {
                IconButton(onClick = { showAddEventDialog = true }, modifier = Modifier.testTag("btn_add_event")) {
                    Icon(Icons.Default.Add, contentDescription = "Add Event", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0284C7))
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Text(
                    text = "Upcoming Schedules",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF1E3A8A)
                )
                Text(
                    text = "Never miss workshops, hackathons or classes",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (events.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No scheduled events listed", color = Color(0xFF64748B))
                    }
                }
            } else {
                items(events, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("event_card_${item.id}"),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )

                                IconButton(
                                    onClick = { viewModel.deleteEvent(item.id) },
                                    modifier = Modifier
                                        .size(24.dp)
                                        .testTag("btn_delete_event_${item.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.DateRange, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${item.date}  •  ${item.time}",
                                    fontSize = 13.sp,
                                    color = Color(0xFF475569)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))

                            // Location row
                            if (item.location.isNotBlank()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF0ea5e9), modifier = Modifier.size(16.dp))
                                    Text(
                                        text = item.location,
                                        fontSize = 13.sp,
                                        color = Color(0xFF0284C7)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            if (item.description.isNotBlank()) {
                                Text(
                                    text = item.description,
                                    fontSize = 13.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Event Dialog modal
    if (showAddEventDialog) {
        var tempTitle by remember { mutableStateOf("") }
        var tempDate by remember { mutableStateOf("") }
        var tempTime by remember { mutableStateOf("") }
        var tempLoc by remember { mutableStateOf("") }
        var tempDesc by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddEventDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Add College Event", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF1E3A8A))

                    OutlinedTextField(
                        value = tempTitle,
                        onValueChange = { tempTitle = it },
                        label = { Text("Event Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_event_title"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = tempDate,
                        onValueChange = { tempDate = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_event_date"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = tempTime,
                        onValueChange = { tempTime = it },
                        label = { Text("Time (e.g. 02:00 PM)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_event_time"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = tempLoc,
                        onValueChange = { tempLoc = it },
                        label = { Text("Location Hall / Classroom") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_event_loc"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = tempDesc,
                        onValueChange = { tempDesc = it },
                        label = { Text("Details Description") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .testTag("input_event_desc")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddEventDialog = false }) {
                            Text("Cancel", color = Color(0xFF475569))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (tempTitle.isNotBlank() && tempDate.isNotBlank()) {
                                    viewModel.addEvent(
                                        title = tempTitle,
                                        date = tempDate,
                                        time = tempTime,
                                        location = tempLoc,
                                        description = tempDesc
                                    )
                                    showAddEventDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                        ) {
                            Text("Create Event")
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Screen Component 7: CAMPUS BUDDY AI CHATBOT
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen(
    viewModel: CollegeViewModel,
    onBack: () -> Unit
) {
    val messages by viewModel.chatbotMessages.collectAsStateWithLifecycle()
    val isLoading by viewModel.isChatbotLoading.collectAsStateWithLifecycle()
    var inputQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
    ) {
        // App top header
        TopAppBar(
            title = {
                Column {
                    Text("Campus Buddy AI", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    Text("Powered by Gemini 3.5 Flash", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("btn_bot_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            },
            actions = {
                IconButton(onClick = { viewModel.clearChat("BOT") }, modifier = Modifier.testTag("btn_clear_bot_chat")) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear Conversation", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0284C7))
        )

        // Chat logs lazy lists
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillParentMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            ChatbotIcon(modifier = Modifier.size(72.dp))
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                "Ask Campus Buddy anything about your classes, coding advice, timetable, or DBMS preparation!",
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val isBot = !msg.isUser
                    val cardBgColor = if (isBot) Color.White else Color(0xFF0EA5E9)
                    val txtColor = if (isBot) Color(0xFF1E293B) else Color.White
                    val alignment = if (isBot) Alignment.Start else Alignment.End

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = alignment
                    ) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = if (isBot) Arrangement.Start else Arrangement.End,
                            modifier = Modifier.widthIn(max = 290.dp)
                        ) {
                            if (isBot) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE2E8F0)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }

                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                                border = if (isBot) BorderStroke(1.dp, Color(0xFFE2E8F0)) else null,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .testTag("bot_chat_bubble_${msg.id}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    if (isBot) {
                                        Text(
                                            text = msg.sender,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0ea5e9),
                                            modifier = Modifier.padding(bottom = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = msg.text,
                                        fontSize = 14.sp,
                                        color = txtColor,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // AI Processing Loading
            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier.padding(start = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE2E8F0)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(12.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buddy is reading notes...", fontSize = 11.sp, color = Color(0xFF64748B))
                    }
                }
            }
        }

        // Input search bar at bottom
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 6.dp,
            color = Color.White
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = inputQuery,
                    onValueChange = { inputQuery = it },
                    placeholder = { Text("Ask your campus assistant...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bot_input_field"),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0284C7)
                    )
                )

                IconButton(
                    onClick = {
                        if (inputQuery.trim().isNotBlank()) {
                            viewModel.sendChatbotMessage(inputQuery)
                            inputQuery = ""
                            focusManager.clearFocus()
                        }
                    },
                    modifier = Modifier
                        .background(Color(0xFF0284C7), shape = CircleShape)
                        .testTag("btn_send_bot_msg")
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Screen Component 8: ATTENDANCE TRACKER MODULE
// -------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    viewModel: CollegeViewModel,
    onBack: () -> Unit
) {
    val selectedCourseState by viewModel.selectedCourse.collectAsStateWithLifecycle()
    val selectedYearState by viewModel.selectedYear.collectAsStateWithLifecycle()
    val selectedSubjectState by viewModel.selectedSubject.collectAsStateWithLifecycle()
    val selectedDateState by viewModel.selectedDate.collectAsStateWithLifecycle()

    val students by viewModel.currentClassStudents.collectAsStateWithLifecycle()
    val attendanceRecords by viewModel.currentAttendanceRecords.collectAsStateWithLifecycle()

    var showAddStudentDialog by remember { mutableStateOf(false) }
    var newStudentName by remember { mutableStateOf("") }
    var newStudentRoll by remember { mutableStateOf("") }
    var addStudentError by remember { mutableStateOf("") }

    val courses = listOf("PharmD", "B.Pharm", "D.Pharm", "M.Pharm")
    val maxYear = when (selectedCourseState) {
        "PharmD" -> 6
        "B.Pharm" -> 4
        else -> 2
    }

    // Clamp year selection if course gets changed to one with fewer years
    LaunchedEffect(selectedCourseState) {
        if (selectedYearState > maxYear) {
            viewModel.selectedYear.value = 1
        }
    }

    val predefinedSubjects = listOf(
        "Pharmacology",
        "Pharmaceutics",
        "Pharmacognosy",
        "Medicinal Chemistry",
        "Clinical Pharmacy",
        "Physiology"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Classroom Attendance", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("attendance_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF10B981))
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    newStudentName = ""
                    newStudentRoll = ""
                    addStudentError = ""
                    showAddStudentDialog = true
                },
                containerColor = Color(0xFF10B981),
                contentColor = Color.White,
                modifier = Modifier.testTag("add_student_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Student")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF3F4F6))
        ) {
            // Configuration Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Title: Select Class Cohort
                    Text(
                        text = "1. SELECT CLASS COHORT",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color(0xFF10B981),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Course Chips Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        courses.forEach { course ->
                            val isSelected = (selectedCourseState == course)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) Color(0xFF10B981) else Color(0xFFE5E7EB)
                                    )
                                    .clickable { viewModel.selectedCourse.value = course }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = course,
                                    color = if (isSelected) Color.White else Color(0xFF374151),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Year Chips Row
                    Text(
                        text = "2. SELECT YEAR",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color(0xFF10B981),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (1..maxYear).forEach { year ->
                            val isSelected = (selectedYearState == year)
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color(0xFF10B981) else Color(0xFFE5E7EB)
                                    )
                                    .clickable { viewModel.selectedYear.value = year },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Y$year",
                                    color = if (isSelected) Color.White else Color(0xFF374151),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Subject Chips List
                    Text(
                        text = "3. SELECT PHARMACY SUBJECT",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = Color(0xFF10B981),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Blend predefined subjects with the current selected one if it isn't predefined
                        val subjectsToRender = (predefinedSubjects + selectedSubjectState).distinct()
                        subjectsToRender.forEach { subject ->
                            val isSelected = (selectedSubjectState == subject)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFF3F4F6)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) Color(0xFF10B981) else Color(0xFFD1D5DB),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { viewModel.selectedSubject.value = subject }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = subject,
                                    color = if (isSelected) Color(0xFF10B981) else Color(0xFF4B5563),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Input Custom Subject Chip
                        var showCustomSubjectDialog by remember { mutableStateOf(false) }
                        var customSubjectInput by remember { mutableStateOf("") }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFE5E7EB))
                                .clickable {
                                    customSubjectInput = ""
                                    showCustomSubjectDialog = true
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color(0xFF374151))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Other",
                                    color = Color(0xFF374151),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (showCustomSubjectDialog) {
                            AlertDialog(
                                onDismissRequest = { showCustomSubjectDialog = false },
                                title = { Text("Custom Subject") },
                                text = {
                                    OutlinedTextField(
                                        value = customSubjectInput,
                                        onValueChange = { customSubjectInput = it },
                                        label = { Text("Subject Name") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                },
                                confirmButton = {
                                    TextButton(onClick = {
                                        if (customSubjectInput.isNotBlank()) {
                                            viewModel.selectedSubject.value = customSubjectInput.trim()
                                        }
                                        showCustomSubjectDialog = false
                                    }) {
                                        Text("Set")
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showCustomSubjectDialog = false }) {
                                        Text("Cancel")
                                    }
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Date Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Date: $selectedDateState",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF374151)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                // Simple mock shift to yesterday for backdated logging
                                val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                try {
                                    val d = format.parse(selectedDateState) ?: Date()
                                    val yesterday = Date(d.time - 86400000L)
                                    viewModel.selectedDate.value = format.format(yesterday)
                                } catch (e: Exception) {
                                }
                            }) {
                                Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Prev Day")
                            }
                            Text("Change Day", fontSize = 11.sp, color = Color(0xFF6B7280))
                            IconButton(onClick = {
                                val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                try {
                                    val d = format.parse(selectedDateState) ?: Date()
                                    val tomorrow = Date(d.time + 86400000L)
                                    viewModel.selectedDate.value = format.format(tomorrow)
                                } catch (e: Exception) {
                                }
                            }) {
                                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Next Day")
                            }
                        }
                    }
                }
            }

            // Student list panel header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "STUDENTS REGISTRY (${students.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4B5563)
                )
                Text(
                    text = "${attendanceRecords.count { it.isPresent }} Present / ${attendanceRecords.count { !it.isPresent }} Absent",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF10B981)
                )
            }

            if (students.isEmpty()) {
                // Empty state centered with Plus Button
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(Color(0xFFFFB03A).copy(alpha = 0.15f), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Empty",
                            tint = Color(0xFFFFB03A),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Students in Class Cohort",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = Color(0xFF1F2937),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Build class list for $selectedCourseState - Year $selectedYearState to easily mark daily attendance.",
                        fontSize = 13.sp,
                        color = Color(0xFF6B7280),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    // Prominent Plus Button for adding student first-time!
                    Button(
                        onClick = {
                            newStudentName = ""
                            newStudentRoll = ""
                            addStudentError = ""
                            showAddStudentDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB03A)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Students First Time Only", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(students) { student ->
                        val record = attendanceRecords.find { it.studentId == student.id }
                        val attendanceStatus = record?.isPresent

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Student Credentials
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color(0xFF1F2937)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Roll No: ${student.rollNumber}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF6B7280)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    // Present Button
                                    val isPresentSelected = (attendanceStatus == true)
                                    Button(
                                        onClick = {
                                            viewModel.markStudentAttendanceRecord(student.id, isPresent = true)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isPresentSelected) Color(0xFF10B981) else Color(0xFFE5E7EB),
                                            contentColor = if (isPresentSelected) Color.White else Color(0xFF4B5563)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text("Present", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Absent Button
                                    val isAbsentSelected = (attendanceStatus == false)
                                    Button(
                                        onClick = {
                                            viewModel.markStudentAttendanceRecord(student.id, isPresent = false)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isAbsentSelected) Color(0xFFEF4444) else Color(0xFFE5E7EB),
                                            contentColor = if (isAbsentSelected) Color.White else Color(0xFF4B5563)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Text("Absent", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Trash Icon to remove student from registry
                                    IconButton(
                                        onClick = { viewModel.removeStudentFromClassCohort(student.id) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remove Student",
                                            tint = Color(0xFFEF4444).copy(alpha = 0.7f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add Student Dialog
        if (showAddStudentDialog) {
            AlertDialog(
                onDismissRequest = { showAddStudentDialog = false },
                title = { Text("Add Student to $selectedCourseState Y$selectedYearState", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (addStudentError.isNotBlank()) {
                            Text(addStudentError, color = Color.Red, fontSize = 12.sp)
                        }

                        OutlinedTextField(
                            value = newStudentName,
                            onValueChange = { newStudentName = it },
                            label = { Text("Student Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = newStudentRoll,
                            onValueChange = { newStudentRoll = it },
                            label = { Text("Roll Number") },
                            placeholder = { Text("e.g. BP-1-202611") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newStudentName.isBlank() || newStudentRoll.isBlank()) {
                                addStudentError = "Please fill in all inputs."
                            } else {
                                viewModel.addStudentToClassCohort(
                                    name = newStudentName.trim(),
                                    rollNumber = newStudentRoll.uppercase().trim(),
                                    course = selectedCourseState,
                                    year = selectedYearState
                                )
                                showAddStudentDialog = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) {
                        Text("Add to Class")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddStudentDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

// -------------------------------------------------------------
// Screen Component 8B: RBAC SYSTEM LOGIN / LOGOUT MODULE
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(viewModel: CollegeViewModel) {
    var isSignUp by remember { mutableStateOf(false) }

    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var fullNameInput by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("STAFF") } // "STAFF" or "ADMIN"

    var infoBanner by remember { mutableStateOf("") }
    var errorBanner by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Visual Logo Header
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color(0xFF10B981).copy(alpha = 0.15f), shape = CircleShape)
                    .border(2.dp, Color(0xFF10B981), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Logo",
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(42.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "CAMPUS MANAGEMENT",
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                fontSize = 18.sp
            )
            Text(
                text = "Pharmacy & Tech College Portal",
                fontSize = 12.sp,
                color = Color(0xFF94A3B8)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Credentials Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    // Sign In / Sign Up Selector
                    TabRow(
                        selectedTabIndex = if (isSignUp) 1 else 0,
                        containerColor = Color.Transparent,
                        contentColor = Color(0xFF10B981),
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[if (isSignUp) 1 else 0]),
                                color = Color(0xFF10B981)
                            )
                        },
                        divider = {}
                    ) {
                        Tab(
                            selected = !isSignUp,
                            onClick = {
                                isSignUp = false
                                infoBanner = ""
                                errorBanner = ""
                            },
                            text = { Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                        )
                        Tab(
                            selected = isSignUp,
                            onClick = {
                                isSignUp = true
                                infoBanner = ""
                                errorBanner = ""
                            },
                            text = { Text("Register", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Notifications or Status banners
                    if (errorBanner.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFEF2F2), shape = RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFFFCA5A5), shape = RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Info, contentDescription = "Error", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(errorBanner, color = Color(0xFF991B1B), fontSize = 12.sp, modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (infoBanner.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFECFDF5), shape = RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFFA7F3D0), shape = RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Info", tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(infoBanner, color = Color(0xFF065F46), fontSize = 12.sp, modifier = Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Fields
                    if (isSignUp) {
                        OutlinedTextField(
                            value = fullNameInput,
                            onValueChange = { fullNameInput = it },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF64748B)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it },
                        label = { Text("Username") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF64748B)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_username_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF64748B)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    if (isSignUp) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Register Account Type:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Staff
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedRole == "STAFF") Color(0xFF10B981) else Color(0xFFE2E8F0),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .background(
                                        if (selectedRole == "STAFF") Color(0xFF10B981).copy(alpha = 0.08f) else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedRole = "STAFF" }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = (selectedRole == "STAFF"), onClick = { selectedRole = "STAFF" })
                                Text("Staff", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
                            }

                            // Admin
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        width = 1.dp,
                                        color = if (selectedRole == "ADMIN") Color(0xFF10B981) else Color(0xFFE2E8F0),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .background(
                                        if (selectedRole == "ADMIN") Color(0xFF10B981).copy(alpha = 0.08f) else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedRole = "ADMIN" }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = (selectedRole == "ADMIN"), onClick = { selectedRole = "ADMIN" })
                                Text("Admin", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Action Button
                    Button(
                        onClick = {
                            errorBanner = ""
                            infoBanner = ""
                            if (isSignUp) {
                                viewModel.signupAccount(
                                    username = usernameInput.trim().lowercase(),
                                    passwordHash = passwordInput.trim(),
                                    fullName = fullNameInput.trim(),
                                    role = selectedRole,
                                    onResult = { success, message ->
                                        if (success) {
                                            infoBanner = message
                                            isSignUp = false
                                        } else {
                                            errorBanner = message
                                        }
                                    }
                                )
                            } else {
                                viewModel.loginAccount(
                                    username = usernameInput.trim().lowercase(),
                                    passwordHash = passwordInput.trim(),
                                    onResult = { success, message ->
                                        if (!success) {
                                            errorBanner = message
                                        }
                                    }
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("auth_submit_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (isSignUp) "Register Account" else "Log In Securely",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Demo Credentials helper card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.12f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "✨ PRO-TRIAL DEMO LOGIN INFO:",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB03A),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "• Admin (Full Controls):\n  Username: admin | Password: admin123\n• Staff (Approved):\n  Username: staff | Password: staff123\n• Staff (Pending):\n  Username: staff2 | Password: staff123",
                        fontSize = 11.sp,
                        color = Color(0xFFCBD5E1),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Screen Component 8C: RBAC USER ACCOUNT APPROVALS BOARD
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserApprovalsScreen(
    viewModel: CollegeViewModel,
    onBack: () -> Unit
) {
    val usersList by viewModel.allUsers.collectAsStateWithLifecycle()
    val staffUsers = usersList.filter { it.role == "STAFF" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Staff Account Roaster", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF59E0B)) // Golden accent theme
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF3F4F6))
                .padding(16.dp)
        ) {
            Text(
                text = "PENDING & REGISTERED TEACHERS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF78350F),
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            if (staffUsers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No teacher accounts registered yet.\nCreate staff logins from the registration tab.",
                        textAlign = TextAlign.Center,
                        color = Color(0xFF6B7280),
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(staffUsers) { user ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = user.fullName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Color(0xFF1F2937)
                                        )
                                        Text(
                                            text = "Username: ${user.username}",
                                            fontSize = 13.sp,
                                            color = Color(0xFF4B5563)
                                        )
                                    }

                                    // Status Badge Flow
                                    val isApproved = user.isApproved
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isApproved) Color(0xFFDEF7EC) else Color(0xFFFEF3C7)
                                            )
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isApproved) "Approved" else "Awaiting Approval",
                                            color = if (isApproved) Color(0xFF03543F) else Color(0xFF92400E),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!user.isApproved) {
                                        Button(
                                            onClick = { viewModel.approveStaffUser(user.id, true) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Approve User", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                    } else {
                                        Button(
                                            onClick = { viewModel.approveStaffUser(user.id, false) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB03A)),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("Revoke Status", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                    }

                                    IconButton(
                                        onClick = { viewModel.deleteUserAccount(user.id) },
                                        modifier = Modifier
                                            .background(Color(0xFFFEE2E2), shape = CircleShape)
                                            .size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete account",
                                            tint = Color(0xFFEF4444),
                                            modifier = Modifier.size(16.dp)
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
}

// -------------------------------------------------------------
// Screen Component 9: NOTIFICATIONS BOARD MODULE
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    viewModel: CollegeViewModel,
    onBack: () -> Unit
) {
    val notificationList by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadCount = notificationList.count { !it.isRead }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Announcements", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("notification_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    if (unreadCount > 0) {
                        TextButton(
                            onClick = {
                                notificationList.forEach {
                                    if (!it.isRead) viewModel.markNotificationRead(it.id)
                                }
                            },
                            modifier = Modifier.testTag("btn_mark_all_read")
                        ) {
                            Text("Mark All Read", color = Color.White, fontWeight = FontWeight.Medium)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0284C7)) // Matching light blue
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF3F4F6))
                .padding(16.dp)
        ) {
            // Simulator trigger bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE)), // soft blue
                border = BorderStroke(1.dp, Color(0xFFBAE6FD))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Active Alerts: $unreadCount", fontWeight = FontWeight.Bold, color = Color(0xFF0369A1), fontSize = 15.sp)
                        Text("Simulate live broadcast notifications.", color = Color(0xFF0284C7), fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            val alerts = listOf(
                                "Live Lab Relocation" to "The database systems lab scheduled at 02:00 PM is shifted to seminar hall B due to projector updates." to "Class",
                                "Library Opening Hours Updated" to "The main Campus Library is remaining open until 11:00 PM throughout the semester examination period." to "General",
                                "Free Pizza at Coding Club" to "The IT Coding Association is hosting a short review session today at 04:30 PM. Free pizza served." to "Alert",
                                "Continuous Evaluation Grades Out" to "Marks for Object Oriented Programming theory quiz are uploaded. Check your grades in your profile metrics." to "Exam"
                            )
                            val selected = alerts.random()
                            viewModel.addNotification(
                                title = selected.first.first,
                                message = selected.first.second,
                                tag = selected.second
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        modifier = Modifier.testTag("btn_simulate_notification")
                    ) {
                        Text("Simulate live alert", fontSize = 12.sp)
                    }
                }
            }

            if (notificationList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color(0xFF94A3B8))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No notifications. Broadcast board is clean!", color = Color(0xFF64748B))
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notificationList) { item ->
                        val (backgroundColor, tagColor) = when (item.tag) {
                            "Alert" -> Color(0xFFFEF2F2) to Color(0xFFEF4444)
                            "Class" -> Color(0xFFFFFBEB) to Color(0xFFF59E0B)
                            "Exam" -> Color(0xFFFAF5FF) to Color(0xFFA855F7)
                            else -> Color(0xFFEFF6FF) to Color(0xFF3B82F6) // General
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notification_item_${item.id}")
                                .clickable { viewModel.markNotificationRead(item.id) },
                            colors = CardDefaults.cardColors(containerColor = if (item.isRead) Color.White else backgroundColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = if (item.isRead) 1.dp else 3.dp),
                            border = if (!item.isRead) BorderStroke(1.dp, tagColor.copy(alpha = 0.5f)) else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(0.9f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Badge tag
                                        Box(
                                            modifier = Modifier
                                                .background(tagColor.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(item.tag.uppercase(), color = tagColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        if (!item.isRead) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .background(Color(0xFFEF4444), shape = CircleShape)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E293B))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(item.message, fontSize = 13.sp, color = Color(0xFF475569))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault()).format(Date(item.timestamp)),
                                        fontSize = 11.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                                Box(modifier = Modifier.weight(0.1f), contentAlignment = Alignment.Center) {
                                    IconButton(
                                        onClick = { viewModel.deleteNotification(item.id) },
                                        modifier = Modifier.testTag("delete_notification_item_${item.id}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete alert", tint = Color(0xFF94A3B8))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.clearAllNotifications() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B)),
                    modifier = Modifier.fillMaxWidth().testTag("btn_clear_all_notifications")
                ) {
                    Text("Clear All Messages", color = Color.White)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// Screen Component 10: STUDENT PROFILE SCREEN
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: CollegeViewModel,
    onBack: () -> Unit
) {
    val profileState by viewModel.profile.collectAsStateWithLifecycle()
    val attendanceList by viewModel.attendance.collectAsStateWithLifecycle()
    val todoList by viewModel.todos.collectAsStateWithLifecycle()

    val currentProfile = profileState ?: Profile(fullName = "Full Name", department = "IT", avatarId = 0)

    var nameInput by remember { mutableStateOf(currentProfile.fullName) }
    var deptInput by remember { mutableStateOf(currentProfile.department) }
    var avatarIdInput by remember { mutableStateOf(currentProfile.avatarId) }

    var editingName by remember { mutableStateOf(false) }
    var editingDept by remember { mutableStateOf(false) }

    // Dynamic aggregated metrics
    val pendingTasks = todoList.count { !it.isCompleted }
    val totalAttended = attendanceList.sumOf { it.attendedCount }
    val totalLectures = attendanceList.sumOf { it.totalCount }
    val attendancePercent = if (totalLectures > 0) (totalAttended.toFloat() / totalLectures * 100) else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Profile", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0284C7))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF3F4F6))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Profile Silhouette Photo display with visual style
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, Color(0xFF0284C7), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val avatarColor = when (avatarIdInput) {
                    1 -> Color(0xFF10B981) // Green
                    2 -> Color(0xFFEC4899) // Pink
                    else -> Color(0xFFF59E0B) // Gold Yellow
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawCircle(color = avatarColor, radius = w * 0.18f, center = Offset(w * 0.5f, h * 0.38f))
                    val sPath = Path().apply {
                        moveTo(w * 0.2f, h * 0.82f)
                        quadraticBezierTo(w * 0.5f, h * 0.52f, w * 0.8f, h * 0.82f)
                        close()
                    }
                    drawPath(sPath, Color(0xFF0D9488))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Avatar Color Changer Choices
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(0, 1, 2).forEach { id ->
                    val color = when (id) {
                        1 -> Color(0xFF10B981)
                        2 -> Color(0xFFEC4899)
                        else -> Color(0xFFF59E0B)
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (avatarIdInput == id) 2.dp else 0.dp,
                                color = if (avatarIdInput == id) Color.Black else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable {
                                avatarIdInput = id
                                viewModel.updateProfile(nameInput, deptInput, id)
                            }
                            .testTag("avatar_choice_$id")
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // University ID Visual Card Card with gradient
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF0284C7), Color(0xFF1E3A8A))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("UNIVERSITY STUDENT ID", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color.White.copy(alpha = 0.8f))
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(currentProfile.fullName.uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp, letterSpacing = 0.5.sp)
                        Text(
                            text = "DEP: ${currentProfile.department.uppercase()} | SEM: ${currentProfile.semester.uppercase()}",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("STUDENT NO.", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                                Text(currentProfile.studentId, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("CUMULATIVE GPA", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                                Text(String.format(Locale.getDefault(), "%.2f / 4.00", currentProfile.gpa), color = Color(0xFFFBBF24), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Quick Stats summary board
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Attendance", fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f%%", attendancePercent),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (attendancePercent >= 75f) Color(0xFF10B981) else Color(0xFFEF4444)
                        )
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Active TODOs", fontSize = 12.sp, color = Color(0xFF64748B))
                        Text("$pendingTasks items", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Student Information Form fields
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Account Settings & Details", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E293B))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Edit name field
                    Text("Full Name", fontSize = 13.sp, color = Color(0xFF64748B))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (editingName) {
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                modifier = Modifier.weight(1f).testTag("profile_name_edit_input"),
                                singleLine = true
                            )
                            IconButton(onClick = {
                                editingName = false
                                viewModel.updateProfile(nameInput, deptInput, avatarIdInput)
                            }, modifier = Modifier.testTag("submit_name_edit")) {
                                Icon(Icons.Default.Check, contentDescription = "Save", tint = Color(0xFF10B981))
                            }
                        } else {
                            Text(currentProfile.fullName, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = Color(0xFF1E293B), modifier = Modifier.weight(1f))
                            IconButton(onClick = { editingName = true }, modifier = Modifier.testTag("btn_edit_name")) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Name", tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    // Edit Department field
                    Text("Department / Course Block", fontSize = 13.sp, color = Color(0xFF64748B))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (editingDept) {
                            OutlinedTextField(
                                value = deptInput,
                                onValueChange = { deptInput = it },
                                modifier = Modifier.weight(1f).testTag("profile_dept_edit_input"),
                                singleLine = true
                            )
                            IconButton(onClick = {
                                editingDept = false
                                viewModel.updateProfile(nameInput, deptInput, avatarIdInput)
                            }, modifier = Modifier.testTag("submit_dept_edit")) {
                                Icon(Icons.Default.Check, contentDescription = "Save", tint = Color(0xFF10B981))
                            }
                        } else {
                            Text(currentProfile.department, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = Color(0xFF1E293B), modifier = Modifier.weight(1f))
                            IconButton(onClick = { editingDept = true }, modifier = Modifier.testTag("btn_edit_dept")) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Department", tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    // Email Display (read-only / static metadata matched)
                    Text("Student Registered Email", fontSize = 13.sp, color = Color(0xFF64748B))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(currentProfile.email, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1E293B))

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    // GPA Simulator Slider (testing different performance metrics)
                    Text("GPA Controller", fontSize = 13.sp, color = Color(0xFF64748B))
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Slider(
                            value = currentProfile.gpa.toFloat(),
                            onValueChange = {
                                viewModel.updateProfile(nameInput, deptInput, avatarIdInput, gpa = it.toDouble())
                            },
                            valueRange = 0f..4f,
                            modifier = Modifier.weight(1f).testTag("profile_gpa_slider")
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(String.format(Locale.getDefault(), "%.2f", currentProfile.gpa), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0284C7))
                    }
                }
            }
        }
    }
}
