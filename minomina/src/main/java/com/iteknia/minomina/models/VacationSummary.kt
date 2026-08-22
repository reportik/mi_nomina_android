package com.iteknia.minomina.models

data class VacationSummary(
    val aniosCumplidos: Float = 0f,
    val aniosProporcional: Float = 0f,
    val diasDerecho: Float = 0f,
    val diasTomados: Float = 0f,
    val diasDisponibles: Float = 0f,
    val puedeSolicitar: Boolean = false
)
