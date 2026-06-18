package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CollegeDao {
    // Profile queries
    @Query("SELECT * FROM profiles WHERE id = 1 LIMIT 1")
    fun getProfileFlow(): Flow<Profile?>

    @Query("SELECT * FROM profiles WHERE id = 1 LIMIT 1")
    suspend fun getProfile(): Profile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: Profile)

    // Notes queries
    @Query("SELECT * FROM notes ORDER BY timestamp DESC")
    fun getAllNotesFlow(): Flow<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNoteById(id: Int)

    // Todos queries
    @Query("SELECT * FROM todos ORDER BY id DESC")
    fun getAllTodosFlow(): Flow<List<Todo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: Todo)

    @Update
    suspend fun updateTodo(todo: Todo)

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteTodoById(id: Int)

    // Events queries
    @Query("SELECT * FROM events ORDER BY date ASC")
    fun getAllEventsFlow(): Flow<List<Event>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: Event)

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteEventById(id: Int)

    // Chat queries
    @Query("SELECT * FROM chat_messages WHERE chatType = :chatType ORDER BY timestamp ASC")
    fun getMessagesByTypeFlow(chatType: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages WHERE chatType = :chatType")
    suspend fun clearChatMessages(chatType: String)

    // Attendance queries
    @Query("SELECT * FROM attendance ORDER BY id ASC")
    fun getAllAttendanceFlow(): Flow<List<Attendance>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance)

    @Update
    suspend fun updateAttendance(attendance: Attendance)

    @Query("DELETE FROM attendance WHERE id = :id")
    suspend fun deleteAttendanceById(id: Int)

    // Notification queries
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotificationsFlow(): Flow<List<Notification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: Notification)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationAsRead(id: Int)

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteNotificationById(id: Int)

    @Query("DELETE FROM notifications")
    suspend fun clearAllNotifications()

    // --- User Accounts ---
    @Query("SELECT * FROM users ORDER BY id DESC")
    fun getAllUsersFlow(): Flow<List<UserAccount>>

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserAccount)

    @Query("UPDATE users SET isApproved = :approved WHERE id = :id")
    suspend fun updateUserApproval(id: Int, approved: Boolean)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUserById(id: Int)

    // --- Students ---
    @Query("SELECT * FROM students WHERE course = :course AND year = :year ORDER BY name ASC")
    fun getStudentsByClassFlow(course: String, year: Int): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE course = :course AND year = :year ORDER BY name ASC")
    suspend fun getStudentsByClass(course: String, year: Int): List<Student>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Query("DELETE FROM students WHERE id = :id")
    suspend fun deleteStudentById(id: Int)

    // --- Student Attendance Records ---
    @Query("SELECT * FROM student_attendance WHERE course = :course AND year = :year AND subject = :subject AND date = :date")
    fun getAttendanceRecordsFlow(course: String, year: Int, subject: String, date: String): Flow<List<StudentAttendanceRecord>>

    @Query("SELECT * FROM student_attendance WHERE course = :course AND year = :year AND subject = :subject AND date = :date")
    suspend fun getAttendanceRecords(course: String, year: Int, subject: String, date: String): List<StudentAttendanceRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecord(record: StudentAttendanceRecord)

    @Query("DELETE FROM student_attendance WHERE studentId = :studentId")
    suspend fun deleteAttendanceRecordsForStudent(studentId: Int)
}

@Database(
    entities = [
        Profile::class,
        Note::class,
        Todo::class,
        Event::class,
        ChatMessage::class,
        Attendance::class,
        Notification::class,
        UserAccount::class,
        Student::class,
        StudentAttendanceRecord::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract val collegeDao: CollegeDao
}
