package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Product
import com.example.ui.BusinessViewModel
import com.example.ui.components.NeuralBackground
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelSuperScreen(
    viewModel: BusinessViewModel,
    onLogout: () -> Unit
) {
    val productsList by viewModel.products.collectAsState()
    val sinpeReceipts by viewModel.sinpeReceipts.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(0) } // 0: Inventario, 1: Mermas, 2: Comprobantes SINPE

    // Inventory search state
    var searchQuery by remember { mutableStateOf("") }
    var stockFilter by remember { mutableStateOf("ALL") } // "ALL", "IN_STOCK", "OUT_OF_STOCK"

    // Add Product state fields
    var addProductName by remember { mutableStateOf("") }
    var addProductBrand by remember { mutableStateOf("") }
    var addProductCategory by remember { mutableStateOf("Gaseosas") }
    var addProductPrice by remember { mutableStateOf("") }
    var addProductStock by remember { mutableStateOf("") }
    var addProductUnitType by remember { mutableStateOf("unidad") } // "unidad", "caja", "paquete"

    // Loss registering fields
    var selectedProductForLoss by remember { mutableStateOf<Product?>(null) }
    var lossQty by remember { mutableStateOf("") }
    var lossReason by remember { mutableStateOf("Vencido") }

    // SINPE fields
    var sinpeAmount by remember { mutableStateOf("") }
    var sinpeRef by remember { mutableStateOf("") }
    var sinpeDetails by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(GhostWhite)) {
        NeuralBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 44.dp) // Leave space for footer
        ) {
            // Header Top Bar
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "PORTAL MINISÚPER / SUPERMERCADO",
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
                    IconButton(onClick = onLogout, modifier = Modifier.testTag("super_logout_btn")) {
                        Icon(imageVector = Icons.Default.ExitToApp, contentDescription = "Salir", tint = CrimsonRed)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )

            // Dynamic Losses Ratio Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LightAzure)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = "Target", tint = BaseAzure)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Métrica de Cuidado del Inventario",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = DeepSlate
                            )
                            Text(
                                "Meta del Sistema: Evaporar pérdidas de un 80% histórico a un 10% operativo mediante auditorías rigurosas.",
                                fontSize = 10.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }

            // Tabs Header
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = BaseAzure,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                    Text("Gestión Stock", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                    Text("Pérdidas/Mermas", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }) {
                    Text("Comprobantes SINPE", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            // Tab Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    0 -> {
                        // ==========================================
                        // SUBTAB 0: STOCK / INVENTORY MANAGEMENT
                        // ==========================================
                        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                            // Left list (60% width)
                            Column(modifier = Modifier.weight(0.6f).fillMaxHeight()) {
                                // Search bar
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    label = { Text("Buscar producto / marcas CR...") },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("super_search_bar")
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Filter Row: ALL, EN STOCK, AGOTADO/FALTA
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { stockFilter = "ALL" },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (stockFilter == "ALL") BaseAzure else Color.LightGray),
                                        modifier = Modifier.weight(1f).height(32.dp).testTag("filter_all_btn")
                                    ) { Text("Todos", fontSize = 10.sp, color = Color.White) }

                                    Button(
                                        onClick = { stockFilter = "IN_STOCK" },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (stockFilter == "IN_STOCK") MintGreen else Color.LightGray),
                                        modifier = Modifier.weight(1.2f).height(32.dp).testTag("filter_in_stock_btn")
                                    ) { Text("EN STOCK", fontSize = 10.sp, color = Color.White) }

                                    Button(
                                        onClick = { stockFilter = "OUT_OF_STOCK" },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (stockFilter == "OUT_OF_STOCK") CrimsonRed else Color.LightGray),
                                        modifier = Modifier.weight(1.2f).height(32.dp).testTag("filter_out_of_stock_btn")
                                    ) { Text("AGOTADO / FALTA", fontSize = 10.sp, color = Color.White) }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Filter products
                                val filteredProducts = productsList.filter { prod ->
                                    val nameMatches = prod.name.lowercase().contains(searchQuery.lowercase()) ||
                                            prod.brand.lowercase().contains(searchQuery.lowercase())
                                    val dbSuperType = prod.type == "SUPER"
                                    val stockMatches = when (stockFilter) {
                                        "ALL" -> true
                                        "IN_STOCK" -> prod.stock > 0
                                        "OUT_OF_STOCK" -> prod.stock <= 0
                                        else -> true
                                    }
                                    nameMatches && dbSuperType && stockMatches
                                }

                                Text(
                                    "Catálogo Local (${filteredProducts.size} de más de 2000 items)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.DarkGray,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(filteredProducts) { item ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(containerColor = Color.White)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DeepSlate)
                                                    Text("Marca: ${item.brand} | Cat: ${item.category}", fontSize = 10.sp, color = Color.Gray)
                                                    Text("₡${item.price.toInt()} por ${item.unitType}", fontSize = 11.sp, color = BaseAzure, fontWeight = FontWeight.Bold)
                                                }

                                                Column(horizontalAlignment = Alignment.End) {
                                                    Badge(containerColor = if (item.stock > 0) MintGreen else CrimsonRed, contentColor = Color.White) {
                                                        Text(if (item.stock > 0) "EN STOCK: ${item.stock}" else "AGOTADO / FALTA", fontSize = 9.sp, modifier = Modifier.padding(3.dp))
                                                    }
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    IconButton(
                                                        onClick = {
                                                            selectedProductForLoss = item
                                                            selectedTab = 1
                                                        },
                                                        modifier = Modifier.size(24.dp).testTag("losses_trigger_${item.id}")
                                                    ) {
                                                        Icon(Icons.Default.Warning, contentDescription = "Mermas", tint = WarningAmber, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Right Form: ADD STOCK PRODUCT (40% width)
                            Card(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(0.4f),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    Text("Agregar Producto Físico", fontWeight = FontWeight.Bold, color = BaseAzure, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    OutlinedTextField(
                                        value = addProductName,
                                        onValueChange = { addProductName = it },
                                        label = { Text("Nombre Producto", fontSize = 11.sp) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("add_product_name")
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = addProductBrand,
                                        onValueChange = { addProductBrand = it },
                                        label = { Text("Marca", fontSize = 11.sp) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Category selector dropdown
                                    var catExpanded by remember { mutableStateOf(false) }
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        OutlinedButton(
                                            onClick = { catExpanded = true },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(addProductCategory, fontSize = 11.sp)
                                        }
                                        DropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                                            listOf("Gaseosas", "Aguas y Néctares", "Energizantes", "Lácteos y Leches", "Café y Té", "Galletas", "Dulces", "Granos", "Limpiador", "Carnes").forEach { cat ->
                                                DropdownMenuItem(
                                                    text = { Text(cat) },
                                                    onClick = {
                                                        addProductCategory = cat
                                                        catExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = addProductPrice,
                                        onValueChange = { addProductPrice = it },
                                        label = { Text("Precio Colones", fontSize = 11.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("add_product_price")
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    OutlinedTextField(
                                        value = addProductStock,
                                        onValueChange = { addProductStock = it },
                                        label = { Text("Cantidad Inicial", fontSize = 11.sp) },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth().testTag("add_product_stock")
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Package Type Selector (unidad, caja, paquete)
                                    Text("Tipo Empaque:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf("unidad", "caja", "paquete").forEach { type ->
                                            FilterChip(
                                                selected = addProductUnitType == type,
                                                onClick = { addProductUnitType = type },
                                                label = { Text(type, fontSize = 9.sp) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Button(
                                        onClick = {
                                            if (addProductName.isEmpty() || addProductPrice.isEmpty() || addProductStock.isEmpty()) {
                                                viewModel.playAlertSound()
                                            } else {
                                                coroutineScope.launch {
                                                    val priceSum = addProductPrice.toDoubleOrNull() ?: 0.0
                                                    val qtySum = addProductStock.toIntOrNull() ?: 1
                                                    viewModel.dao.insertProduct(
                                                        Product(
                                                            name = addProductName,
                                                            brand = addProductBrand,
                                                            category = addProductCategory,
                                                            type = "SUPER",
                                                            price = priceSum,
                                                            stock = qtySum,
                                                            unitType = addProductUnitType
                                                        )
                                                    )
                                                    addProductName = ""
                                                    addProductBrand = ""
                                                    addProductPrice = ""
                                                    addProductStock = ""
                                                    viewModel.playAlertSound()
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BaseAzure),
                                        modifier = Modifier.fillMaxWidth().height(36.dp).testTag("save_super_product_btn")
                                    ) {
                                        Text("Guardar", color = Color.White, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // ==========================================
                        // SUBTAB 1: MERMAS / LOSS RECORDER
                        // ==========================================
                        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Registro de Pérdidas y Merma Crítica", fontWeight = FontWeight.Bold, color = WarningAmber, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(10.dp))

                                    if (selectedProductForLoss == null) {
                                        Text(
                                            "Selecciona un producto del catálogo ('Gestión Stock') tocando el icono de advertencia ⚠️ para registrar su reporte de pérdidas.",
                                            color = Color.Gray,
                                            fontSize = 11.sp
                                        )
                                    } else {
                                        Text("Producto Seleccionado: ${selectedProductForLoss!!.name}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DeepSlate)
                                        Text("Precio Unitario: ₡${selectedProductForLoss!!.price.toInt()} | En Stock: ${selectedProductForLoss!!.stock}", fontSize = 11.sp, color = Color.Gray)

                                        Spacer(modifier = Modifier.height(14.dp))

                                        OutlinedTextField(
                                            value = lossQty,
                                            onValueChange = { lossQty = it },
                                            label = { Text("Cantidad en Pérdida (Mermado)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth().testTag("loss_qty_input")
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Text("Motivo de Merma:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf("Vencido", "Dañado", "Robado / Faltante").forEach { reason ->
                                                FilterChip(
                                                    selected = lossReason == reason,
                                                    onClick = { lossReason = reason },
                                                    label = { Text(reason, fontSize = 10.sp) }
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        Button(
                                            onClick = {
                                                val qtyLoss = lossQty.toIntOrNull() ?: 0
                                                val sel = selectedProductForLoss
                                                if (sel != null && qtyLoss > 0) {
                                                    coroutineScope.launch {
                                                        // Update product's stock and loss parameters
                                                        val finalStock = (sel.stock - qtyLoss).coerceAtLeast(0)
                                                        val updated = sel.copy(
                                                            stock = finalStock,
                                                            mermas = sel.mermas + qtyLoss,
                                                            mermaReason = lossReason
                                                        )
                                                        viewModel.dao.updateProduct(updated)
                                                        selectedProductForLoss = null
                                                        lossQty = ""
                                                        viewModel.playAlertSound()
                                                    }
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = WarningAmber),
                                            modifier = Modifier.fillMaxWidth().testTag("submit_loss_report_btn")
                                        ) {
                                            Text("Registrar Merma y Descontar Stock", color = Color.White)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Cost-Loss reported loss totals list
                            Text("Pérdidas Reportadas en Dinero (Colones)", fontWeight = FontWeight.Bold, fontSize = 12.sp)

                            val mermadProducts = productsList.filter { it.mermas > 0 }
                            val totalLossesCRC = mermadProducts.sumOf { it.price * it.mermas }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("PÉRDIDA TOTAL MERMADA:", fontWeight = FontWeight.Bold, color = CrimsonRed, fontSize = 12.sp)
                                    Text("₡${totalLossesCRC.toInt()}", fontWeight = FontWeight.Black, color = CrimsonRed, fontSize = 16.sp)
                                }
                            }

                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(mermadProducts) { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${item.name} (${item.mermas} ${item.unitType}) - ${item.mermaReason}", fontSize = 11.sp)
                                        Text("-₡${(item.price * item.mermas).toInt()}", fontWeight = FontWeight.Bold, color = CrimsonRed, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // ==========================================
                        // SUBTAB 2: SINPE VOUCHERS/RECEIPT VAULT
                        // ==========================================
                        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                            // Left Column: form
                            Column(
                                modifier = Modifier
                                    .weight(0.45f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text("Guardar Comprobante SINPE", fontWeight = FontWeight.Bold, color = BaseAzure, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = sinpeAmount,
                                    onValueChange = { sinpeAmount = it },
                                    label = { Text("Monto (CRC)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("sinpe_amount_input")
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = sinpeRef,
                                    onValueChange = { sinpeRef = it },
                                    label = { Text("Número de Referencia") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("sinpe_ref_input")
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = sinpeDetails,
                                    onValueChange = { sinpeDetails = it },
                                    label = { Text("Detalles Adicionales") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Camera photo / scan simulator box
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(100.dp)
                                        .background(LightAzure, RoundedCornerShape(8.dp))
                                        .border(1.dp, BaseAzure, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.Add, contentDescription = "Camera", tint = BaseAzure)
                                        Text("Captura SINPE Guardada ✔️", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BaseAzure)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        val amt = sinpeAmount.toDoubleOrNull() ?: 0.0
                                        if (amt > 0.0 && sinpeRef.isNotEmpty()) {
                                            viewModel.addSinpeReceipt(amt, sinpeRef, sinpeDetails)
                                            sinpeAmount = ""
                                            sinpeRef = ""
                                            sinpeDetails = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen),
                                    modifier = Modifier.fillMaxWidth().height(36.dp).testTag("save_sinpe_btn")
                                ) {
                                    Text("Almacenar Respaldo", color = Color.White, fontSize = 11.sp)
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Right Column: stored backups list
                            Column(modifier = Modifier.weight(0.55f).fillMaxHeight()) {
                                Text("Comprobantes Guardados (Bóveda)", fontWeight = FontWeight.Bold, fontSize = 12.sp)

                                LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    items(sinpeReceipts) { rec ->
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color.White)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("Ref: ${rec.referenceNumber}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                    Text("₡${rec.amount.toInt()}", fontWeight = FontWeight.Black, color = MintGreen, fontSize = 12.sp)
                                                }
                                                Text("Fecha: ${rec.dateString}", fontSize = 9.sp, color = Color.Gray)
                                                if (rec.textDetails.isNotEmpty()) {
                                                    Text("Notas: ${rec.textDetails}", fontSize = 9.sp, color = Color.DarkGray)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Stat Legal footer centered inside parent Column
            Text(
                text = "©All rights reserved to Future Group CR",
                color = Color.DarkGray,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            )
        }
    }
}
