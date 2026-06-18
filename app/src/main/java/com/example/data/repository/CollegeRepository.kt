package com.example.data.repository

import android.content.Context
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.local.ChatMessage
import com.example.data.local.Event
import com.example.data.local.Note
import com.example.data.local.Profile
import com.example.data.local.Todo
import com.example.data.local.Attendance
import com.example.data.local.Notification
import com.example.data.local.UserAccount
import com.example.data.local.Student
import com.example.data.local.StudentAttendanceRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class CollegeRepository(context: Context) {
    private val db = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "college_app_database"
    ).fallbackToDestructiveMigration()
        .build()

    private val dao = db.collegeDao

    // Profile Flow & operations
    val profileFlow: Flow<Profile?> = dao.getProfileFlow()

    suspend fun getProfile(): Profile? = withContext(Dispatchers.IO) {
        dao.getProfile()
    }

    suspend fun saveProfile(profile: Profile) = withContext(Dispatchers.IO) {
        dao.insertProfile(profile)
    }

    // Attendance
    val allAttendanceFlow: Flow<List<Attendance>> = dao.getAllAttendanceFlow()

    suspend fun insertAttendance(attendance: Attendance) = withContext(Dispatchers.IO) {
        dao.insertAttendance(attendance)
    }

    suspend fun updateAttendance(attendance: Attendance) = withContext(Dispatchers.IO) {
        dao.updateAttendance(attendance)
    }

    suspend fun deleteAttendanceById(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteAttendanceById(id)
    }

    // Notifications
    val allNotificationsFlow: Flow<List<Notification>> = dao.getAllNotificationsFlow()

    suspend fun insertNotification(notification: Notification) = withContext(Dispatchers.IO) {
        dao.insertNotification(notification)
    }

    suspend fun markNotificationAsRead(id: Int) = withContext(Dispatchers.IO) {
        dao.markNotificationAsRead(id)
    }

    suspend fun deleteNotificationById(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteNotificationById(id)
    }

    suspend fun clearAllNotifications() = withContext(Dispatchers.IO) {
        dao.clearAllNotifications()
    }

    // --- User Accounts ---
    val allUsersFlow: Flow<List<UserAccount>> = dao.getAllUsersFlow()

    suspend fun getUserByUsername(username: String): UserAccount? = withContext(Dispatchers.IO) {
        dao.getUserByUsername(username)
    }

    suspend fun insertUser(user: UserAccount) = withContext(Dispatchers.IO) {
        dao.insertUser(user)
    }

    suspend fun updateUserApproval(id: Int, approved: Boolean) = withContext(Dispatchers.IO) {
        dao.updateUserApproval(id, approved)
    }

    suspend fun deleteUserById(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteUserById(id)
    }

    // --- Students ---
    fun getStudentsByClassFlow(course: String, year: Int): Flow<List<Student>> {
        return dao.getStudentsByClassFlow(course, year)
    }

    suspend fun insertStudent(student: Student) = withContext(Dispatchers.IO) {
        dao.insertStudent(student)
    }

    suspend fun deleteStudentById(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteStudentById(id)
        dao.deleteAttendanceRecordsForStudent(id)
    }

    // --- Student Attendance Records ---
    fun getAttendanceRecordsFlow(course: String, year: Int, subject: String, date: String): Flow<List<StudentAttendanceRecord>> {
        return dao.getAttendanceRecordsFlow(course, year, subject, date)
    }

    suspend fun saveAttendanceRecord(record: StudentAttendanceRecord) = withContext(Dispatchers.IO) {
        dao.insertAttendanceRecord(record)
    }

    // Notes
    val allNotesFlow: Flow<List<Note>> = dao.getAllNotesFlow()

    suspend fun insertNote(note: Note) = withContext(Dispatchers.IO) {
        dao.insertNote(note)
    }

    suspend fun deleteNoteById(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteNoteById(id)
    }

    // Todos
    val allTodosFlow: Flow<List<Todo>> = dao.getAllTodosFlow()

    suspend fun insertTodo(todo: Todo) = withContext(Dispatchers.IO) {
        dao.insertTodo(todo)
    }

    suspend fun updateTodo(todo: Todo) = withContext(Dispatchers.IO) {
        dao.updateTodo(todo)
    }

    suspend fun deleteTodoById(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteTodoById(id)
    }

    // Events
    val allEventsFlow: Flow<List<Event>> = dao.getAllEventsFlow()

    suspend fun insertEvent(event: Event) = withContext(Dispatchers.IO) {
        dao.insertEvent(event)
    }

    suspend fun deleteEventById(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteEventById(id)
    }

    // Group & Bot Chat
    fun getChatMessagesFlow(chatType: String): Flow<List<ChatMessage>> = dao.getMessagesByTypeFlow(chatType)

    suspend fun insertChatMessage(message: ChatMessage) = withContext(Dispatchers.IO) {
        dao.insertChatMessage(message)
    }

    suspend fun clearChatHistory(chatType: String) = withContext(Dispatchers.IO) {
        dao.clearChatMessages(chatType)
    }

    // Database Seeding
    suspend fun seedInitialDataIfNeeded() = withContext(Dispatchers.IO) {
        // Seed Profile
        val currentProfile = dao.getProfile()
        if (currentProfile == null) {
            dao.insertProfile(Profile(fullName = "Full Name", department = "IT", avatarId = 0))
        }

        // Seed Notes if empty
        val notes = dao.getAllNotesFlow().first()
        if (notes.isEmpty()) {
            dao.insertNote(Note(
                title = "Android Mobile Architecture Syllabus",
                tag = "IT",
                content = "Unit 1: Jetpack Compose fundamentals & State Management\n" +
                        "Unit 2: Local Persistence using SQLite & Room database\n" +
                        "Unit 3: Background tasks & WorkManager\n" +
                        "Unit 4: Web communication with Ktor and Retrofit\n\n" +
                        "Recommended Books: Android Programming: The Big Nerd Ranch Guide."
            ))
            dao.insertNote(Note(
                title = "Database Management Mid-Term Preparation",
                tag = "Database",
                content = "Key Topics to review:\n" +
                        "1. E-R Diagrams to Relational Schema mappings\n" +
                        "2. Normalization forms: 1NF, 2NF, 3NF, BCNF\n" +
                        "3. Basic SQL Queries, subqueries, and Joins (Inner, Left, Right)\n" +
                        "4. Transaction isolation levels and ACID properties"
            ))
            dao.insertNote(Note(
                title = "Graph Algorithms Cheat Sheet",
                tag = "Maths",
                content = "- BFS: Queue based, O(V+E), handy for shortest path in unweighted graphs.\n" +
                        "- DFS: Stack/Recursion based, O(V+E), used for topological sort, cycle detection.\n" +
                        "- Dijkstra: PriorityQueue, O((V+E)log V), finds single-source shortest path for non-negative weights."
            ))
        }

        // Seed Todos if empty
        val todos = dao.getAllTodosFlow().first()
        if (todos.isEmpty()) {
            dao.insertTodo(Todo(
                title = "Submit Mobile App Final Project UI Layout",
                description = "Build a Material 3 high-fidelity Jetpack Compose UI with edge-to-edge support.",
                isCompleted = false,
                dueDate = "2026-06-22",
                priority = "High"
            ))
            dao.insertTodo(Todo(
                title = "Prepare Database Systems Assignment-3",
                description = "Solve 4-normal form normalization questions from syllabus sheet.",
                isCompleted = true,
                dueDate = "2026-06-19",
                priority = "Medium"
            ))
            dao.insertTodo(Todo(
                title = "Review Kotlin Coroutines flow operators",
                description = "Read Kotlin docs about flatMapLatest, combine, and stateIn utilities.",
                isCompleted = false,
                dueDate = "2026-06-25",
                priority = "Low"
            ))
        }

        // Seed Events if empty
        val events = dao.getAllEventsFlow().first()
        if (events.isEmpty()) {
            dao.insertEvent(Event(
                title = "Annual Inter-College Hackathon",
                date = "2026-06-28",
                time = "09:00 AM",
                location = "Main Seminar Hall, IT Block",
                description = "24-hour coding sprint with exciting prizes for innovative Android solutions and AI applications."
            ))
            dao.insertEvent(Event(
                title = "Guest Lecture: AI Trends in Android Development",
                date = "2026-06-25",
                time = "02:30 PM",
                location = "Auditorium C",
                description = "Distinguished industry experts sharing insights on integrating LLMs locally and on device."
            ))
            dao.insertEvent(Event(
                title = "Group Study: Database & SQL Refactoring",
                date = "2026-06-20",
                time = "04:00 PM",
                location = "Campus Library - Zone B",
                description = "Open discussion on advanced queries, indexing optimization, and query plans."
            ))
        }

        // Seed Group Chats if empty
        val messages = dao.getMessagesByTypeFlow("GROUP").first()
        if (messages.isEmpty()) {
            dao.insertChatMessage(ChatMessage(
                sender = "Alice (IT Sem-3)",
                text = "Hey guys! Does anyone have the official PDF for Android Kotlin syllabus?",
                chatType = "GROUP",
                isUser = false,
                timestamp = System.currentTimeMillis() - 1200000
            ))
            dao.insertChatMessage(ChatMessage(
                sender = "Bob (IT Sem-3)",
                text = "Yeah Alice! I already created a Note of it under the 'Notes' section in our College App. You can view or copy it from there!",
                chatType = "GROUP",
                isUser = false,
                timestamp = System.currentTimeMillis() - 600000
            ))
            dao.insertChatMessage(ChatMessage(
                sender = "Charlie (Professor)",
                text = "Reminder to all IT students: The Class TODO assignment on Mobile UI is due coming Monday. Make sure to checklist it here when done.",
                chatType = "GROUP",
                isUser = false,
                timestamp = System.currentTimeMillis() - 300000
            ))
        }

        // Seed Attendance if empty
        val attendance = dao.getAllAttendanceFlow().first()
        if (attendance.isEmpty()) {
            dao.insertAttendance(Attendance(subjectName = "Database Management Systems", attendedCount = 14, totalCount = 16))
            dao.insertAttendance(Attendance(subjectName = "Data Structures & Algorithms", attendedCount = 18, totalCount = 20))
            dao.insertAttendance(Attendance(subjectName = "Object Oriented Programming with Kotlin", attendedCount = 12, totalCount = 15))
            dao.insertAttendance(Attendance(subjectName = "Discrete Mathematics", attendedCount = 9, totalCount = 10))
            dao.insertAttendance(Attendance(subjectName = "Embedded Systems & IoT Labs", attendedCount = 8, totalCount = 12))
        }

        // Seed Notifications if empty
        val notifications = dao.getAllNotificationsFlow().first()
        if (notifications.isEmpty()) {
            dao.insertNotification(Notification(
                title = "Campus Portal Server Maintenance",
                message = "The IT department portal will be offline for routine database optimization on June 20, from 12:00 AM to 04:00 AM.",
                tag = "Alert",
                isRead = false,
                timestamp = System.currentTimeMillis() - 7200000
            ))
            dao.insertNotification(Notification(
                title = "Mobile App Design Assignment Extended",
                message = "Professor Richard Henderson has extended the submission deadline of Compose UI Assignment-3 by 48 hours. Check your todo list.",
                tag = "Class",
                isRead = false,
                timestamp = System.currentTimeMillis() - 3600000
            ))
            dao.insertNotification(Notification(
                title = "Semester Exam Hall Passes Released",
                message = "The Semester-3 Final theory examination dates are published. collect physical hall passes from registrar office room #203.",
                tag = "Exam",
                isRead = true,
                timestamp = System.currentTimeMillis() - 86400000
            ))
        }

        // Seed default User accounts if empty
        val users = dao.getAllUsersFlow().first()
        if (users.isEmpty()) {
            dao.insertUser(UserAccount(
                username = "admin",
                passwordHash = "admin123",
                role = "ADMIN",
                isApproved = true,
                fullName = "Dr. Robert Mitchell (Admin)"
            ))
            dao.insertUser(UserAccount(
                username = "staff",
                passwordHash = "staff123",
                role = "STAFF",
                isApproved = true,
                fullName = "Professor Sarah Jenkins"
            ))
            dao.insertUser(UserAccount(
                username = "staff2",
                passwordHash = "staff123",
                role = "STAFF",
                isApproved = false,
                fullName = "Lecturer David Cooper"
            ))
        }

        // Seed Initial Pharmacy Students
        // Check B.Pharm Year 1 first
        val sampleStudents = dao.getStudentsByClass("B.Pharm", 1)
        if (sampleStudents.isEmpty()) {
            val targetCohorts = listOf(
                Triple("B.Pharm", 1, listOf("Anjali Sharma", "Vikram Rathore", "Siddharth Goel", "Meera Patel")),
                Triple("PharmD", 1, listOf("Aarav Joshi", "Neha Kulkarni", "Kiran Rawat")),
                Triple("D.Pharm", 1, listOf("Rahul Roy", "Priti Sen", "Abhishek Shah")),
                Triple("M.Pharm", 1, listOf("Dr. Aditi Roy", "Dr. Sameer Qureshi"))
            )
            var rollCounter = 20261
            for ((course, year, names) in targetCohorts) {
                var prefix = when (course) {
                    "PharmD" -> "PD"
                    "B.Pharm" -> "BP"
                    "D.Pharm" -> "DP"
                    else -> "MP"
                }
                for (name in names) {
                    dao.insertStudent(Student(
                        name = name,
                        rollNumber = "$prefix-$year-$rollCounter",
                        course = course,
                        year = year
                    ))
                    rollCounter++
                }
            }
        }
    }
}
