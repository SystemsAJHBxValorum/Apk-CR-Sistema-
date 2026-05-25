package com.example.ui.screens

import android.speech.RecognizerIntent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Order
import com.example.ui.BusinessViewModel
import com.example.ui.VoiceProcessResult
import com.example.ui.components.NeuralBackground
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelCookScreen(
    viewModel: BusinessViewModel,
    onLogout: () -> Unit
) {
    val incomingOrders by viewModel.dao.getOrdersByStatusFlow("PENDING").collectAsState(initial = emptyList())
    val completedOrders by viewModel.dao.getOrdersByStatusFlow("COMPLETED").collectAsState(initial = emptyList())
    val productsList by viewModel.products.collectAsState()

    var showVoiceDialog by remember { mutableStateOf(false) }
    var voiceInputText by remember { mutableStateOf("") }
    var voiceResultSummary by remember { mutableStateOf<String?>(null) }
    var voiceResultError by remember { mutableStateOf<String?>(null) }

    var selectedOrderForCancel by remember { mutableStateOf<Order?>(null) }
    var cancelReasonText by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(GhostWhite)) {
        NeuralBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 44.dp) // Leave spot for footer
        ) {
            // Header Top Bar
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "MONITOR DE COCINA & BARRA",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = BaseAzure)
                        )
                        // Live CR clock
                        val crTime by viewModel.costaRicaTime.collectAsState()
                        Text(
                            text = "CR: $crTime",
                            color = CosmicIris,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onLogout, modifier = Modifier.testTag("cook_logout_btn")) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Salir", tint = CrimsonRed)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )

            // CORE CONTENT: Split into list and Voice controls
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(16.dp)
            ) {
                // Left Column: Active Kitchen Orders List (60% width)
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(0.55f)
                ) {
                    Text(
                        text = "Comandas Recibidas (En tiempo real) - Total: ${incomingOrders.size}",
                        fontWeight = FontWeight.Bold,
                        color = DeepSlate,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    if (incomingOrders.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Info, contentDescription = "Vacio", tint = Color.LightGray, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No hay pedidos pendientes en cola.", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(incomingOrders) { order ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .background(LightAzure, RoundedCornerShape(6.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.ShoppingCart, contentDescription = "Pedido", tint = BaseAzure, modifier = Modifier.size(16.dp))
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = order.tableNumber,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DeepSlate,
                                                    fontSize = 14.sp
                                                )
                                            }
                                            Badge(containerColor = WarningAmber, contentColor = Color.White) {
                                                Text("PREPARANDO", fontSize = 9.sp, modifier = Modifier.padding(3.dp))
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        // Items List Summary
                                        Text(
                                            text = order.itemsSummary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = DeepSlate
                                        )

                                        Spacer(modifier = Modifier.height(14.dp))

                                        // Action buttons (Deliver vs Cancel report)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // Cancel with justification trigger
                                            OutlinedButton(
                                                onClick = { selectedOrderForCancel = order },
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonRed),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f).height(36.dp).testTag("cancel_order_${order.id}")
                                            ) {
                                                Text("Reportar Petición", fontSize = 10.sp)
                                            }

                                            // Finalize sale sum ledger
                                            Button(
                                                onClick = { viewModel.completeOrder(order) },
                                                colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f).height(36.dp).testTag("complete_order_${order.id}")
                                            ) {
                                                Text("Platillo Entregado", fontSize = 10.sp, color = Color.White)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Right Column: Speed List & Voice Innovation Panel (40% width)
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(0.45f)
                ) {
                    // Title
                    Text(
                        "Panel de Acciones Rápidas",
                        fontWeight = FontWeight.Bold,
                        color = DeepSlate,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // WAITER CONCISE SPEED TABLE (Comandas Rápidas de Camareros)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.42f)
                            .padding(bottom = 14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "📋 COMANDAS RÁPIDAS (Lectura Agil)",
                                fontWeight = FontWeight.Bold,
                                color = CosmicIris,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                if (incomingOrders.isEmpty()) {
                                    Text("Ningún elemento registrado.", color = Color.Gray, fontSize = 10.sp)
                                } else {
                                    incomingOrders.forEach { ord ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(ord.tableNumber, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                            Text(
                                                ord.itemsSummary.take(20) + "...",
                                                fontSize = 10.sp,
                                                color = Color.DarkGray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // VOICE INNOVATION INTERACTION BOARD
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.58f),
                        colors = CardDefaults.cardColors(containerColor = LightAzure),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "COMANDO POR VOZ AVANZADO",
                                fontWeight = FontWeight.Bold,
                                color = BaseAzure,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Navega con comandos de voz del menú. Di números o nombres y se crearán automáticamente.",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Large Speak Button
                            Button(
                                onClick = {
                                    voiceInputText = ""
                                    voiceResultSummary = null
                                    voiceResultError = null
                                    showVoiceDialog = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .height(64.dp)
                                    .testTag("big_speak_mic_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = BaseAzure),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Default.Call, contentDescription = "Mic", tint = Color.White, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("HABLAR", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                            }
                        }
                    }
                }
            }

            // Legal footer at bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "©All rights reserved to Future Group CR",
                    color = Color.LightGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Voice Command Input with Emulator simulation panel
        if (showVoiceDialog) {
            AlertDialog(
                onDismissRequest = { showVoiceDialog = false },
                title = { Text("Asistente Cocina Activo 🎙️") },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Por favor habla libremente o selecciona un atajo predeterminado de simulación:",
                            fontSize = 11.sp,
                            color = Color.DarkGray
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Predetermined spoken instructions shortcuts!
                        Text("Acciones Rápidas de Voz (Simulación):", fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    voiceInputText = "1 de número 11 en mesa 3"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CosmicIris),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("1 de #11 (Chifrijo) Mesa 3", fontSize = 9.sp, color = Color.White)
                            }
                            Button(
                                onClick = {
                                    voiceInputText = "2 de número 1 en barra"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CosmicIris),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("2 de #1 (Coca Original) Barra", fontSize = 9.sp, color = Color.White)
                            }
                            Button(
                                onClick = {
                                    voiceInputText = "1 Imperial Fría 350ml en mesa 5"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CosmicIris),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("1 Imperial Mesa 5", fontSize = 9.sp, color = Color.White)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Physical custom transcript typist
                        OutlinedTextField(
                            value = voiceInputText,
                            onValueChange = { voiceInputText = it },
                            label = { Text("Texto procesado por micrófono") },
                            placeholder = { Text("Ej: 2 de número 12 en mesa 4") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_text_transcription_input")
                        )

                        // Action outcome responses
                        voiceResultSummary?.let { summary ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(colors = CardDefaults.cardColors(containerColor = LightAzure)) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Check, contentDescription = "Done", tint = MintGreen)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Interpretado correctamente: $summary", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DeepSlate)
                                }
                            }
                        }

                        voiceResultError?.let { err ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))) {
                                Row(modifier = Modifier.padding(10.dp)) {
                                    Icon(Icons.Default.Warning, contentDescription = "Err", tint = CrimsonRed)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Reintentar: $err", fontSize = 11.sp, color = CrimsonRed, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (voiceInputText.isEmpty()) {
                                voiceResultError = "Escribe o pulsa un atajo de voz primero."
                            } else {
                                // Processing the Voice command using our highly intelligent engine!
                                val outcome = viewModel.processVoiceTranscription(voiceInputText)
                                when (outcome) {
                                    is VoiceProcessResult.Success -> {
                                        voiceResultSummary = "${outcome.summary} -> Enviado a la (${outcome.tableNumber})"
                                        voiceResultError = null
                                        voiceInputText = "" // Clear input but DO NOT close the dialog to accommodate successive speak taps!
                                    }
                                    is VoiceProcessResult.Failure -> {
                                        voiceResultError = outcome.reason
                                        voiceResultSummary = null
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BaseAzure),
                        modifier = Modifier.testTag("submit_voice_command_btn")
                    ) {
                        Text("Procesar Comando", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showVoiceDialog = false }) {
                        Text("Finalizar")
                    }
                }
            )
        }

        // Cancellation justify Dialog
        selectedOrderForCancel?.let { order ->
            AlertDialog(
                onDismissRequest = { selectedOrderForCancel = null },
                title = { Text("Justificar Cancelación", color = CrimsonRed) },
                text = {
                    Column {
                        Text("Para reportar la cancelación de esta petición de cocina, especifique obligatoriamente el motivo:", fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = cancelReasonText,
                            onValueChange = { cancelReasonText = it },
                            label = { Text("Motivo (ej: Cliente se fue, Pelea, Error de mesa)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cancel_reason_input")
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (cancelReasonText.trim().isNotEmpty()) {
                                viewModel.cancelOrder(order, cancelReasonText)
                                cancelReasonText = ""
                                selectedOrderForCancel = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed),
                        modifier = Modifier.testTag("submit_cancel_order_btn")
                    ) {
                        Text("Confirmar Anulación", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { selectedOrderForCancel = null }) {
                        Text("Atrás")
                    }
                }
            )
        }
    }
}
