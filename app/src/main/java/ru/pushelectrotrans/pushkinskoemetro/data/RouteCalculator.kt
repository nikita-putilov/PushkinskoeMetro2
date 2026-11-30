package ru.pushelectrotrans.pushkinskoemetro.data

import ru.pushelectrotrans.pushkinskoemetro.model.MetroData
import ru.pushelectrotrans.pushkinskoemetro.model.Station
import kotlin.math.ceil

object RouteCalculator {

    /**
     * Actual track length between adjoining stations is 2.66 km:
     * Moskovsky Prospekt -> Serebryanka ~0.99 km, Serebryanka -> Pushkino Park ~1.67 km.
     *
     * Times include acceleration, braking and a 45 second dwell at the departure station:
     * 1:58 and 2:33 respectively (70 km/h, 81-717/714, 4 cars).
     */
    private val segmentSeconds = mapOf(
        pair("moskovsky_prospekt", "serebryanka") to 118,
        pair("serebryanka", "pushkino_park") to 153
    )

    fun route(from: Station?, to: Station?): List<Station> {
        if (from == null || to == null || from == to) return emptyList()

        val fromIndex = MetroData.stations.indexOf(from)
        val toIndex = MetroData.stations.indexOf(to)
        if (fromIndex < 0 || toIndex < 0) return emptyList()

        val indices = if (fromIndex < toIndex) {
            fromIndex..toIndex
        } else {
            fromIndex downTo toIndex
        }

        return indices.map { MetroData.stations[it] }
    }

    fun minutes(route: List<Station>): Int {
        if (route.size < 2) return 0

        var seconds = 0
        for (index in 0 until route.size - 1) {
            seconds += segmentSeconds[pair(route[index].id, route[index + 1].id)] ?: 0
        }

        // The UI shows an approximate value, so round up to whole minutes.
        return ceil(seconds / 60.0).toInt()
    }

    private fun pair(first: String, second: String): String =
        if (first <= second) "$first|$second" else "$second|$first"
}
