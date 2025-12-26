package com.muslima.myapplicationatten.item

class ClassItem(private var className: String, private var subjectName: String) {
    private var id: Long = 0

    constructor(id: Long, className: String, subjectName: String) :
            this(className, subjectName) {
        this.id = id
    }

    fun getClassId(): Long = id
    fun setClassId(id: Long) {
        this.id = id
    }

    fun getClassName(): String = className
    fun setClassName(className: String) {
        this.className = className
    }

    fun getSubjectName(): String = subjectName
    fun setSubjectName(subjectName: String) {
        this.subjectName = subjectName
    }
}