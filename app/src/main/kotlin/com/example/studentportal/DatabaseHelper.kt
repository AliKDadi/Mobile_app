package com.example.studentportal

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * SQLite helper for the Zetech Admin Portal.
 *
 * Holds two tables:
 *   users    - administrator login credentials
 *   students - the student registry
 *
 * SQLiteOpenHelper manages opening, creating and versioning the database file.
 * onCreate() runs once, the first time the database is created on the device.
 */
class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    /**
     * A `companion object` holds members shared by all instances of the class —
     * the Kotlin equivalent of Java's `static` fields.
     */
    companion object {

        /**
         * A single shared helper for the whole app.
         *
         * SQLiteOpenHelper keeps one underlying database connection per
         * instance, so creating a new helper in every screen would open
         * several connections that are never closed. applicationContext is
         * used deliberately: holding an Activity or Fragment context in a
         * long-lived object would leak that screen.
         */
        @Volatile
        private var instance: DatabaseHelper? = null

        fun getInstance(context: Context): DatabaseHelper =
            instance ?: synchronized(this) {
                instance ?: DatabaseHelper(context.applicationContext).also { instance = it }
            }

        private const val DATABASE_NAME = "student_portal.db"
        private const val DATABASE_VERSION = 3

        // users table
        private const val TABLE_USERS = "users"
        private const val COL_USER_ID = "id"
        private const val COL_USER_NAME = "name"
        private const val COL_USER_EMAIL = "email"
        private const val COL_USER_PASSWORD = "password"

        // students table
        private const val TABLE_STUDENTS = "students"
        private const val COL_STUDENT_ID = "id"
        private const val COL_STUDENT_NAME = "full_name"
        private const val COL_STUDENT_COURSE = "course"
        private const val COL_STUDENT_AGE = "age"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE_USERS (" +
                "$COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_USER_NAME TEXT NOT NULL, " +
                "$COL_USER_EMAIL TEXT NOT NULL UNIQUE, " +
                "$COL_USER_PASSWORD TEXT NOT NULL)"
        )

        db.execSQL(
            "CREATE TABLE $TABLE_STUDENTS (" +
                "$COL_STUDENT_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_STUDENT_NAME TEXT NOT NULL, " +
                "$COL_STUDENT_COURSE TEXT NOT NULL, " +
                "$COL_STUDENT_AGE INTEGER NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Simple upgrade strategy for a coursework app: drop and rebuild.
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_STUDENTS")
        onCreate(db)
    }

    // ---------- users ----------

    /** Returns true if this email already has an administrator account. */
    fun userExists(email: String): Boolean {
        // `use` closes the cursor automatically, even if an exception is thrown —
        // Kotlin's equivalent of a try-with-resources block.
        readableDatabase.query(
            TABLE_USERS, arrayOf(COL_USER_ID),
            "$COL_USER_EMAIL = ?", arrayOf(email),
            null, null, null
        ).use { cursor ->
            return cursor.count > 0
        }
    }

    /** Creates a new administrator account. Returns true on success. */
    fun createUser(name: String, email: String, password: String): Boolean {
        val values = ContentValues().apply {
            put(COL_USER_NAME, name)
            put(COL_USER_EMAIL, email)
            put(COL_USER_PASSWORD, password)
        }
        return writableDatabase.insert(TABLE_USERS, null, values) != -1L
    }

    /** Checks an email/password pair against the users table. */
    fun checkLogin(email: String, password: String): Boolean {
        readableDatabase.query(
            TABLE_USERS, arrayOf(COL_USER_ID),
            "$COL_USER_EMAIL = ? AND $COL_USER_PASSWORD = ?",
            arrayOf(email, password),
            null, null, null
        ).use { cursor ->
            return cursor.count > 0
        }
    }

    // ---------- students ----------

    /** Inserts a student record. Returns true on success. */
    fun addStudent(fullName: String, course: String, age: Int): Boolean {
        val values = ContentValues().apply {
            put(COL_STUDENT_NAME, fullName)
            put(COL_STUDENT_COURSE, course)
            put(COL_STUDENT_AGE, age)
        }
        return writableDatabase.insert(TABLE_STUDENTS, null, values) != -1L
    }

    /** Returns every registered student as a display string, newest first. */
    fun getAllStudents(): List<String> {
        val students = mutableListOf<String>()
        readableDatabase.query(
            TABLE_STUDENTS, null, null, null,
            null, null, "$COL_STUDENT_ID DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_NAME))
                val course = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_COURSE))
                val age = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STUDENT_AGE))
                students.add("$name  |  $course  |  Age $age")
            }
        }
        return students
    }

    /** Total number of student records held. */
    fun getStudentCount(): Int {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_STUDENTS", null).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }
}
