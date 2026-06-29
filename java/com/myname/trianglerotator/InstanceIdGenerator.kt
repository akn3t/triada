package com.myname.trianglerotator

object InstanceIdGenerator {
    private var nextId = 1L

    fun getNextId(): Long = nextId++

    fun reset() {
        nextId = 1L
    }
}