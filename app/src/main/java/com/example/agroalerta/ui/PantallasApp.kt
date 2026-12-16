package com.example.agroalerta.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.agroalerta.AgroViewModel
import com.example.agroalerta.data.Alerta
import com.example.agroalerta.data.Cuartel
import com.example.agroalerta.data.Roles
import com.example.agroalerta.data.Usuario

data class Pestana(val titulo: String, val icono: ImageVector)

fun pestanasDelRol(rol: String): List<Pestana> {
    val inicio = Pestana("Inicio", Icons.Default.Home)
    val alertas = Pestana("Alertas", Icons.Default.Notifications)
    val historial = Pestana("Historial", Icons.Default.DateRange)
    val reporte = Pestana("Reporte", Icons.Default.Edit)
    val usuarios = Pestana("Usuarios", Icons.Default.AccountCircle)
    val perfil = Pestana("Perfil", Icons.Default.Person)

    return when (rol) {
        Roles.ADMIN -> listOf(inicio, alertas, historial, reporte, usuarios, perfil)
        Roles.SUPERVISOR -> listOf(inicio, alertas, historial, reporte, perfil)
        Roles.GERENCIA -> listOf(inicio, historial, perfil)
        else -> listOf(inicio, reporte, perfil)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(vm: AgroViewModel, usuario: Usuario) {
    val pestanas = pestanasDelRol(usuario.rol)
    var indice by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(pestanas[indice].titulo, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                pestanas.forEachIndexed { i, pestana ->
                    NavigationBarItem(
                        selected = indice == i,
                        onClick = { indice = i },
                        icon = { Icon(pestana.icono, contentDescription = null) },
                        label = { Text(pestana.titulo) }
                    )
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            when (pestanas[indice].titulo) {
                "Inicio" -> PantallaInicio(vm, usuario)
                "Alertas" -> PantallaAlertas(vm)
                "Historial" -> PantallaHistorial(vm)
                "Reporte" -> PantallaReporte(vm, usuario.rol)
                "Usuarios" -> PantallaUsuarios(vm)
                "Perfil" -> PantallaPerfil(usuario, onCerrarSesion = { vm.cerrarSesion() })
            }
        }
    }
}

@Composable
fun PantallaInicio(vm: AgroViewModel, usuario: Usuario) {
    var elegido by remember { mutableStateOf<Cuartel?>(null) }
    BackHandler(enabled = elegido != null) { elegido = null }

    val cuartel = elegido
    if (cuartel != null) {
        PantallaDetalleCuartel(vm, cuartel, onVolver = { elegido = null })
    } else {
        ListaInicio(vm, usuario, onElegir = { elegido = it })
    }
}

@Composable
fun ListaInicio(vm: AgroViewModel, usuario: Usuario, onElegir: (Cuartel) -> Unit) {
    val rol = usuario.rol
    val cuarteles by vm.cuarteles.collectAsState(initial = emptyList())
    val alertas by vm.alertas.collectAsState(initial = emptyList())
    val sensores by vm.sensores.collectAsState(initial = emptyList())
    val actuadores by vm.actuadores.collectAsState(initial = emptyList())
    val reportes by vm.reportes.collectAsState(initial = emptyList())
    val usuarios by vm.usuarios.collectAsState(initial = emptyList())

    val tecnico = usuarios.firstOrNull { it.rol == Roles.TECNICO && it.telefono.isNotBlank() }

    val veEquipos = rol != Roles.GERENCIA
    val veResumen = rol == Roles.GERENCIA || rol == Roles.ADMIN
    val controlaActuadores = rol == Roles.SUPERVISOR || rol == Roles.ADMIN
    val cambiaEstados = rol == Roles.TECNICO || rol == Roles.ADMIN

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    "Datos desde la base de datos externa (Firebase Firestore)",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (rol != Roles.TECNICO) {
            item { TarjetaAvisos(alertas, tecnico) }
        }

        if (veResumen) {
            item { ResumenPredio(cuarteles, alertas, sensores, actuadores, reportes) }
        }

        if (veEquipos) {
            item { Titulo("Sensores") }
            items(sensores) { sensor ->
                FilaSensor(
                    sensor,
                    puedeCambiar = cambiaEstados,
                    onCambiar = { estado -> vm.cambiarEstadoSensor(sensor, estado) }
                )
            }
        }

        item { Titulo("Cuarteles") }
        items(cuarteles) { cuartel -> TarjetaCuartel(cuartel, onClick = { onElegir(cuartel) }) }

        if (veEquipos) {
            item { Titulo("Actuadores") }
            item {
                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        actuadores.forEach { actuador ->
                            FilaActuador(
                                actuador,
                                puedeControlar = controlaActuadores,
                                onCambiar = { encendido -> vm.cambiarActuador(actuador, encendido) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Titulo(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
fun DatoGrande(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    OutlinedCard(modifier = modifier) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(etiqueta, style = MaterialTheme.typography.bodySmall)
            Text(valor, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun TarjetaCuartel(c: Cuartel, onClick: () -> Unit) {
    OutlinedCard(modifier = Modifier
        .fillMaxWidth()
        .clickable { onClick() }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(c.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text("Temperatura: ${c.temperatura}")
            }
            Text("Ver detalle >", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PantallaAlertas(vm: AgroViewModel) {
    val alertas by vm.alertas.collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(alertas) { alerta -> TarjetaAlerta(alerta, onRevisar = { vm.marcarRevisada(alerta) }) }
    }
}

@Composable
fun TarjetaAlerta(a: Alerta, onRevisar: (() -> Unit)? = null) {
    val critica = !a.revisada && a.severidad == "CRÍTICA"
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (critica) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("[${a.severidad}]", fontWeight = FontWeight.Bold, color = colorSeveridad(a.severidad))
                Text(a.hora, style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(4.dp))
            Text(a.titulo, style = MaterialTheme.typography.titleSmall)
            Text("Origen: ${a.cuartel}", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            if (a.revisada) {
                Text("Revisada por ${a.revisadaPor}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            } else if (onRevisar != null) {
                OutlinedButton(onClick = onRevisar) { Text("Marcar como revisada") }
            } else {
                Text("Pendiente de revisión", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PantallaHistorial(vm: AgroViewModel) {
    val eventos by vm.eventos.collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(eventos) { e ->
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp)) {
                    Text(e.hora, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(0.3f))
                    Text(e.descripcion, modifier = Modifier.weight(0.7f))
                }
            }
        }
    }
}

@Composable
fun PantallaUsuarios(vm: AgroViewModel) {
    val usuarios by vm.usuarios.collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { Titulo("Usuarios registrados: ${usuarios.size}") }
        items(usuarios) { u ->
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(u.nombre, fontWeight = FontWeight.Bold)
                    Text("Rol: ${u.rol}")
                }
            }
        }
    }
}

@Composable
fun PantallaPerfil(usuario: Usuario, onCerrarSesion: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Usuario: ${usuario.nombre}")
                Text("Rol: ${usuario.rol}")
            }
        }
        Button(onClick = onCerrarSesion, modifier = Modifier.fillMaxWidth()) {
            Text("Cerrar sesión")
        }
    }
}