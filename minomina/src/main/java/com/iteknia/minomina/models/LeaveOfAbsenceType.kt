package com.iteknia.minomina.models

data class LeaveOfAbsenceType(
    val permisoId: String,
    val permiso: String,
    val requiereSaldoVacaciones: Int = 0,
    val esVacaciones: Int = 0
) {
    fun requiresVacationBalance(): Boolean = requiereSaldoVacaciones == 1
    fun isVacationType(): Boolean = esVacaciones == 1 || requiereSaldoVacaciones == 1
}