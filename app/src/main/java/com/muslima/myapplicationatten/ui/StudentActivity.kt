@file:Suppress("DEPRECATION")

package com.muslima.myapplicationatten.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.muslima.myapplicationatten.R
import com.muslima.myapplicationatten.databinding.ActivityStudentBinding
import com.muslima.myapplicationatten.databinding.ToolbarBinding
import com.muslima.myapplicationatten.item.MyCalendar
import com.muslima.myapplicationatten.item.MyDialog
import com.muslima.myapplicationatten.item.StudentAdapter
import com.muslima.myapplicationatten.item.StudentClickListener
import com.muslima.myapplicationatten.item.StudentItem
import com.muslima.myapplicationatten.item.db.DbHelper
import com.muslima.myapplicationatten.utils.MyUtils

@SuppressLint("SetTextI18n", "NotifyDataSetChanged", "DEPRECATION")
class StudentActivity : AppCompatActivity(), StudentClickListener {
    private var className: String? = null
    private var subjectName: String? = null
    private var classPosition = 0
    private var cid: Long = 0
    val studentItems = mutableListOf<StudentItem>()
    private lateinit var studentAdapter: StudentAdapter
    private lateinit var dbHelper: DbHelper
    private lateinit var binding: ActivityStudentBinding
    private lateinit var calendar: MyCalendar
    private lateinit var toolbar: ToolbarBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentBinding.inflate(layoutInflater)
        setContentView(binding.root)
        dbHelper = DbHelper(this)
        calendar = MyCalendar(this)
        studentAdapter = StudentAdapter(this, this)
        className = intent.getStringExtra(MyUtils.CLASS_NAME_KEY)
        subjectName = intent.getStringExtra(MyUtils.SUBJECT_NAME_KEY)
        classPosition = intent.getIntExtra(MyUtils.POSITION_KEY, -1)
        cid = intent.getLongExtra(MyUtils.CID_KEY, -1)
        toolbar = binding.toolbarStudent
        setToolbar()
        loadData()
        binding.studentItem.layoutManager = LinearLayoutManager(this)
        studentAdapter.submitList(studentItems)
        binding.studentItem.adapter = studentAdapter
        loadStatus()
    }

    private fun loadStatus() {
        val cursor = dbHelper.getStatus(cid, calendar.getDate())
        studentItems.clear()
        while (cursor.moveToNext()) {
            val sid = cursor.getLong(cursor.getColumnIndexOrThrow(DbHelper.S_ID))
            val roll = cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.ROLL))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.STUDENT_NAME))
            val statusCol = cursor.getColumnIndex(DbHelper.STATUS_STATUS)
            val status = if (statusCol != -1) cursor.getString(statusCol) else null
            studentItems.add(
                StudentItem(
                    sid = sid,
                    roll = roll,
                    name = name,
                    status = status ?: ""
                )
            )
        }
        cursor.close()
        studentAdapter.notifyDataSetChanged()
    }

    private fun loadData() {
        val cursor = dbHelper.getStudentTable(cid)
        studentItems.clear()
        while (cursor.moveToNext()) {
            val sid = cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.S_ID))
            val roll = cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.ROLL))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.STUDENT_NAME))
            studentItems.add(StudentItem(sid.toLong(), roll, name))
        }
        cursor.close()
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            0 -> showEditStudent(item.groupId)
            1 -> removeStudent(item.groupId)
        }
        return super.onContextItemSelected(item)
    }

    private fun removeStudent(position: Int) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Do you remove the class?")
        builder.setMessage("Are you sure?")
        builder.setIcon(R.drawable.error)
        builder.setPositiveButton("Yes") { dialog, _ ->
            dbHelper.deleteStudent(studentItems[position].getSid())
            studentItems.removeAt(position)
            studentAdapter.notifyItemRemoved(position)
            dialog.dismiss()
        }
        builder.setNegativeButton("No") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }

    private fun showEditStudent(position: Int) {
        val dialog = MyDialog(
            this,
            studentItems[position].getRoll().toString(),
            studentItems[position].getName()
        )
        dialog.setOnDiLogListener(object : MyDialog.OnDiLogListener {
            override fun setDialog(tx1: String, txt2: String) {
                editStudent(position, txt2)
            }
        })
        dialog.show(supportFragmentManager, MyDialog.EDIT_STUDENT_DIALOG)
    }

    private fun editStudent(position: Int, name: String) {
        dbHelper.updaterStudent(studentItems[position].getSid(), name)
        studentItems[position].setName(name)
        studentAdapter.notifyItemChanged(position)
    }

    private fun setToolbar() {
        toolbar.titleTv.text = className
        toolbar.subtitleTv.text = "$subjectName | ${calendar.getDate()}"
        toolbar.backIBtn.setOnClickListener { onBackPressed() }
        toolbar.saveIBtn.setOnClickListener {
            saveStatus()
        }
        toolbar.toolbar.inflateMenu(R.menu.student_menu)
        toolbar.toolbar.setOnMenuItemClickListener { menuItem -> setMenuItem(menuItem) }
    }

    private fun saveStatus() {
        studentItems.forEach { studentsItem ->
            var status = studentsItem.getStatus()
            if (status != "P") status = "A"
            val sid = studentsItem.getSid()
            val date = calendar.getDate()
            if (dbHelper.statusExists(sid, date)) {
                dbHelper.updateStatus(sid, date, status)
                Toast.makeText(this, "update", Toast.LENGTH_SHORT).show()
            } else {
                dbHelper.addStatus(sid, date, status, cid)
                Toast.makeText(this, "insert", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun setMenuItem(menuItem: MenuItem): Boolean {
        if (menuItem.itemId == R.id.addStudentMenu) showAddStudent()
        if (menuItem.itemId == R.id.changeDateMenu) showChangeDateDialog()
        if (menuItem.itemId == R.id.sheetListMenu) showSheet()
        return true
    }

    private fun showSheet() {
        val idArray = LongArray(studentItems.size) { studentItems[it].getSid() }
        val rollArray = IntArray(studentItems.size) { studentItems[it].getRoll() }
        val nameArray = Array(studentItems.size) { studentItems[it].getName() }

        val sheetList = Intent(this@StudentActivity, MySheetListActivity::class.java)
        sheetList.putExtra(MyUtils.CID_KEY, cid)
        sheetList.putExtra(MyUtils.ID_ARRAY_KEY, idArray)
        sheetList.putExtra(MyUtils.ROLL_ARRAY_KEY, rollArray)
        sheetList.putExtra(MyUtils.NAME_ARRAY_KEY, nameArray)

        startActivity(sheetList)

    }

    private fun showChangeDateDialog() {
        calendar.setOnCalendarOkClickListener(object : MyCalendar.OnCalendarOkClickListener {
            override fun onCalendarOkClick(year: Int, month: Int, day: Int) {
                calendarChange(year, month, day)
            }
        })
        calendar.show(supportFragmentManager, "")
    }

    private fun calendarChange(year: Int, month: Int, day: Int) {
        calendar.setDate(year, month, day)
        toolbar.subtitleTv.text = "$subjectName | ${calendar.getDate()}"
        loadStatus()
        studentAdapter.notifyDataSetChanged()
    }

    private fun showAddStudent() {
        val dialog = MyDialog(this)
        dialog.setOnDiLogListener(object : MyDialog.OnDiLogListener {
            override fun setDialog(tx1: String, txt2: String) {
                addStudent(tx1, txt2)
            }
        })
        dialog.show(supportFragmentManager, MyDialog.ADD_STUDENT_DIALOG)
    }

    private fun addStudent(roll: String, name: String) {
        val sid = dbHelper.addStudent(cid, roll.toInt(), name)
        val addStudent = StudentItem(sid = sid, roll = roll.toInt(), name = name)
        studentItems.add(addStudent)
        studentAdapter.notifyDataSetChanged()
    }

    override fun showAllStatus(position: Int) {
        var status = studentItems[position].getStatus()
        status = if (status == "P")
            "A"
        else
            "P"
        studentItems[position].setStatus(status)
        studentAdapter.notifyItemChanged(position)
    }
}