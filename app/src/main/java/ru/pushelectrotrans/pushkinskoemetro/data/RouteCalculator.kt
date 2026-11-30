package ru.pushelectrotrans.pushkinskoemetro.data

import ru.pushelectrotrans.pushkinskoemetro.model.MetroData
import ru.pushelectrotrans.pushkinskoemetro.model.Station

object RouteCalculator {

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
        return (route.size - 1) + (route.size - 2)
    }
}
