package com.example.gastoos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.gastoos.ui.theme.GastoosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Habilitar diseño de pantalla completa (edge-to-edge)
        enableEdgeToEdge()
        setContent {
            GastoosTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Cargar la pantalla principal de Gastoos
                    GastoosScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// Modelo de datos simple para representar un gasto
data class Gasto(
    val descripcion: String,
    val monto: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GastoosScreen(modifier: Modifier = Modifier) {
    // Variables de estado para los campos de texto
    var descripcionInput by remember { mutableStateOf("") }
    var montoInput by remember { mutableStateOf("") }

    // Lista dinámica para almacenar los gastos registrados
    val listaGastos = remember { mutableStateListOf<Gasto>() }

    // Calcular el monto total de los gastos
    val totalGastos = listaGastos.sumOf { it.monto }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gastoos - Control de Gastos") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tarjeta que muestra el total acumulado
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = "Gasto Total", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "$ $totalGastos",
                        style = MaterialTheme.typography.headlineLarge
                    )
                }
            }

            // Campo para escribir la descripción del gasto
            OutlinedTextField(
                value = descripcionInput,
                onValueChange = { descripcionInput = it },
                label = { Text("Descripción del gasto (ej. Almuerzo)") },
                modifier = Modifier.fillMaxWidth()
            )

            // Campo para escribir el monto numérico del gasto
            OutlinedTextField(
                value = montoInput,
                onValueChange = { montoInput = it },
                label = { Text("Monto (ej. 45.50)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Botón para agregar el gasto a la lista
            Button(
                onClick = {
                    if (descripcionInput.isNotBlank() && montoInput.isNotBlank()) {
                        val montoDouble = montoInput.toDoubleOrNull() ?: 0.0
                        listaGastos.add(Gasto(descripcionInput, montoDouble))
                        // Limpiar campos después de guardar
                        descripcionInput = ""
                        montoInput = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar Gasto")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Historial de Gastos", style = MaterialTheme.typography.titleMedium)

            // Lista deslizable para mostrar todos los gastos agregados
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listaGastos) { gasto ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = gasto.descripcion)
                            Text(text = "$ ${gasto.monto}")
                        }
                    }
                }
            }
        }
    }
}