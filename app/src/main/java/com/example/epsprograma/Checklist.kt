package com.example.epsprograma

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AzulOscuro = Color(0xFF0D3B66)
private val AzulMedio  = Color(0xFF1A6BAA)

data class ItemChecklist(
    val id: Int,
    val nombre: String
)

@Composable
fun Checklist(
    titulo: String,
    items: List<ItemChecklist>
) {

    var expandido by remember { mutableStateOf(false) }
    var seleccionado by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
    ) {

        Button(
            onClick = { expandido = !expandido },
            shape = RoundedCornerShape(8.dp), // menos curvo
            colors = ButtonDefaults.buttonColors(
                containerColor = if (expandido) AzulOscuro else AzulMedio,
                contentColor = Color.White
            )
        ) {
            Text(titulo)
        }

        if (expandido) {

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(10.dp)
            ) {

                items.forEach { item ->

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        RadioButton(
                            selected = seleccionado == item.id,
                            onClick = { seleccionado = item.id },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = AzulMedio,
                                unselectedColor = Color(0xFF90A4AE)
                            )
                        )

                        if (item.id == seleccionado && item.nombre == "Otro") {
                            Column {
                                Text(text = "Ingresar otro:", fontSize = 20.sp)
                                EscribirParametro()
                            }
                        }

                        Text(item.nombre)
                    }
                }
            }
        }
    }
}