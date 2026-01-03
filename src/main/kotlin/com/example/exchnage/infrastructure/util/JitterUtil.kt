package com.example.exchnage.infrastructure.util

import java.util.concurrent.ThreadLocalRandom

object JitterUtil {
    fun randomMinutes(min: Int, max: Int): Long {
        val safeMin = min.coerceAtLeast(0)
        val safeMax = max.coerceAtLeast(safeMin)
        return if (safeMax == safeMin) {
            safeMin.toLong()
        } else {
            ThreadLocalRandom.current().nextLong(safeMin.toLong(), safeMax.toLong() + 1)
        }
    }

    fun randomSeconds(min: Int, max: Int): Long {
        val safeMin = min.coerceAtLeast(0)
        val safeMax = max.coerceAtLeast(safeMin)
        return if (safeMax == safeMin) {
            safeMin.toLong()
        } else {
            ThreadLocalRandom.current().nextLong(safeMin.toLong(), safeMax.toLong() + 1)
        }
    }
}
