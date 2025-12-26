package com.muslima.myapplicationatten.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.muslima.myapplicationatten.R
import com.muslima.myapplicationatten.databinding.ActivityMySheetListBinding
import com.muslima.myapplicationatten.item.db.DbHelper
import com.muslima.myapplicationatten.utils.MyUtils

class MySheetListActivity : AppCompatActivity() {
    private var cid = -1L
    private val listItems = ArrayList<String>()
    private lateinit var binding: ActivityMySheetListBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMySheetListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        cid = intent.getLongExtra(MyUtils.CID_KEY, -1)
        loadListItems()
        val adapter = ArrayAdapter(this, R.layout.my_date_list_item, R.id.dateListTv, listItems)
        binding.dateListItem.adapter = adapter
        binding.dateListItem.setOnItemClickListener { parent, view, position, id ->
            openSheetItem(
                position
            )
        }
        setToolbar()
    }

    @SuppressLint("SetTextI18n")
    @Suppress("DEPRECATION")
    private fun setToolbar() {
        val toolbar = binding.sheetListToolbar
        toolbar.backIBtn.setOnClickListener { onBackPressed() }
        toolbar.titleTv.text = "Attendance Sheet"
        toolbar.subtitleTv.visibility = View.GONE
        toolbar.saveIBtn.visibility = View.GONE
    }

    private fun openSheetItem(position: Int) {
        val idArray = intent.getLongArrayExtra(MyUtils.ID_ARRAY_KEY)
        val rollArray = intent.getIntArrayExtra(MyUtils.ROLL_ARRAY_KEY)
        val nameArray = intent.getStringArrayExtra(MyUtils.NAME_ARRAY_KEY)
        val sheet = Intent(this, MySheetActivity::class.java)
        sheet.putExtra(MyUtils.ID_ARRAY_KEY, idArray)
        sheet.putExtra(MyUtils.ROLL_ARRAY_KEY, rollArray)
        sheet.putExtra(MyUtils.NAME_ARRAY_KEY, nameArray)
        sheet.putExtra(MyUtils.MONTH_KEY, listItems[position])
        startActivity(sheet)
    }

    private fun loadListItems() {
        listItems.clear()
        val cursor = DbHelper(this).getDistinctMonths((cid))
        while (cursor.moveToNext()) {
            val date = cursor.getString(cursor.getColumnIndexOrThrow("month_year"))
            listItems.add(date)
        }
    }
}