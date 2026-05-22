package com.iteknia.minomina.models

data class LeaveOfAbsence(
    val Folio: String,
    val TipoPermiso: String,
    val FechaInicio: String,
    val FechaFin: String,
    val Motivo: String,
    val Estatus: String,
    /** Captura RH; visible al empleado solo si estatus APROBADO o RECHAZADO. */
    val NotaRH: String = "",
    val Duracion: Int = 0
)
