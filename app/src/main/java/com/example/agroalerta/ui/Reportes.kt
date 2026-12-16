package com.example.agroalerta.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.agroalerta.AgroViewModel
import com.example.agroalerta.data.Roles
import com.example.agroalerta.data.Severidad

@Composable
fun PantallaReporte(vm: AgroViewModel, rol: String) {
    var viendoLista by remember { mutableStateOf(false) }
    BackHandler(enabled = viendoLista) { viendoLista = false }

    if (viendoLista) {
        ListaReportes(vm, onVolver = { viendoLista = false })
    } else {
        FormularioReporte(
            vm,
            puedeVerLista = rol == Roles.SUPERVISOR || rol == Roles.ADMIN,
            onVerReportes = { viendoLista = true }
        )
    }
}

@Composable
fun FormularioReporte(vm: AgroViewModel, puedeVerLista: Boolean, onVerReportes: () -> Unit) {
    val cuarteles by vm.cuarteles.collectAsState(initial = emptyList())
    var cuartel by remember { mutableStateOf("") }
    var severidad by remember { mutableStateOf(Severidad.MEDIA) }
    var descripcion by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (puedeVerLista) {
            OutlinedButton(onClick = onVerReportes, modifier = Modifier.fillMaxWidth()) {
                Text("Ver reportes")
            }
        }

        Titulo("Reporte en terreno")

        Text("Cuartel:")
        cuarteles.forEach { c ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = cuartel == c.nombre, onClick = { cuartel = c.nombre })
                Text(c.nombre)
            }
        }

        Text("Severidad de la alerta:")
        Severidad.todas.forEach { opcion ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = severidad == opcion, onClick = { severidad = opcion })
                Text(opcion)
            }
        }

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                if (cuartel.isBlank() || descripcion.isBlank()) {
                    mensaje = "Completa todos los campos"
                } else {
                    vm.enviarReporte(cuartel, descripcion, severidad)
                    mensaje = "Reporte enviado y alerta creada"
                    cuartel = ""
                    severidad = Severidad.MEDIA
                    descripcion = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enviar reporte")
        }

        if (mensaje.isNotEmpty()) Text(mensaje)
    }
}

@Composable
fun ListaReportes(vm: AgroViewModel, onVolver: () -> Unit) {
    val reportes by vm.reportes.collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { OutlinedButton(onClick = onVolver) { Text("← Volver") } }
        item { Titulo("Reportes enviados: ${reportes.size}") }
        if (reportes.isEmpty()) {
            item { Text("Todavía no hay reportes") }
        }
        items(reportes) { r ->
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(r.cuartel, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(r.hora, style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(r.descripcion)
                    Spacer(Modifier.height(4.dp))
                    Text("Enviado por ${r.autor}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}