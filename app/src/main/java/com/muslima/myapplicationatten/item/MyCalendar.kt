package com.muslima.myapplicationatten.item

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.text.format.DateFormat
import androidx.fragment.app.DialogFragment
import java.util.Calendar

class MyCalendar(private val context: Context) : DialogFragment() {
    val calendar: Calendar = Calendar.getInstance()

    interface OnCalendarOkClickListener {
        fun onCalendarOkClick(year: Int, month: Int, day: Int)
    }

    private lateinit var onCalendarOkClickListener: OnCalendarOkClickListener
    fun setOnCalendarOkClickListener(onCalendarOkClickListener: OnCalendarOkClickListener) {
        this.onCalendarOkClickListener = onCalendarOkClickListener
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return DatePickerDialog(
            context, { v, year, month, day ->
                onCalendarOkClickListener.onCalendarOkClick(year, month, day)
            }, calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
        )
    }
    fun setDate(year: Int,month: Int,day: Int){
        calendar.set(Calendar.YEAR,year)
        calendar.set(Calendar.MONTH,month)
        calendar.set(Calendar.DAY_OF_MONTH,day)
    }
    fun getDate(): String= DateFormat.format("dd/MM/yyyy",calendar).toString()
}