package com.iteknia.minomina.models

data class LeaveOfAbsence(
    val Id: String,
    val Estatus: String,
    val CHI_FechaInicio: String,
    val CHI_FechaTermino: String,
    val PermisoId: String,
    val PermisoDescripcion: String,
    val Descripcion: String
)