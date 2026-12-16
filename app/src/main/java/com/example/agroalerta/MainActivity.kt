package com.example.agroalerta

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.agroalerta.ui.PantallaLogin
import com.example.agroalerta.ui.PantallaPrincipal
import com.example.agroalerta.ui.PantallaRegistro
import com.example.agroalerta.ui.TemaAgro

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaAgro {
                AgroAlertaApp()
            }
        }
    }
}

@Composable
fun AgroAlertaApp(vm: AgroViewModel = viewModel()) {
    val usuario = vm.usuarioActual
    var viendoRegistro by remember { mutableStateOf(false) }

    BackHandler(enabled = usuario == null && viendoRegistro) {
        vm.limpiarMensaje()
        viendoRegistro = false
    }

    if (usuario != null) {
        PantallaPrincipal(vm, usuario)
    } else if (viendoRegistro) {
        PantallaRegistro(
            mensaje = vm.mensaje,
            onRegistrar = { nombre, clave, rol, telefono ->
                vm.registrar(nombre, clave, rol, telefono) { viendoRegistro = false }
            },
            onVolver = {
                vm.limpiarMensaje()
                viendoRegistro = false
            }
        )
    } else {
        PantallaLogin(
            mensaje = vm.mensaje,
            onIngresar = { nombre, clave -> vm.ingresar(nombre, clave) },
            onIrARegistro = {
                vm.limpiarMensaje()
                viendoRegistro = true
            }
        )
    }
}