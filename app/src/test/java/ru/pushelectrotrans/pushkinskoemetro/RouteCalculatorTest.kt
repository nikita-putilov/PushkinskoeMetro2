package ru.pushelectrotrans.pushkinskoemetro

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.pushelectrotrans.pushkinskoemetro.data.RouteCalculator
import ru.pushelectrotrans.pushkinskoemetro.model.MetroData

class RouteCalculatorTest {

    private val first = MetroData.stations[0]
    private val middle = MetroData.stations[1]
    private val last = MetroData.stations[2]

    @Test
    fun forwardRouteIncludesAllStations() {
        val route = RouteCalculator.route(first, last)
        assertEquals(listOf(first, middle, last), route)
    }

    @Test
    fun backwardRouteIsSupported() {
        val route = RouteCalculator.route(last, first)
        assertEquals(listOf(last, middle, first), route)
    }

    @Test
    fun sameStationGivesEmptyRoute() {
        assertTrue(RouteCalculator.route(middle, middle).isEmpty())
    }

    @Test
    fun nullStationGivesEmptyRoute() {
        assertTrue(RouteCalculator.route(null, last).isEmpty())
        assertTrue(RouteCalculator.route(first, null).isEmpty())
    }

    @Test
    fun travelTimeUsesRealSegmentDurations() {
        assertEquals(0, RouteCalculator.minutes(emptyList()))
        assertEquals(2, RouteCalculator.minutes(listOf(first, middle)))
        assertEquals(3, RouteCalculator.minutes(listOf(middle, last)))
        assertEquals(5, RouteCalculator.minutes(listOf(first, middle, last)))
        assertEquals(5, RouteCalculator.minutes(listOf(last, middle, first)))
    }
}
