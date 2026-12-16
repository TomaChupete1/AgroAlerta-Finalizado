package com.example.agroalerta

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agroalerta.data.Actuador
import com.example.agroalerta.data.Alerta
import com.example.agroalerta.data.Repositorio
import com.example.agroalerta.data.Roles
import com.example.agroalerta.data.Sensor
import com.example.agroalerta.data.Usuario
import com.example.agroalerta.data.hashClave
import com.example.agroalerta.data.nuevaSal
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AgroViewModel : ViewModel() {

    private val repo = Repositorio()

    var usuarioActual by mutableStateOf<Usuario?>(null)
        private set
    var mensaje by mutableStateOf("")
        private set

    val usuarios = repo.usuarios
    val cuarteles = repo.cuarteles
    val alertas = repo.alertas
    val eventos = repo.eventos
    val sensores = repo.sensores
    val actuadores = repo.actuadores
    val lecturas = repo.lecturas
    val reportes = repo.reportes

    private val carga = viewModelScope.launch { repo.cargarDatosIniciales() }

    fun registrar(nombre: String, clave: String, rol: String, telefono: String, onExito: () -> Unit) {
        viewModelScope.launch {
            carga.join()
            val n = nombre.trim()
            val t = telefono.trim()
            try {
                when {
                    n.isEmpty() || clave.isEmpty() || t.isEmpty() -> mensaje = "Completa todos los campos"
                    clave.length < 4 -> mensaje = "La contraseña debe tener al menos 4 caracteres"
                    rol !in Roles.paraRegistro -> mensaje = "Rol no permitido"
                    repo.buscarUsuario(n) != null -> mensaje = "Ese nombre de usuario ya existe"
                    else -> {
                        val sal = nuevaSal()
                        repo.crearUsuario(Usuario(nombre = n, claveHash = hashClave(clave, sal), sal = sal, rol = rol, telefono = t))
                        mensaje = "Cuenta creada. Ya puedes ingresar."
                        onExito()
                    }
                }
            } catch (e: Exception) {
                mensaje = "No se pudo conectar con la base de datos"
            }
        }
    }

    fun ingresar(nombre: String, clave: String) {
        viewModelScope.launch {
            carga.join()
            try {
                val usuario = repo.buscarUsuario(nombre.trim())
                if (usuario != null && usuario.claveHash == hashClave(clave, usuario.sal)) {
                    usuarioActual = usuario
                    mensaje = ""
                } else {
                    mensaje = "Usuario o contraseña incorrectos"
                }
            } catch (e: Exception) {
                mensaje = "No se pudo conectar con la base de datos"
            }
        }
    }

    fun cerrarSesion() {
        usuarioActual = null
        mensaje = ""
    }

    fun limpiarMensaje() {
        mensaje = ""
    }

    private fun horaActual(): String =
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    // Técnico, Supervisor y Admin: envían reportes en terreno
    fun enviarReporte(cuartel: String, descripcion: String, severidad: String) {
        val usuario = usuarioActual ?: return
        if (usuario.rol != Roles.TECNICO && usuario.rol != Roles.SUPERVISOR && usuario.rol != Roles.ADMIN) return
        repo.enviarReporte(cuartel.trim(), descripcion.trim(), severidad, usuario.nombre, horaActual())
    }

    fun marcarRevisada(alerta: Alerta) {
        val usuario = usuarioActual ?: return
        if (usuario.rol != Roles.SUPERVISOR && usuario.rol != Roles.ADMIN) return
        repo.revisarAlerta(alerta, usuario.nombre, horaActual())
    }

    fun cambiarEstadoSensor(sensor: Sensor, estado: String) {
        val usuario = usuarioActual ?: return
        if (usuario.rol != Roles.TECNICO && usuario.rol != Roles.ADMIN) return
        repo.cambiarEstadoSensor(sensor, estado, usuario.nombre, horaActual())
    }

    fun cambiarActuador(actuador: Actuador, encendido: Boolean) {
        val usuario = usuarioActual ?: return
        if (usuario.rol != Roles.SUPERVISOR && usuario.rol != Roles.ADMIN) return
        repo.cambiarActuador(actuador, encendido, usuario.nombre, horaActual())
    }
}