package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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
import com.example.data.remote.GeminiClient
import com.example.data.remote.GeminiContent
import com.example.data.remote.GeminiPart
import com.example.data.repository.CollegeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class CollegeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = CollegeRepository(application)

    // Exposed flows from database
    val profile: StateFlow<Profile?> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val attendance: StateFlow<List<Attendance>> = repository.allAttendanceFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<Notification>> = repository.allNotificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<Note>> = repository.allNotesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todos: StateFlow<List<Todo>> = repository.allTodosFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<Event>> = repository.allEventsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val groupMessages: StateFlow<List<ChatMessage>> = repository.getChatMessagesFlow("GROUP")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatbotMessages: StateFlow<List<ChatMessage>> = repository.getChatMessagesFlow("BOT")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- RBAC Authentication States ---
    val allUsers: StateFlow<List<UserAccount>> = repository.allUsersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // --- Classroom Attendance Controls & Advanced States ---
    val selectedCourse = MutableStateFlow("PharmD")
    val selectedYear = MutableStateFlow(1)
    val selectedSubject = MutableStateFlow("Pharmacology")
    val selectedDate = MutableStateFlow(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentClassStudents: StateFlow<List<Student>> = combine(
        selectedCourse,
        selectedYear
    ) { course, year ->
        course to year
    }.flatMapLatest { (course, year) ->
        repository.getStudentsByClassFlow(course, year)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentAttendanceRecords: StateFlow<List<StudentAttendanceRecord>> = combine(
        selectedCourse,
        selectedYear,
        selectedSubject,
        selectedDate
    ) { course, year, subject, date ->
        CombinedParams(course, year, subject, date)
    }.flatMapLatest { params ->
        repository.getAttendanceRecordsFlow(params.course, params.year, params.subject, params.date)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    data class CombinedParams(val course: String, val year: Int, val subject: String, val date: String)

    // UI Loading states
    private val _isChatbotLoading = MutableStateFlow(false)
    val isChatbotLoading: StateFlow<Boolean> = _isChatbotLoading.asStateFlow()

    private val _isGroupTyping = MutableStateFlow<String?>(null)
    val isGroupTyping: StateFlow<String?> = _isGroupTyping.asStateFlow()

    init {
        viewModelScope.launch {
            // Seeds profile, initial notes, chat history, todos, and events
            repository.seedInitialDataIfNeeded()
        }
    }

    // --- Profile Actions ---
    fun updateProfile(
        name: String,
        dept: String,
        avatarId: Int,
        gpa: Double = profile.value?.gpa ?: 3.82,
        studentId: String = profile.value?.studentId ?: "STU-2026-0811",
        email: String = profile.value?.email ?: "agasthya.me@gmail.com",
        semester: String = profile.value?.semester ?: "Semester 3"
    ) {
        viewModelScope.launch {
            val updated = Profile(
                id = 1,
                fullName = name,
                department = dept,
                avatarId = avatarId,
                gpa = gpa,
                studentId = studentId,
                email = email,
                semester = semester
            )
            repository.saveProfile(updated)
        }
    }

    // --- Attendance Actions ---
    fun addAttendanceSubject(subjectName: String, attended: Int, total: Int) {
        viewModelScope.launch {
            val att = Attendance(subjectName = subjectName, attendedCount = attended, totalCount = total)
            repository.insertAttendance(att)
        }
    }

    fun updateAttendance(attendanceItem: Attendance) {
        viewModelScope.launch {
            repository.updateAttendance(attendanceItem)
        }
    }

    fun deleteAttendance(id: Int) {
        viewModelScope.launch {
            repository.deleteAttendanceById(id)
        }
    }

    // --- Notification Actions ---
    fun addNotification(title: String, message: String, tag: String) {
        viewModelScope.launch {
            val notif = Notification(title = title, message = message, tag = tag, timestamp = System.currentTimeMillis())
            repository.insertNotification(notif)
        }
    }

    fun markNotificationRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationAsRead(id)
        }
    }

    fun deleteNotification(id: Int) {
        viewModelScope.launch {
            repository.deleteNotificationById(id)
        }
    }

    fun clearAllNotifications() {
        viewModelScope.launch {
            repository.clearAllNotifications()
        }
    }

    // --- Notes Actions ---
    fun addNote(title: String, tag: String, content: String) {
        viewModelScope.launch {
            val note = Note(title = title, tag = tag, content = content, timestamp = System.currentTimeMillis())
            repository.insertNote(note)
        }
    }

    fun deleteNote(id: Int) {
        viewModelScope.launch {
            repository.deleteNoteById(id)
        }
    }

    // --- Todos Actions ---
    fun addTodo(title: String, description: String, dueDate: String, priority: String) {
        viewModelScope.launch {
            val todo = Todo(
                title = title,
                description = description,
                isCompleted = false,
                dueDate = dueDate,
                priority = priority
            )
            repository.insertTodo(todo)
        }
    }

    fun toggleTodo(todo: Todo) {
        viewModelScope.launch {
            repository.updateTodo(todo.copy(isCompleted = !todo.isCompleted))
        }
    }

    fun deleteTodo(id: Int) {
        viewModelScope.launch {
            repository.deleteTodoById(id)
        }
    }

    // --- Events Actions ---
    fun addEvent(title: String, date: String, time: String, location: String, description: String) {
        viewModelScope.launch {
            val event = Event(
                title = title,
                date = date,
                time = time,
                location = location,
                description = description
            )
            repository.insertEvent(event)
        }
    }

    fun deleteEvent(id: Int) {
        viewModelScope.launch {
            repository.deleteEventById(id)
        }
    }

    // --- Chat Room Action (Group) ---
    fun sendGroupMessage(text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            val profileName = profile.value?.fullName ?: "Student"
            val userMsg = ChatMessage(
                sender = "$profileName (You)",
                text = text,
                chatType = "GROUP",
                isUser = true,
                timestamp = System.currentTimeMillis()
            )
            repository.insertChatMessage(userMsg)

            // Dynamic simulated classmate response to make Group Chat incredibly interactive!
            simulateClassmateResponse(text)
        }
    }

    private fun simulateClassmateResponse(userText: String) {
        val classmates = listOf(
            "Alice (IT Sem-3)" to listOf(
                "That's interesting! I actually read about that in the recommeneded textbook.",
                "Wait, is that on the Syllabus study notes?",
                "Haha true. See you in class tomorrow!",
                "Great point! Let's discuss this at our study group in the Library on Saturday."
            ),
            "Bob (IT Sem-3)" to listOf(
                "Oh, awesome! Thanks for sharing.",
                "Let's add that to our Class TODO checklists!",
                "Are you going to the Inter-College Hackathon? I need a teammate!",
                "Yeah, I absolutely agree with that."
            ),
            "Charlie (Professor)" to listOf(
                "Good observation. Please keep reviews focused on the mid-term prep database notes.",
                "Excellent contribution. This will be helpful for the upcoming labs.",
                "Remember class, the assignments must be checked off in the TODO manager by Monday."
            )
        )

        viewModelScope.launch {
            // Show typing indicator
            delay(1000 + Random.nextLong(1500))
            val classmate = classmates.random()
            _isGroupTyping.value = classmate.first

            delay(1500 + Random.nextLong(1000))
            val isQuestion = userText.contains("?")
            val responseText = if (isQuestion) {
                // If user asked a question, classmate answers something semi-relevant or general help
                listOf(
                    "That's a good question! I think we should ask Campus Buddy in the chatbot screen.",
                    "Let me check my syllabus notes and get back to you.",
                    "I had the exact same challenge last semester. Let's find out together!",
                    "Let's look into that in the DBMS study cheat sheet!"
                ).random()
            } else {
                classmate.second.random()
            }

            val mockMsg = ChatMessage(
                sender = classmate.first,
                text = responseText,
                chatType = "GROUP",
                isUser = false,
                timestamp = System.currentTimeMillis()
            )
            repository.insertChatMessage(mockMsg)
            _isGroupTyping.value = null
        }
    }

    // --- Chatbot (AI Assistant) ---
    fun sendChatbotMessage(text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            val userMsg = ChatMessage(
                sender = "You",
                text = text,
                chatType = "BOT",
                isUser = true,
                timestamp = System.currentTimeMillis()
            )
            repository.insertChatMessage(userMsg)

            // Trigger AI response loading
            _isChatbotLoading.value = true

            // Gather recent history for context
            val currentHistory = chatbotMessages.value.takeLast(10).map { msg ->
                GeminiContent(
                    parts = listOf(GeminiPart(text = msg.text)),
                    role = if (msg.isUser) "user" else "model"
                )
            }

            val response = GeminiClient.generateResponse(text, currentHistory)

            val apiMsg = ChatMessage(
                sender = "Campus Buddy (AI)",
                text = response,
                chatType = "BOT",
                isUser = false,
                timestamp = System.currentTimeMillis()
            )
            repository.insertChatMessage(apiMsg)
            _isChatbotLoading.value = false
        }
    }

    fun clearChat(chatType: String) {
        viewModelScope.launch {
            repository.clearChatHistory(chatType)
            if (chatType == "BOT") {
                // Seed a helpful opening message
                repository.insertChatMessage(ChatMessage(
                    sender = "Campus Buddy (AI)",
                    text = "Hello! I am your Campus Buddy AI assistant. Ask me anything about your IT courses, database preparation, coding challenges, or scheduling events!",
                    chatType = "BOT",
                    isUser = false
                ))
            }
        }
    }

    // --- AUTHENTICATION ACTIONS ---
    fun loginAccount(username: String, passwordHash: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            val user = repository.getUserByUsername(username)
            if (user == null) {
                val err = "Username '$username' not found."
                _authError.value = err
                onResult(false, err)
            } else if (user.passwordHash != passwordHash) {
                val err = "Incorrect password."
                _authError.value = err
                onResult(false, err)
            } else if (!user.isApproved) {
                val err = "Oops! Your account is pending Admin approval."
                _authError.value = err
                onResult(false, err)
            } else {
                _currentUser.value = user
                onResult(true, "Successfully logged in as ${user.fullName}")
            }
        }
    }

    fun signupAccount(username: String, passwordHash: String, fullName: String, role: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            _authError.value = null
            if (username.isBlank() || passwordHash.isBlank() || fullName.isBlank()) {
                val err = "Please fill in all details."
                _authError.value = err
                onResult(false, err)
                return@launch
            }
            val existing = repository.getUserByUsername(username)
            if (existing != null) {
                val err = "Username '$username' is already taken."
                _authError.value = err
                onResult(false, err)
            } else {
                // Admin is auto-approved; staff is pending
                val isApproved = (role == "ADMIN")
                val newUser = UserAccount(
                    username = username,
                    passwordHash = passwordHash,
                    role = role,
                    isApproved = isApproved,
                    fullName = fullName
                )
                repository.insertUser(newUser)
                val msg = if (isApproved) {
                    "Admin Account Created! Log in to continue."
                } else {
                    "Registration Sent! Awaiting Admin approval."
                }
                onResult(true, msg)
            }
        }
    }

    fun logoutAccount() {
        _currentUser.value = null
        _authError.value = null
    }

    fun approveStaffUser(userId: Int, approved: Boolean) {
        viewModelScope.launch {
            repository.updateUserApproval(userId, approved)
        }
    }

    fun deleteUserAccount(userId: Int) {
        viewModelScope.launch {
            repository.deleteUserById(userId)
        }
    }

    // --- DETAILED ATTENDANCE SYSTEM CONTROLS ---
    fun addStudentToClassCohort(name: String, rollNumber: String, course: String, year: Int) {
        viewModelScope.launch {
            repository.insertStudent(
                Student(
                    name = name,
                    rollNumber = rollNumber,
                    course = course,
                    year = year
                )
            )
        }
    }

    fun removeStudentFromClassCohort(id: Int) {
        viewModelScope.launch {
            repository.deleteStudentById(id)
        }
    }

    fun markStudentAttendanceRecord(studentId: Int, isPresent: Boolean) {
        viewModelScope.launch {
            val courseValue = selectedCourse.value
            val yearValue = selectedYear.value
            val subjectValue = selectedSubject.value
            val dateValue = selectedDate.value

            val existingList = repository.getAttendanceRecordsFlow(
                courseValue,
                yearValue,
                subjectValue,
                dateValue
            ).first()

            val existing = existingList.find { it.studentId == studentId }
            val resolvedRecord = if (existing != null) {
                existing.copy(isPresent = isPresent)
            } else {
                StudentAttendanceRecord(
                    studentId = studentId,
                    date = dateValue,
                    course = courseValue,
                    year = yearValue,
                    subject = subjectValue,
                    isPresent = isPresent
                )
            }
            repository.saveAttendanceRecord(resolvedRecord)
        }
    }
}
