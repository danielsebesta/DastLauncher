package dev.sebesta.dastlauncher.data.search.action

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QueryActionParserTest {

    @Test
    fun `alarms, Czech and English, with labels kept as written`() {
        assertEquals(QueryAction.SetAlarm(7, 30), QueryActionParser.parse("budík 7:30"))
        assertEquals(QueryAction.SetAlarm(7, 30, "práce"), QueryActionParser.parse("nastav budík na 7.30 práce"))
        assertEquals(QueryAction.SetAlarm(7, 0), QueryActionParser.parse("alarm 7am"))
        assertEquals(QueryAction.SetAlarm(19, 15), QueryActionParser.parse("alarm 7:15pm"))
        assertEquals(QueryAction.SetAlarm(7, 15), QueryActionParser.parse("vzbuď mě v 7:15"))
        assertEquals(QueryAction.SetAlarm(7, 0), QueryActionParser.parse("wake me at 7"))
        assertNull(QueryActionParser.parse("budík 25:00"))
        assertNull(QueryActionParser.parse("budík 7:99"))
        assertNull(QueryActionParser.parse("budík"))
    }

    @Test
    fun `timers in words and compact units`() {
        assertEquals(QueryAction.SetTimer(600), QueryActionParser.parse("časovač 10 minut"))
        assertEquals(QueryAction.SetTimer(5400), QueryActionParser.parse("timer 1h30m"))
        assertEquals(QueryAction.SetTimer(90), QueryActionParser.parse("odpočet 90 sekund"))
        assertEquals(QueryAction.SetTimer(300, "pasta"), QueryActionParser.parse("timer for 5 minutes pasta"))
        assertEquals(QueryAction.SetTimer(7200), QueryActionParser.parse("časovač 2 hodiny"))
        assertNull(QueryActionParser.parse("timer 0 minutes"))
        assertNull(QueryActionParser.parse("timer 25 hours"))
        assertNull(QueryActionParser.parse("timer pasta"))
    }

    @Test
    fun `flashlight bare, on and off`() {
        assertEquals(QueryAction.Flashlight(null), QueryActionParser.parse("svítilna"))
        assertEquals(QueryAction.Flashlight(true), QueryActionParser.parse("zapni svítilnu"))
        assertEquals(QueryAction.Flashlight(false), QueryActionParser.parse("vypni baterku"))
        assertEquals(QueryAction.Flashlight(true), QueryActionParser.parse("flashlight on"))
        assertEquals(QueryAction.Flashlight(false), QueryActionParser.parse("turn off torch"))
        assertNull(QueryActionParser.parse("svítilna do auta"))
    }

    @Test
    fun `do not disturb, bare, switched and timed`() {
        assertEquals(QueryAction.DoNotDisturb(null), QueryActionParser.parse("nerušit"))
        assertEquals(QueryAction.DoNotDisturb(true, 120), QueryActionParser.parse("zapni nerušit na 2 hodiny"))
        assertEquals(QueryAction.DoNotDisturb(true, 60), QueryActionParser.parse("dnd on for 1 hour"))
        assertEquals(QueryAction.DoNotDisturb(false), QueryActionParser.parse("do not disturb off"))
        assertNull(QueryActionParser.parse("nerušit prosím"))
    }

    @Test
    fun `call keeps the target as written`() {
        assertEquals(QueryAction.Call("mamce"), QueryActionParser.parse("zavolat mamce"))
        assertEquals(QueryAction.Call("777 123 456"), QueryActionParser.parse("zavolej 777 123 456"))
        assertEquals(QueryAction.Call("Mum"), QueryActionParser.parse("call Mum"))
        assertNull(QueryActionParser.parse("zavolat"))
    }

    @Test
    fun `ordinary searches are not actions`() {
        assertNull(QueryActionParser.parse("banka"))
        assertNull(QueryActionParser.parse("hodiny"))
        assertNull(QueryActionParser.parse("my timer app"))
        // By shape "call of duty" is a call to "of duty": the host must show the action beside app
        // matches, never instead of them (see README).
        assertEquals(QueryAction.Call("of duty"), QueryActionParser.parse("call of duty"))
    }
}
