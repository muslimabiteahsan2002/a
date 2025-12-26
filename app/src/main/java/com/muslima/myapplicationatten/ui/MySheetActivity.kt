package com.muslima.myapplicationatten.ui

import android.annotation.SuppressLint
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.muslima.myapplicationatten.databinding.ActivityMySheetBinding
import com.muslima.myapplicationatten.item.db.DbHelper
import com.muslima.myapplicationatten.utils.MyUtils
import java.util.Calendar

class MySheetActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMySheetBinding
    private var month = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMySheetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        month = intent.getStringExtra(MyUtils.MONTH_KEY) ?: "Unknown"
        buildTable()
        setToolbar()
    }

    @SuppressLint("SetTextI18n")
    @Suppress("DEPRECATION")
    private fun setToolbar() {
        val toolbar = binding.sheetToolbar
        toolbar.backIBtn.setOnClickListener { onBackPressed() }
        toolbar.titleTv.text = month
        toolbar.subtitleTv.visibility = View.GONE
        toolbar.saveIBtn.visibility = View.GONE
    }

    @SuppressLint("SetTextI18n")
    private fun buildTable() {
        val dbHelper = DbHelper(this)
        val table = binding.tableLayout
        table.removeAllViews()
        val idArray: LongArray = intent.getLongArrayExtra(MyUtils.ID_ARRAY_KEY) ?: longArrayOf()
        val rollArray: IntArray = intent.getIntArrayExtra(MyUtils.ROLL_ARRAY_KEY) ?: intArrayOf()
        val nameArray: Array<String> =
            intent.getStringArrayExtra(MyUtils.NAME_ARRAY_KEY) ?: arrayOf()
        val days = getMonth(month)
        val rowSize = idArray.size + 1
        val rows = Array(rowSize) { TableRow(this) }
        val rollTvs = Array(rowSize) { TextView(this) }
        val nameTvs = Array(rowSize) { TextView(this) }
        val statusTvs = Array(rowSize) { Array(days + 1) { TextView(this) } }
        for (i in 0 until rowSize) {
            rollTvs[i] = TextView(this)
            nameTvs[i] = TextView(this)
            for (d in 1..days) {
                statusTvs[i][d] = TextView(this)
            }
        }
        rollTvs[0].text = "Roll"
        rollTvs[0].setTypeface(rollTvs[0].typeface, Typeface.BOLD)
        nameTvs[0].text = "Name"
        nameTvs[0].setTypeface(nameTvs[0].typeface, Typeface.BOLD)
        for (d in 1..days) {
            statusTvs[0][d].text = "$d"
            statusTvs[0][d].setTypeface(statusTvs[0][d].typeface, Typeface.BOLD)
        }
        for (i in 1 until rowSize) {
            rollTvs[i].text = "${rollArray[i - 1]}"
            nameTvs[i].text = nameArray[i - 1]
            for (d in 1..days) {
                var day = "$d"
                if (day.length == 1) day = "0$day"
                val date = "$day/$month"
                val status = dbHelper.getStatusForDate(idArray[i - 1], date)
                statusTvs[i][d].text = status
            }
        }
        for (i in 0 until rowSize) {
            rollTvs[i].setPadding(16, 16, 16, 16)
            nameTvs[i].setPadding(16, 16, 16, 16)
            rows[i].addView(rollTvs[i])
            rows[i].addView(nameTvs[i])
            for (d in 1..days) {
                statusTvs[i][d].setPadding(16, 16, 16, 16)
                rows[i].addView(statusTvs[i][d])
            }
            table.addView(rows[i])
        }
        table.showDividers = TableLayout.SHOW_DIVIDER_MIDDLE
    }

    private fun getMonth(month: String): Int {
        // month format: "02/2025"

        val parts = month.split("/")   // <-- FIXED
        if (parts.size != 2) return 0

        val monthIndex = parts[0].toInt() - 1  // Calendar month is 0-based
        val year = parts[1].toInt()

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, monthIndex)

        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
}