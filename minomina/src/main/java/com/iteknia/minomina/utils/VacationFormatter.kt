package com.iteknia.minomina.utils

import java.util.Locale
import kotlin.math.abs

object VacationFormatter {
    fun format(value: Float, maxDecimals: Int = 1): String {
        if (abs(value - value.toInt()) < 0.0001f) {
            return value.toInt().toString()
        }
        return String.format(Locale.US, "%.${maxDecimals}f", value)
    }
}
