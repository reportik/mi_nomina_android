package com.iteknia.minomina.models

data class EmployeeProfile(
    val nombreCompleto: String = "",
    val codigoEmpleado: String = "",
    val nombre: String = "",
    val primerApellido: String = "",
    val segundoApellido: String = "",
    val sexo: String = "",
    val fechaNacimiento: String = "",
    val nss: String = "",
    val tipoSanguineo: String = "",
    val estadoCivil: String = "",
    val rfc: String = "",
    val curp: String = "",
    val calle: String = "",
    val noExterior: String = "",
    val noInterior: String = "",
    val codigoPostal: String = "",
    val colonia: String = "",
    val ciudad: String = "",
    val estado: String = "",
    val pais: String = "",
    val telefonoCasa: String = "",
    val telefonoOficina: String = "",
    val extensionOficina: String = "",
    val telefonoCelular: String = "",
    val correoElectronico: String = "",
    val contactoEmergencia: String = "",
    val telefonoContacto: String = "",
    val relacionContacto: String = "",
    val fechaIngreso: String = "",
    val puesto: String = "",
    val departamento: String = "",
    val cedi: String = "",
    val tipoEmpleado: String = "",
    val turno: String = "",
    val comentarios: String = ""
)

data class ProfileChange(
    val campo: String,
    val label: String,
    val anterior: String,
    val nuevo: String
)
