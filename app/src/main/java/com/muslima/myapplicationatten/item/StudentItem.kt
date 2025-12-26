package com.muslima.myapplicationatten.item

class StudentItem(
    private var roll: Int,
    private var name: String,
) {
    private var sid: Long = 0
    private var status = ""

    constructor(sid: Long, roll: Int, name: String) :
            this(roll, name) {
        this.sid = sid
    }

    constructor(sid: Long, roll: Int, name: String, status: String) :
            this(roll, name) {
        this.sid = sid
        this.status = status
    }

    fun getRoll(): Int = roll
    fun setRoll(roll: Int) {
        this.roll = roll
    }

    fun getSid(): Long = sid
    fun setSid(sid: Long) {
        this.sid = sid
    }

    fun getName(): String = name
    fun setName(name: String) {
        this.name = name
    }

    fun getStatus(): String = status
    fun setStatus(status: String) {
        this.status = status
    }
}