package com.muslima.myapplicationatten.item.db

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    // CLASS TABLE
    val createClassTable = """
            CREATE TABLE $TABLE_CLASS (
                $C_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $C_NAME TEXT,
                $SUBJECT_NAME TEXT
            );
        """.trimIndent()
    val dropClassTable = "DROP TABLE IF EXISTS $TABLE_CLASS"
    val selectClassTable = "SELECT * FROM $TABLE_CLASS"

    // STUDENT TABLE
    val createStudentTable = """
            CREATE TABLE $TABLE_STUDENT (
                $S_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $ST_C_ID INTEGER,
                $ROLL INTEGER,
                $STUDENT_NAME TEXT,
                FOREIGN KEY($ST_C_ID) REFERENCES $TABLE_CLASS($C_ID)
            );
        """.trimIndent()
    val selectStudentTable = "SELECT * FROM $TABLE_STUDENT WHERE $C_ID = ? ORDER BY $ROLL"
    val dropStudentTable = "DROP TABLE IF EXISTS $TABLE_STUDENT"

    // STATUS TABLE
    val createStatusTable = """
            CREATE TABLE $TABLE_STATUS (
                $STATUS_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $C_ID INTEGER,
                $STATUS_SID INTEGER,
                $STATUS_DATE TEXT,
                $STATUS_STATUS TEXT,
                FOREIGN KEY($STATUS_SID) REFERENCES $TABLE_STUDENT($S_ID),
                FOREIGN KEY($C_ID) REFERENCES $TABLE_CLASS($C_ID)
            );
        """.trimIndent()
    val dropStatusTable = "DROP TABLE IF EXISTS $TABLE_STATUS"
    override fun onCreate(db: SQLiteDatabase?) {
        db!!.execSQL(createClassTable)
        db.execSQL(createStudentTable)
        db.execSQL(createStatusTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase?,
        p1: Int,
        p2: Int
    ) {
        db!!.execSQL(dropClassTable)
        db.execSQL(dropStudentTable)
        db.execSQL(dropStatusTable)
        onCreate(db)
    }

    fun addClass(className: String, subjectName: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(C_NAME, className)
            put(SUBJECT_NAME, subjectName)
        }
        return db.insert(TABLE_CLASS, null, values)
    }
    fun getStatusForDate(studentId: Long, date: String): String? {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT STATUS FROM STATUS_TABLE WHERE S_ID=? AND DATE=?",
            arrayOf(studentId.toString(), date)
        )

        var result: String? = null
        if (cursor.moveToFirst()) {
            result = cursor.getString(0)
        }
        cursor.close()
        return result
    }


    fun updateClass(cid: Long, className: String, subjectName: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(C_NAME, className)
            put(SUBJECT_NAME, subjectName)
        }
        return db.update(TABLE_CLASS, values, "$C_ID = ?", arrayOf(cid.toString()))
    }

    fun getClassTable(): Cursor {
        val db = readableDatabase
        return db.rawQuery(selectClassTable, null)
    }

    fun deleteClass(cid: Long): Int {
        val db = writableDatabase
        return db.delete(TABLE_CLASS, "$C_ID = ?", arrayOf(cid.toString()))
    }

    fun addStudent(cid: Long, roll: Int, name: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(C_ID, cid.toInt())
            put(ROLL, roll)
            put(STUDENT_NAME, name)
        }
        return db.insert(TABLE_STUDENT, null, values)
    }

    fun updaterStudent(sid: Long, name: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(STUDENT_NAME, name)
        }
        return db.update(TABLE_STUDENT, values, "$S_ID=?", arrayOf(sid.toString()))
    }

    fun getStudentTable(cid: Long): Cursor {
        val db = readableDatabase
        return db.rawQuery(selectStudentTable, arrayOf(cid.toString()))
    }

    fun deleteStudent(sid: Long): Int {
        val db = readableDatabase
        return db.delete(TABLE_STUDENT, "$S_ID=?", arrayOf(sid.toString()))
    }

    fun addStatus(sid: Long, date: String, status: String, cid: Long): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(S_ID, sid)
            put(C_ID, cid)
            put(STATUS_DATE, date)
            put(STATUS_STATUS, status)
        }
        return db.insert(TABLE_STATUS, null, values)
    }

    fun updateStatus(sid: Long, date: String, status: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(STATUS_STATUS, status)
        }
        val whereClause = "$STATUS_DATE = ? AND $S_ID = ?"
        val whereArgs = arrayOf(date, sid.toString())
        return db.update(TABLE_STATUS, values, whereClause, whereArgs)
    }

    fun getStatus(cid: Long, date: String): Cursor {
        val db = readableDatabase

        val query = """
        SELECT s.$S_ID, s.$ROLL, s.$STUDENT_NAME,
               st.$STATUS_STATUS
        FROM $TABLE_STUDENT s
        LEFT JOIN $TABLE_STATUS st
        ON s.$S_ID = st.$S_ID AND st.$STATUS_DATE = ?
        WHERE s.$C_ID = ?
        ORDER BY s.$ROLL ASC;
    """

        return db.rawQuery(query, arrayOf(date, cid.toString()))
    }

    @SuppressLint("Recycle")
    fun statusExists(sid: Long, date: String): Boolean {
        val db = readableDatabase
        val query = "SELECT 1 FROM $TABLE_STATUS WHERE $S_ID = ? AND $STATUS_DATE = ? LIMIT 1"
        val cursor = db.rawQuery(query, arrayOf(sid.toString(), date))
        val exists = cursor.moveToFirst()
        return exists
    }

    fun getDistinctMonths(cid: Long): Cursor {
        val db = readableDatabase
        val columns = arrayOf("substr($STATUS_DATE, 4, 7) AS month_year")
        val selection = "$C_ID = ?"
        val selectionArgs = arrayOf(cid.toString())
        val groupBy = "substr($STATUS_DATE, 4, 7)"
        return db.query(
            TABLE_STATUS,
            columns,
            selection,
            selectionArgs,
            groupBy,
            null,
            null
        )
    }

    companion object {
        private const val DATABASE_NAME = "attendance.db"
        private const val DATABASE_VERSION = 1

        // ----- TABLE NAMES -----
        const val TABLE_CLASS = "CLASS_TABLE"
        const val TABLE_STUDENT = "STUDENT_TABLE"
        const val TABLE_STATUS = "STATUS_TABLE"

        // ----- CLASS TABLE -----
        const val C_ID = "C_ID"
        const val C_NAME = "CLASS_NAME"
        const val SUBJECT_NAME = "SUBJECT_NAME"

        // ----- STUDENT TABLE -----
        const val S_ID = "S_ID"
        const val ST_C_ID = "C_ID"
        const val ROLL = "ROLL"
        const val STUDENT_NAME = "STUDENT_NAME"

        // ----- STATUS TABLE -----
        const val STATUS_ID = "ID"
        const val STATUS_SID = "S_ID"
        const val STATUS_DATE = "DATE"
        const val STATUS_STATUS = "STATUS"
    }
}