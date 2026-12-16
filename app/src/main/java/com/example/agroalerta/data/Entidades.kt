package com.example.agroalerta.data

import com.google.firebase.firestore.DocumentId

object Roles {
    const val ADMIN = "Admin"
    const val SUPERVISOR = "Supervisor"
    const val TECNICO = "Técnico"
    const val GERENCIA = "Gerencia"

    val paraRegistro = listOf(SUPERVISOR, TECNICO, GERENCIA)
}

data class Usuario(
    @DocumentId val id: String = "",
    val nombre: String = "",
    val claveHash: String = "",
    val sal: String = "",
    val rol: String = "",
    val telefono: String = ""
)

data class Cuartel(
    @DocumentId val id: String = "",
    val nombre: String = "",
    val temperatura: String = "",
    val humedadSuelo: String = "",
    val humedadRelativa: String = "",
    val radiacion: String = ""
)

data class Alerta(
    @DocumentId val id: String = "",
    val titulo: String = "",
    val cuartel: String = "",
    val severidad: String = "",
    val hora: String = "",
    val revisada: Boolean = false,
    val revisadaPor: String = "",
    val orden: Long = 0
)

object Severidad {
    const val MEDIA = "MEDIA"
    const val ALTA = "ALTA"
    const val CRITICA = "CRÍTICA"

    val todas = listOf(MEDIA, ALTA, CRITICA)
}

data class Evento(
    @DocumentId val id: String = "",
    val hora: String = "",
    val descripcion: String = "",
    val orden: Long = 0
)

object Estados {
    const val OK = "OK"
    const val MANTENCION = "En mantención"
    const val ERROR = "Error"

    val todos = listOf(OK, MANTENCION, ERROR)
}

data class Sensor(
    @DocumentId val id: String = "",
    val nombre: String = "",
    val valor: String = "",
    val estado: String = Estados.OK
)

data class Actuador(
    @DocumentId val id: String = "",
    val nombre: String = "",
    val encendido: Boolean = false
)

data class Lectura(
    @DocumentId val id: String = "",
    val cuartel: String = "",
    val hora: String = "",
    val temperatura: Int = 0
)

data class Reporte(
    @DocumentId val id: String = "",
    val cuartel: String = "",
    val descripcion: String = "",
    val autor: String = "",
    val hora: String = "",
    val orden: Long = 0
)