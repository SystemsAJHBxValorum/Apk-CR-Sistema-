package com.example.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import com.example.data.Product
import com.example.ui.BusinessViewModel
import com.example.ui.Screen
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelBarScreen(
    viewModel: BusinessViewModel,
    isReadOnly: Boolean = false, // If true, public visitor menu view (no checkout database inserts)
    onBack: () -> Unit
) {
    val productsList by viewModel.products.collectAsState()
    val barProducts = remember(productsList) {
        productsList.filter {
            it.type.startsWith("BAR_") || it.type == "SUPER"
        }
    }

    // Warm Ambient Pub Colors - Refactored to appetizing gourmet pastels matching Costa Rica theme
    val pubBackground = Color(0xFFFDFBF7) // Warm vanilla cream
    val pubCardBg = Color.White
    val pubAccent = Color(0xFF1B5E20) // Rich Emerald/Forest Green
    val pubOnBackground = Color(0xFF451A03) // Deep chocolate wood text
    val pubAccentAmber = Color(0xFFD97706) // Cozy Amber cozy draft tone

    // Filter bar state
    var selectedCategoryFilter by remember { mutableStateOf("ALL") } // "ALL", "BEER_ALCOHOL", "BEER_NO_ALCOHOL", "FOOD"
    var showAllBeveragesModal by remember { mutableStateOf(false) }

    // Cart Management
    val cartItems = remember { mutableStateMapOf<Product, Int>() }
    var selectedTableNumber by remember { mutableStateOf("") } // Must specify Mesa or Barra
    var isTableError by remember { mutableStateOf(false) }

    // Dialog messages
    var showSuccessDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isReadOnly) "CARTA - NEXO PYMES CR" else "PORTAL MESEROS - BAR / RESTAURANTE",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = pubAccent)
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
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = pubAccent)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = pubBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(bottom = 36.dp) // Leave spot for footer
        ) {
            // SLIDING BEVERAGES HORIZONTAL RIBBON
            Text(
                text = "Bebidas y Licores (Deslizar para categorías):",
                fontWeight = FontWeight.Bold,
                color = pubOnBackground,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category click pill filters
                PillCategory("Todo Menú", selectedCategoryFilter == "ALL", onClick = { selectedCategoryFilter = "ALL" }, pubAccent)
                PillCategory("Con Alcohol 🔞", selectedCategoryFilter == "BEER_ALCOHOL", onClick = { selectedCategoryFilter = "BEER_ALCOHOL" }, pubAccent)
                PillCategory("Sin Alcohol 💧", selectedCategoryFilter == "BEER_NO_ALCOHOL", onClick = { selectedCategoryFilter = "BEER_NO_ALCOHOL" }, pubAccent)
                PillCategory("Comidas Ticas", selectedCategoryFilter == "FOOD", onClick = { selectedCategoryFilter = "FOOD" }, pubAccent)

                // SPECIFIED MANDATORY BUTTON "Ver Más" for Beverages catalog separated by Alcohol vs Non-alcohol
                Button(
                    onClick = { showAllBeveragesModal = true },
                    colors = ButtonDefaults.buttonColors(containerColor = pubAccent),
                    modifier = Modifier.height(36.dp).testTag("see_more_beverages_btn"),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text("Ver Más Bebidas", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // MAIN MENU BODY (Grid)
            // Filters items according to the active category
            val displayedProducts = barProducts.filter { prod ->
                when (selectedCategoryFilter) {
                    "ALL" -> true
                    "BEER_ALCOHOL" -> prod.type == "BAR_DRINK_ALCOHOL"
                    "BEER_NO_ALCOHOL" -> prod.type == "BAR_DRINK_NO_ALCOHOL"
                    "FOOD" -> prod.type.startsWith("BAR_FOOD")
                    else -> true
                }
            }

            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                // Menu List (take 65% width to leave space for order cart of waiter)
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(if (isReadOnly) 1f else 0.6f)
                        .padding(start = 16.dp, end = 8.dp)
                ) {
                    // Title section
                    Text(
                        text = "Platillos y Combos Registrados",
                        fontWeight = FontWeight.Bold,
                        color = pubAccent,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    if (displayedProducts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No hay productos o de esa categoría.", color = Color.Gray)
                        }
                    } else {
                        val scrollStateGrid = rememberScrollState()
                        Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollStateGrid)) {
                            // Section 1: Los más comprados
                            val mostPopular = displayedProducts.filter { it.type == "BAR_FOOD_COMPRADOS" }
                            if (mostPopular.isNotEmpty()) {
                                SectionHeader("Los Más Comprados 🔥", pubAccent)
                                mostPopular.forEach { item ->
                                    MenuItemRow(item, cartItems, isReadOnly, pubCardBg, pubAccent, pubOnBackground)
                                }
                            }

                            // Section 2: Recomendados de la Casa
                            val recommended = displayedProducts.filter { it.type == "BAR_FOOD_RECOMENDADOS" }
                            if (recommended.isNotEmpty()) {
                                SectionHeader("Recomendados de la Casa 🌟", pubAccent)
                                recommended.forEach { item ->
                                    MenuItemRow(item, cartItems, isReadOnly, pubCardBg, pubAccent, pubOnBackground)
                                }
                            }

                            // Section 3: Resto del Menú
                            val restMenu = displayedProducts.filter {
                                it.type == "BAR_FOOD_REST" || it.type == "BAR_DRINK_ALCOHOL" || it.type == "BAR_DRINK_NO_ALCOHOL" || it.type == "SUPER"
                            }
                            if (restMenu.isNotEmpty()) {
                                SectionHeader("Resto del Menú & Bebidas 🍽️", pubAccent)
                                restMenu.forEach { item ->
                                    MenuItemRow(item, cartItems, isReadOnly, pubCardBg, pubAccent, pubOnBackground)
                                }
                            }
                        }
                    }
                }

                // WAITER ORDER CART DRAWER SIDEBAR (Only visible if not Read-Only public view)
                if (!isReadOnly) {
                    Card(
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(0.4f)
                            .padding(end = 16.dp, bottom = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = pubCardBg),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                            Text("PETICIÓN MESA", fontWeight = FontWeight.Bold, color = pubAccent, fontSize = 12.sp)

                            // MANDATORY TABLE SELECTION
                            Text(
                                text = "MESA O BARRA (Obligatorio):",
                                color = if (isTableError) CrimsonRed else Color.LightGray,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 8.dp)
                            )

                            // Small simple dropdown simulator
                            var expanded by remember { mutableStateOf(false) }
                            Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Button(
                                    onClick = { expanded = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (isTableError) CrimsonRed else Color.DarkGray),
                                    modifier = Modifier.fillMaxWidth().height(36.dp).testTag("select_table_dropdown"),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text(
                                        text = selectedTableNumber.ifEmpty { "Seleccionar" },
                                        fontSize = 11.sp,
                                        color = Color.White
                                    )
                                }
                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.background(pubCardBg)
                                ) {
                                    listOf("Barra", "Mesa 1", "Mesa 2", "Mesa 3", "Mesa 4", "Mesa 5", "Mesa 6", "Mesa 7", "Mesa 8").forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option, color = pubOnBackground) },
                                            onClick = {
                                                selectedTableNumber = option
                                                isTableError = false
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 8.dp))

                            // Cart List Items Scroll
                            Column(
                                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                            ) {
                                if (cartItems.isEmpty()) {
                                    Text(
                                        "Carrito Vacío. Toca '+' en platillos.",
                                        color = Color.Gray,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(top = 20.dp).fillMaxWidth()
                                    )
                                } else {
                                    cartItems.forEach { (item, qty) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                item.name.take(15) + "...",
                                                color = pubOnBackground,
                                                fontSize = 10.sp,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                "x$qty",
                                                color = pubAccent,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                            IconButton(
                                                onClick = { cartItems.remove(item) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Remove",
                                                    tint = CrimsonRed,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Total and Submit
                            val totalPrice = cartItems.entries.sumOf { it.key.price * it.value }
                            Text(
                                text = "Total: ₡${totalPrice.toInt()}",
                                fontWeight = FontWeight.Bold,
                                color = pubAccent,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )

                            Button(
                                onClick = {
                                    if (selectedTableNumber.isEmpty()) {
                                        isTableError = true
                                        viewModel.playAlertSound()
                                    } else if (cartItems.isEmpty()) {
                                        // Ignore empty
                                    } else {
                                        // SUBMIT PEDIDO TO COCOS
                                        viewModel.submitOrder(
                                            table = selectedTableNumber,
                                            itemsMap = cartItems,
                                            onComplete = {
                                                cartItems.clear()
                                                selectedTableNumber = ""
                                                showSuccessDialog = true
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(42.dp).testTag("bar_submit_order_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = if (selectedTableNumber.isEmpty()) Color.Gray else MintGreen)
                            ) {
                                Text("ENVIAR A COCINA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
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

        // Horizontal Category modal "Ver Más" for Drinks
        if (showAllBeveragesModal) {
            AlertDialog(
                onDismissRequest = { showAllBeveragesModal = false },
                title = { Text("Menu de Bebidas Completas", fontWeight = FontWeight.Bold, color = pubAccent) },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(400.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text("BEBIDAS CON ALCOHOL (Licores & Cervezas):", fontWeight = FontWeight.Bold, color = pubAccent, fontSize = 12.sp)
                        val drinksAlcohol = barProducts.filter { it.type == "BAR_DRINK_ALCOHOL" }
                        drinksAlcohol.forEach { item ->
                            DialogDrinkRow(item, cartItems, isReadOnly, pubAccent)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("BEBIDAS SIN ALCOHOL (Refrescos & Néctares):", fontWeight = FontWeight.Bold, color = pubAccent, fontSize = 12.sp)
                        val drinksFree = barProducts.filter { it.type == "BAR_DRINK_NO_ALCOHOL" }
                        drinksFree.forEach { item ->
                            DialogDrinkRow(item, cartItems, isReadOnly, pubAccent)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showAllBeveragesModal = false },
                        colors = ButtonDefaults.buttonColors(containerColor = pubAccent)
                    ) {
                        Text("Aceptar", color = Color.Black)
                    }
                }
            )
        }

        // Success Confirmation Toast
        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { showSuccessDialog = false },
                title = { Text("¡Pedido Registrado!") },
                text = { Text("La comanda ha sido enviada instantáneamente a la Cocina y Bar. Los cocineros la verán en pantalla al segundo.", fontSize = 12.sp) },
                confirmButton = {
                    Button(onClick = { showSuccessDialog = false }) {
                        Text("Excelente")
                    }
                }
            )
        }
    }
}

@Composable
fun PillCategory(text: String, active: Boolean, onClick: () -> Unit, tintColor: Color) {
    Box(
        modifier = Modifier
            .background(
                if (active) tintColor else Color.DarkGray,
                RoundedCornerShape(30.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text = text, color = if (active) Color.Black else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SectionHeader(text: String, accent: Color) {
    Column {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            color = accent,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
        )
        Divider(color = Color.DarkGray, modifier = Modifier.padding(bottom = 8.dp))
    }
}

@Composable
fun MenuItemRow(
    item: Product,
    cartItems: MutableMap<Product, Int>,
    isReadOnly: Boolean,
    cardBg: Color,
    accent: Color,
    onBackground: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, color = onBackground, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Precio: ₡${item.price.toInt()}", color = accent, fontSize = 11.sp)
            }

            if (!isReadOnly) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val qty = cartItems[item] ?: 0
                    if (qty > 0) {
                        IconButton(
                            onClick = {
                                if (qty == 1) cartItems.remove(item) else cartItems[item] = qty - 1
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Sub -", tint = Color.LightGray)
                        }
                        Text("$qty", color = onBackground, modifier = Modifier.padding(horizontal = 8.dp))
                    }
                    IconButton(
                        onClick = { cartItems[item] = qty + 1 },
                        modifier = Modifier.size(28.dp).testTag("add_to_cart_${item.id}")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add +", tint = accent)
                    }
                }
            }
        }
    }
}

@Composable
fun DialogDrinkRow(
    item: Product,
    cartItems: MutableMap<Product, Int>,
    isReadOnly: Boolean,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("Precio: ₡${item.price.toInt()}", fontSize = 11.sp, color = Color.Gray)
        }

        if (!isReadOnly) {
            IconButton(
                onClick = { cartItems[item] = (cartItems[item] ?: 0) + 1 },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir", tint = accent)
            }
        }
    }
}
