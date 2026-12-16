package com.example.agroalerta.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.agroalerta.AgroViewModel
import com.example.agroalerta.data.Cuartel
import com.example.agroalerta.data.Lectura

@Composable
fun PantallaDetalleCuartel(vm: AgroViewModel, cuartel: Cuartel, onVolver: () -> Unit) {
    val alertas by vm.alertas.collectAsState(initial = emptyList())
    val lecturas by vm.lecturas.collectAsState(initial = emptyList())
    val sensores by vm.sensores.collectAsState(initial = emptyList())

    val alertasDelCuartel = alertas.filter { it.cuartel == cuartel.nombre }
    val lecturasDelCuartel = lecturas.filter { it.cuartel == cuartel.nombre }
    val estacion = sensores.firstOrNull { it.nombre == "Estación ${cuartel.nombre}" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { OutlinedButton(onClick = onVolver) { Text("← Volver") } }
        item { Titulo(cuartel.nombre) }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DatoGrande("Temperatura", cuartel.temperatura, Modifier.weight(1f))
                DatoGrande("Humedad de suelo", cuartel.humedadSuelo, Modifier.weight(1f))
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DatoGrande("Humedad relativa", cuartel.humedadRelativa, Modifier.weight(1f))
                DatoGrande("Radiación solar", cuartel.radiacion, Modifier.weight(1f))
            }
        }
        item {
            val estadoEstacion = estacion?.estado ?: "sin datos"
            Text(
                "Estado de la estación: $estadoEstacion",
                fontWeight = FontWeight.Bold,
                color = colorEstado(estadoEstacion)
            )
        }

        item { Titulo("Temperatura de las últimas lecturas (°C)") }
        item { GraficoBarras(lecturasDelCuartel) }

        item { Titulo("Alertas de este cuartel") }
        if (alertasDelCuartel.isEmpty()) {
            item { Text("Sin alertas") }
        }
        items(alertasDelCuartel) { alerta -> TarjetaAlerta(alerta) }
    }
}

@Composable
fun GraficoBarras(lecturas: List<Lectura>) {
    val maximo = (lecturas.maxOfOrNull { it.temperatura } ?: 1).coerceAtLeast(1)

    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            lecturas.forEach { lectura ->
                val alto = (100 * lectura.temperatura / maximo).coerceAtLeast(2)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${lectura.temperatura}", style = MaterialTheme.typography.labelSmall)
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(alto.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(lectura.hora, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}