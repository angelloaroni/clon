package com.example.epsprograma

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class Ventana1 : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val N_predio = intent.getIntExtra("N_predio", 0)

            val tiposPredio = listOf(
                ItemChecklist(1, "Casa"),
                ItemChecklist(2, "Departamento"),
                ItemChecklist(3, "Local Comercial"),
                ItemChecklist(4, "Otro")
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(25.dp)
            ) {

                Text(
                    text = "Condición del predio",
                    fontSize = 24.sp
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    Text(
                        text = "Tipo de predio",
                        fontSize = 20.sp
                    )

                    Checklist("tipo de predio", tiposPredio)
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    Text(
                        text = "Predio habitado",
                        fontSize = 20.sp
                    )

                    ValorTrueOFalse()
                }

                Column() {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Actividad en cualquier piso",
                            fontSize = 20.sp
                        )

                        EscribirParametro()
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Evidencia del predio",
                            fontSize = 20.sp
                        )

                        UtilizarCamara("Evidencia_predio${N_predio}")
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                    Text(
                        text = "Datos de medidor de energía:",
                        fontSize = 20.sp
                    )

                    Column() {
                        Text("Número", fontSize = 20.sp)
                        EscribirParametro()
                    }

                    Column() {
                        Text("Lectura actual", fontSize = 20.sp)
                        EscribirParametro()
                    }
                    Text("Evidencia del medidor")
                    UtilizarCamara("Evidencia_medidor${N_predio}")
                }
            }
        }
    }
}