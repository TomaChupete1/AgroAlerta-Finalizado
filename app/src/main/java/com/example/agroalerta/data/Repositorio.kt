package com.example.agroalerta.data

import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class Repositorio {

    private val db = FirebaseFirestore.getInstance()

    private fun <T : Any> escuchar(consulta: Query, clase: Class<T>): Flow<List<T>> = callbackFlow {
        val registro = consulta.addSnapshotListener { instantanea, _ ->
            if (instantanea != null) trySend(instantanea.toObjects(clase))
        }
        awaitClose { registro.remove() }
    }

    private fun porId(coleccion: String) = db.collection(coleccion).orderBy(FieldPath.documentId())

    val usuarios: Flow<List<Usuario>> = escuchar(db.collection("usuarios"), Usuario::class.java)
    val cuarteles: Flow<List<Cuartel>> = escuchar(porId("cuarteles"), Cuartel::class.java)
    val alertas: Flow<List<Alerta>> = escuchar(db.collection("alertas"), Alerta::class.java)
        .map { lista -> lista.sortedByDescending { it.orden } }
    val eventos: Flow<List<Evento>> = escuchar(
        db.collection("eventos").orderBy("orden", Query.Direction.DESCENDING), Evento::class.java
    )
    val sensores: Flow<List<Sensor>> = escuchar(porId("sensores"), Sensor::class.java)
    val actuadores: Flow<List<Actuador>> = escuchar(porId("actuadores"), Actuador::class.java)
    val lecturas: Flow<List<Lectura>> = escuchar(porId("lecturas"), Lectura::class.java)
    val reportes: Flow<List<Reporte>> = escuchar(
        db.collection("reportes").orderBy("orden", Query.Direction.DESCENDING), Reporte::class.java
    )

    suspend fun buscarUsuario(nombre: String): Usuario? =
        db.collection("usuarios").whereEqualTo("nombre", nombre).limit(1).get().await()
            .toObjects(Usuario::class.java).firstOrNull()

    suspend fun crearUsuario(usuario: Usuario) {
        db.collection("usuarios").add(usuario).await()
    }

    private fun registrarEvento(hora: String, descripcion: String) {
        db.collection("eventos").add(
            Evento(hora = hora, descripcion = descripcion, orden = System.currentTimeMillis())
        )
    }

    fun enviarReporte(cuartel: String, descripcion: String, severidad: String, autor: String, hora: String) {
        val ahora = System.currentTimeMillis()
        db.collection("reportes").add(
            Reporte(cuartel = cuartel, descripcion = descripcion, autor = autor, hora = hora, orden = ahora)
        )
        db.collection("alertas").add(
            Alerta(titulo = descripcion, cuartel = cuartel, severidad = severidad, hora = hora, orden = ahora)
        )
        registrarEvento(hora, "Reporte enviado por $autor en $cuartel")
    }

    fun revisarAlerta(alerta: Alerta, quien: String, hora: String) {
        db.collection("alertas").document(alerta.id)
            .update(mapOf("revisada" to true, "revisadaPor" to quien))
        registrarEvento(hora, "Alerta revisada por $quien: ${alerta.titulo}")
    }

    fun cambiarEstadoSensor(sensor: Sensor, estado: String, quien: String, hora: String) {
        db.collection("sensores").document(sensor.id).update("estado", estado)
        registrarEvento(hora, "$quien cambió ${sensor.nombre} a $estado")
    }

    fun cambiarActuador(actuador: Actuador, encendido: Boolean, quien: String, hora: String) {
        db.collection("actuadores").document(actuador.id).update("encendido", encendido)
        val accion = if (encendido) "activó" else "desactivó"
        registrarEvento(hora, "$quien $accion ${actuador.nombre}")
    }

    private suspend fun estaVacia(coleccion: String): Boolean =
        db.collection(coleccion).limit(1).get().await().isEmpty

    private fun guardar(coleccion: String, documentos: Map<String, Any>) {
        val lote = db.batch()
        documentos.forEach { (id, dato) -> lote.set(db.collection(coleccion).document(id), dato) }
        lote.commit()
    }

    suspend fun cargarDatosIniciales() {
        try {
            if (estaVacia("usuarios")) {
                val sal = nuevaSal()
                guardar(
                    "usuarios",
                    mapOf("admin" to Usuario(nombre = "admin", claveHash = hashClave("admin123", sal), sal = sal, rol = Roles.ADMIN))
                )
            }
            if (estaVacia("cuarteles")) {
                guardar(
                    "cuarteles",
                    mapOf(
                        "c1" to Cuartel(nombre = "Cuartel 1", temperatura = "14.2 °C", humedadSuelo = "38 %", humedadRelativa = "62 %", radiacion = "420 W/m²"),
                        "c2" to Cuartel(nombre = "Cuartel 2", temperatura = "2.1 °C", humedadSuelo = "41 %", humedadRelativa = "88 %", radiacion = "0 W/m²"),
                        "c3" to Cuartel(nombre = "Cuartel 3", temperatura = "13.8 °C", humedadSuelo = "35 %", humedadRelativa = "60 %", radiacion = "415 W/m²")
                    )
                )
            }
            if (estaVacia("alertas")) {
                guardar(
                    "alertas",
                    mapOf(
                        "a1" to Alerta(titulo = "Riesgo de helada", cuartel = "Cuartel 2", severidad = Severidad.CRITICA, hora = "05:42", orden = 3),
                        "a2" to Alerta(titulo = "Posible fuga en línea de riego", cuartel = "Cuartel 1", severidad = Severidad.ALTA, hora = "04:10", orden = 2),
                        "a3" to Alerta(titulo = "Nivel de estanque bajo", cuartel = "Estanque principal", severidad = Severidad.MEDIA, hora = "Ayer 22:30", orden = 1)
                    )
                )
            }
            if (estaVacia("sensores")) {
                guardar(
                    "sensores",
                    mapOf(
                        "s1" to Sensor(nombre = "Nivel de estanque", valor = "72 %"),
                        "s2" to Sensor(nombre = "Caudal", valor = "18 L/s"),
                        "s3" to Sensor(nombre = "Estación Cuartel 1", valor = "14.2 °C"),
                        "s4" to Sensor(nombre = "Estación Cuartel 2", valor = "2.1 °C"),
                        "s5" to Sensor(nombre = "Estación Cuartel 3", valor = "13.8 °C")
                    )
                )
            }
            if (estaVacia("actuadores")) {
                guardar(
                    "actuadores",
                    mapOf(
                        "t1" to Actuador(nombre = "Electroválvula 1", encendido = true),
                        "t2" to Actuador(nombre = "Electroválvula 2", encendido = false),
                        "t3" to Actuador(nombre = "Bomba de impulsión", encendido = true),
                        "t4" to Actuador(nombre = "Sistema anti-heladas", encendido = true)
                    )
                )
            }
            if (estaVacia("lecturas")) {
                val dia = listOf("09:00", "10:00", "11:00", "12:00", "13:00", "14:00")
                val noche = listOf("00:00", "01:00", "02:00", "03:00", "04:00", "05:00")
                val lecturas = linkedMapOf<String, Any>()
                var n = 1
                fun agregar(cuartel: String, horas: List<String>, temperaturas: List<Int>) {
                    temperaturas.forEachIndexed { i, t ->
                        lecturas["l%02d".format(n++)] = Lectura(cuartel = cuartel, hora = horas[i], temperatura = t)
                    }
                }
                agregar("Cuartel 1", dia, listOf(10, 11, 12, 13, 14, 14))
                agregar("Cuartel 2", noche, listOf(6, 5, 4, 3, 2, 2))
                agregar("Cuartel 3", dia, listOf(9, 10, 12, 13, 14, 14))
                guardar("lecturas", lecturas)
            }
            if (estaVacia("eventos")) {
                guardar(
                    "eventos",
                    mapOf(
                        "e1" to Evento(hora = "Ayer 22:30", descripcion = "Alerta: nivel de estanque bajo", orden = 1),
                        "e2" to Evento(hora = "03:00", descripcion = "Electroválvula 1 cerrada", orden = 2),
                        "e3" to Evento(hora = "04:10", descripcion = "Alerta: posible fuga (Cuartel 1)", orden = 3),
                        "e4" to Evento(hora = "05:42", descripcion = "Alerta: riesgo de helada (Cuartel 2)", orden = 4),
                        "e5" to Evento(hora = "05:45", descripcion = "Sistema anti-heladas activado (Cuartel 2)", orden = 5)
                    )
                )
            }
        } catch (e: Exception) {
        }
    }
}