package com.muslima.myapplicationatten.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.muslima.myapplicationatten.R
import com.muslima.myapplicationatten.databinding.ActivityMainBinding
import com.muslima.myapplicationatten.item.ClassAdapter
import com.muslima.myapplicationatten.item.ClassItem
import com.muslima.myapplicationatten.item.MyClassListener
import com.muslima.myapplicationatten.item.MyDialog
import com.muslima.myapplicationatten.item.db.DbHelper
import com.muslima.myapplicationatten.utils.MyUtils.CID_KEY
import com.muslima.myapplicationatten.utils.MyUtils.CLASS_NAME_KEY
import com.muslima.myapplicationatten.utils.MyUtils.POSITION_KEY
import com.muslima.myapplicationatten.utils.MyUtils.SUBJECT_NAME_KEY

@SuppressLint("SetTextI18n", "NotifyDataSetChanged")
class MainActivity : AppCompatActivity(), MyClassListener {
    private lateinit var binding: ActivityMainBinding
    private val classItems = mutableListOf<ClassItem>()
    private lateinit var dbHelper: DbHelper
    private lateinit var classAdapter: ClassAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        dbHelper = DbHelper(this)
        classAdapter = ClassAdapter(this, this)
        binding.fab.setOnClickListener { showDialog() }
        classAdapter.submitList(classItems)
        binding.classRcv.layoutManager = LinearLayoutManager(this)
        binding.classRcv.adapter = classAdapter
        setToolbar()
        loadData()
    }

    private fun loadData() {
        val cursor = dbHelper.getClassTable()
        classItems.clear()
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(DbHelper.C_ID))
            val className = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.C_NAME))
            val subjectName = cursor.getString(cursor.getColumnIndexOrThrow(DbHelper.SUBJECT_NAME))
            classItems.add(
                ClassItem(
                    id = id.toLong(),
                    className = className,
                    subjectName = subjectName
                )
            )
        }
    }

    private fun setToolbar() {
        val toolbar = binding.toolbarMain
        toolbar.titleTv.text = "Attendance App"
        toolbar.subtitleTv.visibility = View.GONE
        toolbar.backIBtn.visibility = View.GONE
        toolbar.saveIBtn.visibility = View.GONE
    }

    private fun showDialog() {
        val dialog = MyDialog(this)
        dialog.setOnDiLogListener(object : MyDialog.OnDiLogListener {
            override fun setDialog(tx1: String, txt2: String) {
                addClass(tx1, txt2)
            }
        })
        dialog.show(supportFragmentManager, MyDialog.ADD_CLASS_DIALOG)
    }

    private fun addClass(className: String, subjectName: String) {
        val cid = dbHelper.addClass(className = className, subjectName = subjectName)
        classItems.add(ClassItem(id = cid, className = className, subjectName = subjectName))
        classAdapter.notifyDataSetChanged()
    }

    override fun showALLStudent(position: Int) {
        val gotoStudent = Intent(this, StudentActivity::class.java)
        gotoStudent.putExtra(CLASS_NAME_KEY, classItems[position].getClassName())
        gotoStudent.putExtra(SUBJECT_NAME_KEY, classItems[position].getSubjectName())
        gotoStudent.putExtra(POSITION_KEY, position)
        gotoStudent.putExtra(CID_KEY, classItems[position].getClassId())
        startActivity(gotoStudent)
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            0 -> showEditClass(item.groupId)
            1 -> removeClass(item.groupId)
        }
        return super.onContextItemSelected(item)
    }

    private fun removeClass(position: Int) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Do you remove the class?")
        builder.setMessage("Are you sure?")
        builder.setIcon(R.drawable.error)
        builder.setPositiveButton("Yes") { dialog, _ ->
            dbHelper.deleteClass(classItems[position].getClassId())
            classItems.removeAt(position)
            classAdapter.notifyItemRemoved(position)
            dialog.dismiss()
        }

        builder.setNegativeButton("No") { dialog, _ ->
            dialog.dismiss()
        }
        builder.create().show()
    }

    private fun showEditClass(position: Int) {
        val dialog = MyDialog(
            this,
            classItems[position].getClassName(),
            classItems[position].getSubjectName()
        )
        dialog.setOnDiLogListener(object : MyDialog.OnDiLogListener {
            override fun setDialog(tx1: String, txt2: String) {
                editClass(position, tx1, txt2)
            }
        })
        dialog.show(supportFragmentManager, MyDialog.EDIT_CLASS_DIALOG)
    }

    private fun editClass(position: Int, className: String, subjectName: String) {
        dbHelper.updateClass(classItems[position].getClassId(), className, subjectName)
        classItems[position].setClassName(className)
        classItems[position].setSubjectName(subjectName)
        classAdapter.notifyItemChanged(position)
    }

}