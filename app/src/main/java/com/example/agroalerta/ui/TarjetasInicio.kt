package com.example.agroalerta.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.agroalerta.data.Actuador
import com.example.agroalerta.data.Alerta
import com.example.agroalerta.data.Cuartel
import com.example.agroalerta.data.Estados
import com.example.agroalerta.data.Reporte
import com.example.agroalerta.data.Sensor
import com.example.agroalerta.data.Usuario

@Composable
fun TarjetaAvisos(alertas: List<Alerta>, tecnico: Usuario?) {
    val context = LocalContext.current
    val pendiente = alertas.firstOrNull { !it.revisada }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (pendiente == null) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (pendiente == null) {
                Text("Sin alertas pendientes", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            } else {
                val texto = "ALERTA ${pendiente.severidad}: ${pendiente.titulo} (${pendiente.cuartel})"
                Text(texto, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                Spacer(Modifier.height(8.dp))
                if (tecnico == null) {
                    Text("No hay un técnico registrado con teléfono", color = MaterialTheme.colorScheme.onTertiaryContainer)
                } else {
                    Text("Avisar al técnico: ${tecnico.nombre}", color = MaterialTheme.colorScheme.onTertiaryContainer)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { enviarMensaje(context, tecnico.telefono, texto) }) { Text("Enviar mensaje") }
                        OutlinedButton(onClick = { llamar(context, tecnico.telefono) }) { Text("Llamar") }
                    }
                }
            }
        }
    }
}

private fun enviarMensaje(context: Context, numero: String, texto: String) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$numero"))
    intent.putExtra("sms_body", texto)
    abrir(context, intent)
}

private fun llamar(context: Context, numero: String) {
    abrir(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$numero")))
}

private fun abrir(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "No hay una app disponible para esto", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun ResumenPredio(
    cuarteles: List<Cuartel>,
    alertas: List<Alerta>,
    sensores: List<Sensor>,
    actuadores: List<Actuador>,
    reportes: List<Reporte>
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Titulo("Resumen del predio")
            Text("Cuarteles: ${cuarteles.size}")
            Text("Alertas sin revisar: ${alertas.count { !it.revisada }}")
            Text("Sensores con problemas: ${sensores.count { it.estado != Estados.OK }} de ${sensores.size}")
            Text("Actuadores encendidos: ${actuadores.count { it.encendido }} de ${actuadores.size}")
            Text("Reportes enviados: ${reportes.size}")
        }
    }
}

@Composable
fun FilaSensor(s: Sensor, puedeCambiar: Boolean, onCambiar: (String) -> Unit) {
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(s.nombre, fontWeight = FontWeight.Bold)
                Text(s.valor)
            }
            Text(
                "Estado: ${s.estado}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = colorEstado(s.estado)
            )
            if (puedeCambiar) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Estados.todos.forEach { estado ->
                        val modificador = Modifier.weight(1f)
                        val margen = PaddingValues(4.dp)
                        if (s.estado == estado) {
                            Button(onClick = { onCambiar(estado) }, modifier = modificador, contentPadding = margen) {
                                Text(estado, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        } else {
                            OutlinedButton(onClick = { onCambiar(estado) }, modifier = modificador, contentPadding = margen) {
                                Text(estado, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FilaActuador(a: Actuador, puedeControlar: Boolean, onCambiar: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(a.nombre)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (a.encendido) "Encendido" else "Apagado",
                fontWeight = FontWeight.Bold,
                color = if (a.encendido) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            )
            if (puedeControlar) {
                Spacer(Modifier.width(8.dp))
                Switch(checked = a.encendido, onCheckedChange = onCambiar)
            }
        }
    }
}