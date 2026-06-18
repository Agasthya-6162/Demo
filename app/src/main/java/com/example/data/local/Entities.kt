package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey val id: Int = 1,
    val fullName: String,
    val department: String,
    val avatarId: Int = 0,
    val gpa: Double = 3.82,
    val studentId: String = "STU-2026-0811",
    val email: String = "agasthya.me@gmail.com",
    val semester: String = "Semester 3"
)

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectName: String,
    val attendedCount: Int,
    val totalCount: Int
)

@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val tag: String = "General" // "Exam", "Class", "Alert", "General"
)

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val tag: String = "General"
)

@Entity(tableName = "todos")
data class Todo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val dueDate: String = "",
    val priority: String = "Medium"
)

@Entity(tableName = "events")
data class Event(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val date: String,
    val time: String = "",
    val location: String = "",
    val description: String = ""
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val chatType: String = "GROUP", // "GROUP" or "BOT"
    val isUser: Boolean = false
)

@Entity(tableName = "users")
data class UserAccount(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val passwordHash: String,
    val role: String, // "ADMIN" or "STAFF"
    val isApproved: Boolean = false,
    val fullName: String = ""
)

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val rollNumber: String,
    val course: String, // "PharmD", "B.Pharm", "D.Pharm", "M.Pharm"
    val year: Int // 1, 2, 3, 4, 5, 6 depending on course
)

@Entity(tableName = "student_attendance")
data class StudentAttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: Int,
    val date: String, // "yyyy-MM-dd"
    val course: String,
    val year: Int,
    val subject: String,
    val isPresent: Boolean
)


