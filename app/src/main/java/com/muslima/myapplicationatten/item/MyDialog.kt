package com.muslima.myapplicationatten.item

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.muslima.myapplicationatten.databinding.ClassDiaogBinding

@SuppressLint("SetTextI18n")
class MyDialog(
    private val context: Context,
    private val tx1: String = "",
    private val txt2: String = ""
) : DialogFragment() {
    private var _binding: ClassDiaogBinding? = null
    private val binding get() = _binding!!

    interface OnDiLogListener {
        fun setDialog(tx1: String, txt2: String)
    }

    private lateinit var onDiLogListener: OnDiLogListener
    fun setOnDiLogListener(onDiLogListener: OnDiLogListener) {
        this.onDiLogListener = onDiLogListener
    }

    @SuppressLint("UseKtx")
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        var dialog: Dialog? = null
        if (tag.equals(ADD_CLASS_DIALOG)) dialog = getAddClass()
        if (tag.equals(ADD_STUDENT_DIALOG)) dialog = getAddStudent()
        if (tag.equals(EDIT_CLASS_DIALOG)) dialog = getEditClass()
        if (tag.equals(EDIT_STUDENT_DIALOG)) dialog = getEditStudent()
        dialog!!.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return dialog
    }

    private fun getEditStudent(): Dialog? {
        val builder = AlertDialog.Builder(context)
        _binding = ClassDiaogBinding.inflate(layoutInflater)
        builder.setView(binding.root)
        binding.titleTv.text = "Edit student"
        binding.tx2.hint = "name"
        binding.tx1.setText(tx1)
        binding.tx2.setText(txt2)
        binding.tx1.isEnabled = false
        binding.cancelBtn.setOnClickListener { dismiss() }
        binding.addBtn.text = "update"
        binding.addBtn.setOnClickListener {
            val roll = binding.tx1.text.toString().trim()
            val name = binding.tx2.text.toString().trim()
            onDiLogListener.setDialog(roll, name)
            dismiss()
        }
        return builder.create()
    }

    private fun getEditClass(): Dialog? {
        val builder = AlertDialog.Builder(context)
        _binding = ClassDiaogBinding.inflate(layoutInflater)
        builder.setView(binding.root)
        binding.titleTv.text = "Edit class"
        binding.tx1.setText(tx1)
        binding.tx2.setText(txt2)
        binding.tx1.hint = "class name"
        binding.tx2.hint = "subject name"
        binding.cancelBtn.setOnClickListener { dismiss() }
        binding.addBtn.text = "update"
        binding.addBtn.setOnClickListener {
            val className = binding.tx1.text.toString().trim()
            val subName = binding.tx2.text.toString().trim()
            onDiLogListener.setDialog(className, subName)
            dismiss()
        }
        return builder.create()
    }

    private fun getAddStudent(): Dialog? {
        val builder = AlertDialog.Builder(context)
        _binding = ClassDiaogBinding.inflate(layoutInflater)
        builder.setView(binding.root)
        binding.titleTv.text = "Add new Student"
        binding.tx1.hint = "roll"
        binding.tx2.hint = "name"
        binding.cancelBtn.setOnClickListener { dismiss() }
        binding.addBtn.setOnClickListener {
            val roll = binding.tx1.text.toString().trim()
            val name = binding.tx2.text.toString().trim()
            if (roll.isEmpty() || name.isEmpty()) Toast.makeText(
                context,
                "Filled",
                Toast.LENGTH_LONG
            ).show()
            else {
                onDiLogListener.setDialog(roll, name)
                binding.tx1.setText("${roll.toInt() + 1}")
                binding.tx2.setText("")
            }
        }
        return builder.create()
    }

    private fun getAddClass(): Dialog? {
        val builder = AlertDialog.Builder(context)
        _binding = ClassDiaogBinding.inflate(layoutInflater)
        builder.setView(binding.root)
        binding.titleTv.text = "Add new class"
        binding.tx1.hint = "class name"
        binding.tx2.hint = "subject name"
        binding.cancelBtn.setOnClickListener { dismiss() }
        binding.addBtn.setOnClickListener {
            val className = binding.tx1.text.toString().trim()
            val subName = binding.tx2.text.toString().trim()
            if (className.isEmpty() || subName.isEmpty()) Toast.makeText(
                context,
                "Filled",
                Toast.LENGTH_LONG
            ).show()
            else {
                onDiLogListener.setDialog(className, subName)
                dismiss()
            }
        }
        return builder.create()
    }

    companion object {
        const val ADD_CLASS_DIALOG = "add class"
        const val EDIT_CLASS_DIALOG = "edit class"
        const val ADD_STUDENT_DIALOG = "add student"
        const val EDIT_STUDENT_DIALOG = "edit student"
    }
}