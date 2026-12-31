package com.moltobene.app.data.cooking

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CookingTimersTest {

    private class FakeAlarm : TimerAlarm {
        var ringing = false
        override fun start() {
            ringing = true
        }

        override fun stop() {
            ringing = false
        }
    }

    private var now = 0L
    private val alarm = FakeAlarm()
    private val timers = CookingTimers(CoroutineScope(SupervisorJob() + Dispatchers.Default), { now }, { alarm })

    @Test
    fun derselbeTimerLaeuftNurEinmal() {
        timers.start("a", "Suppe", 2, 1200)
        timers.start("a", "Suppe", 2, 1200)
        timers.start("a", "Suppe", 2, 300)
        assertEquals(listOf(1200, 300), timers.timers.value.map { it.seconds })
    }

    @Test
    fun hoechstensSechsTimer() {
        repeat(10) { timers.start("a", "Suppe", it + 1, 600) }
        assertEquals(CookingTimers.MAX_TIMERS, timers.timers.value.size)
    }

    @Test
    fun restzeitUndAblauf() {
        timers.start("a", "Suppe", 2, 60)
        val timer = timers.timers.value.single()
        assertEquals(60, timer.remainingSeconds(0))
        assertEquals(1, timer.remainingSeconds(59_500))
        assertEquals(0, timer.remainingSeconds(61_000))
        assertTrue(CookingTimers.expired(listOf(timer), 59_999).none { it.finished })
        assertTrue(CookingTimers.expired(listOf(timer), 60_000).all { it.finished })
    }

    @Test
    fun verlaengernUndBeenden() {
        timers.start("a", "Suppe", 2, 60)
        val id = timers.timers.value.single().id
        timers.extend(id, 60)
        assertEquals(120_000L, timers.timers.value.single().endsAt)
        alarm.ringing = true
        timers.stop(id)
        assertTrue(timers.timers.value.isEmpty())
        assertTrue(!alarm.ringing)
    }

    @Test
    fun anzeigeDerRestzeit() {
        assertEquals("0:05", CookingTimer.clock(5))
        assertEquals("12:05", CookingTimer.clock(725))
        assertEquals("1:05:09", CookingTimer.clock(3909))
    }
}
