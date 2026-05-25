package com.example.ui.screens
 
import kotlinx.coroutines.launch
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.BusinessViewModel
import com.example.ui.Screen
import com.example.ui.components.NeuralBackground
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.sin
 
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresentationScreen(
    viewModel: BusinessViewModel,
    onViewPublicMenu: () -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var pinValue by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var showDrawerState by remember { mutableStateOf(false) }

    // Gastronomy Highlight Tabs
    var selectedTab by remember { mutableStateOf(0) } // 0: Especialidades, 1: Platos Fuertes, 2: Repostería, 3: Bebidas, 4: Pagos
    var isAnalyzing by remember { mutableStateOf(false) }
    var testProgress by remember { mutableStateOf(0f) }
    val terminalLogs = remember { mutableStateListOf<String>() }
    val coroutineScope = rememberCoroutineScope()

    if (terminalLogs.isEmpty()) {
        terminalLogs.add("[SABOR] Cocina caliente y repostería artesanal activas.")
        terminalLogs.add("[OK] Menú de temporada tica sincronizado con base de datos.")
        terminalLogs.add("[SISTEMA] Conexión habilitada para pedidos instantáneos.")
    }

    // Warm, delicious, appetizing palette for clients (avoiding cold cyber tints/neos)
    val warmBg = Color(0xFFFDFBF7) // Warm vanilla cream
    val warmCardBg = Color.White
    val warmAccentAmber = Color(0xFFD97706) // Cozy Amber
    val warmSoftTicoGreen = Color(0xFF1B5E20) // Forest green typical
    val warmWoodText = Color(0xFF451A03) // Deep chocolate wood
    val warmRosePastel = Color(0xFFFFF2E6) // Soft pastel peach
    val warmSlateText = Color(0xFF0F172A)

    val infiniteTransition = rememberInfiniteTransition(label = "GastroTransition")
    
    // Smooth pulse for our welcome beacon
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    // Shimmer effect on the image
    val shimmerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ShimmerAlpha"
    )

    Box(modifier = Modifier.fillMaxSize().background(warmBg)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 60.dp) // Exact space for static footer
        ) {
            // HIGH-END GASTRO APP BAR
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            // Pulsing status beacon for open kitchen
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(16.dp)
                            ) {
                                Canvas(modifier = Modifier.size(12.dp)) {
                                    drawCircle(
                                        color = warmSoftTicoGreen.copy(alpha = pulseAlpha),
                                        radius = size.minDimension / 2 * pulseScale
                                    )
                                    drawCircle(
                                        color = warmSoftTicoGreen,
                                        radius = size.minDimension / 3
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SABOR TICO & GASTRO BAR",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = warmWoodText,
                                    letterSpacing = 1.2.sp
                                )
                            )
                        }
                        
                        // Live Costa Rica DateTime
                        val crTime by viewModel.costaRicaTime.collectAsState()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Time",
                                modifier = Modifier.size(11.dp),
                                tint = warmAccentAmber
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "CR: $crTime",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.sp,
                                    color = warmSoftTicoGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { showDrawerState = true },
                        modifier = Modifier.testTag("hamburger_menu_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Menu, contentDescription = "Menú", tint = warmWoodText)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showPinDialog = true },
                        modifier = Modifier
                            .testTag("pro_console_btn_badge")
                            .border(1.dp, warmWoodText.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .background(warmRosePastel, RoundedCornerShape(8.dp))
                            .padding(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Login Pro",
                            tint = warmWoodText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )

            // SCROLLABLE CORE CONTENT
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                
                // MAIN APPETIZING GASTRO BANNER (Traditional food & drinks)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .border(1.dp, warmWoodText.copy(alpha = 0.1f), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = com.example.R.drawable.img_gastro_cr),
                            contentDescription = "Tradición culinaria de Costa Rica",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        
                        // Cozy Warm Gradient overlay
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            warmWoodText.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                        )

                        // Float Title & Badge inside image card
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "SABOR DE NUESTRA TIERRA",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = warmAccentAmber,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                    text = "Menú Gastronómico Auténtico",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // Floating badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .background(warmSoftTicoGreen.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "100% TICO",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ==========================================
                // MANDATORY INSTANT CALL TO ACTION BUTTON - VER MENÚ IS PLACED HERE (TOP POSITION)
                // ==========================================
                Button(
                    onClick = onViewPublicMenu,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("view_menu_public_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = warmSoftTicoGreen),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = "Ver Carta", tint = Color.White)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "VER MENÚ DE PRODUCTOS (CARTA)",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontSize = 14.sp,
                            letterSpacing = 1.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // WELCOME MESSAGE CARD WITH MULTIPLE IMAGES
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = warmCardBg),
                    border = BorderStroke(1.dp, warmWoodText.copy(alpha = 0.08f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🍺", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Bienvenidos a nuestro Gastro Bar",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = warmWoodText
                                )
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "Esperamos que los platillos típicos de Costa Rica te encanten. Cocinamos con pasión usando ingredientes frescos de nuestra tierra, ofreciéndote bocas icónicas como el chifrijo crujiente, patacones ticos hechos al momento y café recién chorreado para entibiar el alma.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.Gray,
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Secondary beautiful photo card (Costa Rican Coffee/Deserts) satisfying multiple images
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Box {
                                Image(
                                    painter = painterResource(id = com.example.R.drawable.img_gastro_dessert),
                                    contentDescription = "Postres ticos y pan artesanal",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.35f))
                                )
                                Text(
                                    text = "Nuestra Repostería y Cafetería Tradicional",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("⚡ SINPE Móvil Listo", fontSize = 10.sp, color = warmSoftTicoGreen, fontWeight = FontWeight.Bold)
                            Text("💳 Tarjetas de Crédito", fontSize = 10.sp, color = warmWoodText, fontWeight = FontWeight.Bold)
                            Text("☕ Sabor de Costa Rica", fontSize = 10.sp, color = warmAccentAmber, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // INTERACTIVE CULINARY HIGHLIGHTS TABS
                Text(
                    text = "CATEGORÍAS DE LA CASA",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = warmWoodText.copy(alpha = 0.7f),
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.align(Alignment.Start).padding(start = 4.dp, bottom = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val tabData = listOf(
                        Triple("🌟", "Bocas", 0),
                        Triple("🍲", "Platos", 1),
                        Triple("🍰", "Postres", 2),
                        Triple("☕", "Bebidas", 3),
                        Triple("💳", "Pagos", 4)
                    )
                    tabData.forEach { (emoji, label, idx) ->
                        val isSelected = selectedTab == idx
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 3.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) warmSoftTicoGreen else Color.White)
                                .border(1.dp, if (isSelected) Color.Transparent else warmWoodText.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .clickable { selectedTab = idx }
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                        ) {
                            Text(text = emoji, fontSize = 20.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else warmWoodText,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // GOURMET TAB CONTENT DISPLAY
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(20.dp))
                        .border(1.dp, warmWoodText.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                        .padding(16.dp)
                ) {
                    Crossfade(targetState = selectedTab, label = "CulinaryTransition") { tab ->
                        when (tab) {
                            0 -> { // BOCAS / BOTANAS
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "🌟", fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Chifrijo Crujiente Especial & Bocas",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = warmWoodText
                                        )
                                    }
                                    Text(
                                        text = "Nuestra boca estrella: capas de arroz, frijoles tiernos, chicharrón crujiente de cerdo premium, pico de gallo recién cortado y aguacate cremoso, acompañado de tortillas de maíz fritas.",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "• Patacones con frijoles molidos y queso Turrialba: ₡3000",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = warmSoftTicoGreen
                                    )
                                }
                            }
                            1 -> { // PLATOS FUERTES
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "🍲", fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Casados Tradicionales & Ceviches",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = warmWoodText
                                        )
                                    }
                                    Text(
                                        text = "El almuerzo tico por excelencia. Ofrecemos exquisitos Casados acompañados con plátano maduro dulce frito, ensalada, frijoles caseros y arroz, con selección de jugosa carne mechada de res o pollo grillado.",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "• Ceviche de Corvina Costarricense Limón: ₡3800",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = warmSoftTicoGreen
                                    )
                                }
                            }
                            2 -> { // REPOSTERÍA / DULCES
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "🍰", fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Postres Auténticos y Dulces Ticos",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = warmWoodText
                                        )
                                    }
                                    Text(
                                        text = "Endulza tu momento con el icónico Tres Leches bañado en crema, o empanadas rellenas de chiverre o dulce de guayaba de la zona, recién horneadas con masa de mantequilla dorada.",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "• Empanaditas dulces de piña o guayaba: ₡1500",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = warmSoftTicoGreen
                                    )
                                }
                            }
                            3 -> { // BEBIDAS / LICORES
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "☕", fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Licores Fríos, Café y Refrescos Naturales",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = warmWoodText
                                        )
                                    }
                                    Text(
                                        text = "Ofrecemos marcas tradicionales como Imperial fría de vestir, Pilsen bien helada o micheladas preparadas con limón y sal. También contamos con limonada natural y café molido costarricense chorreado al instante.",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "• Imperial o Pilsen Fría: ₡1500  | Limonada Natural: ₡1200",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = warmSoftTicoGreen
                                    )
                                }
                            }
                            4 -> { // METODOS DE PAGO
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "💳", fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Sencillo: Múltiples Medios de Pago",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = warmWoodText
                                        )
                                    }
                                    Text(
                                        text = "Te brindamos conveniencia total en tu mesa o barra. Aceptamos SINPE Móvil instantáneo, transferencias bancarias, efectivo colones y tarjetas bancarias con facturación electrónica simplificada.",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "• Pide tu comanda y paga con código QR de la casa",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = warmAccentAmber
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // REAL-TIME CAFE & BAR OPERATIONS TELEMETRY (Replaces cyber terminal code for gourmet)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "📋 ESTADO REGISTROS COMERCIALES",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = warmAccentAmber,
                                letterSpacing = 1.sp
                            )
                            
                            Box(
                                modifier = Modifier
                                    .background(warmSoftTicoGreen.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("GRUPO FUTURO CR", fontSize = 8.sp, color = Color(0xFF81C784), fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Tico gastro logs logger terminal
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(72.dp)
                                .background(Color.Black, RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            val visibleLogs = terminalLogs.takeLast(3)
                            visibleLogs.forEach { log ->
                                Text(
                                    text = log,
                                    fontSize = 10.sp,
                                    color = Color(0xFFC5E1A5),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (isAnalyzing) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                LinearProgressIndicator(
                                    progress = testProgress,
                                    color = warmAccentAmber,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "${(testProgress * 100).toInt()}%",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    isAnalyzing = true
                                        testProgress = 0f
                                        coroutineScope.launch {
                                            terminalLogs.add("[SISTEMA] Validando impresora de comandas...")
                                            delay(600)
                                            testProgress = 0.35f
                                            terminalLogs.add("[SISTEMA] Conectándose a servidor central en San José...")
                                            delay(600)
                                            testProgress = 0.7f
                                            terminalLogs.add("[SISTEMA] Sincronizando stock de cervezas Imperial y Chifrijo...")
                                            delay(600)
                                            testProgress = 1f
                                            terminalLogs.add("[SISTEMA_OK] Todo balanceado y listo para comandas comerciales.")
                                            isAnalyzing = false
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = warmSoftTicoGreen),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Sincronizar", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("SINCRONIZAR STOCK DE COCINA", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Hamburger drawer dialog simulator
            if (showDrawerState) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { showDrawerState = false }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(0.75f)
                            .background(warmBg)
                            .clickable(enabled = false) {}
                            .padding(24.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Text(
                                text = "Nexo Pymes CR",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = warmWoodText)
                            )
                            Divider(modifier = Modifier.padding(vertical = 16.dp))

                            Text(
                                text = "Acceso Privado Administrador",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            NavigationDrawerItem(
                                icon = { Icon(Icons.Default.Lock, contentDescription = "Iniciar Sesión", tint = warmAccentAmber) },
                                label = { Text("Iniciar Sesión Administrativa") },
                                selected = false,
                                onClick = {
                                    showDrawerState = false
                                    showPinDialog = true
                                },
                                modifier = Modifier.testTag("signin_menu_item")
                            )

                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "Costa Rica Edition v4.0",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray, fontSize = 10.sp),
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }
            }

            // PIN validation Dialog
            if (showPinDialog) {
                AlertDialog(
                    onDismissRequest = { showPinDialog = false },
                    title = { Text("Acceso Consola Pro") },
                    text = {
                        Column {
                            Text("Introduce el PIN de seguridad corporativo para habilitar inicio de sesión avanzado de Grupo Futuro CR:")
                            Spacer(modifier = Modifier.height(16.dp))
                            OutlinedTextField(
                                value = pinValue,
                                onValueChange = {
                                    pinValue = it
                                    pinError = false
                                },
                                label = { Text("PIN de Seguridad") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                isError = pinError,
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pin_security_input")
                            )
                            if (pinError) {
                                Text(
                                    text = "PIN incorrecto. Revisa las credenciales privadas.",
                                    color = CrimsonRed,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (pinValue == "121003a") {
                                    showPinDialog = false
                                    pinValue = ""
                                    viewModel.triggerSplashNavigation(Screen.LOGIN)
                                } else {
                                    pinError = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = warmSoftTicoGreen),
                            modifier = Modifier.testTag("submit_pin_btn")
                        ) {
                            Text("Verificar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showPinDialog = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            // Mandatory Future Group CR footer
            Text(
                text = "©All rights reserved to Future Group CR",
                fontSize = 11.sp,
                color = Color.Gray.copy(alpha = 0.5f),
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
        }
    }

@Composable
fun PillarRow(title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Pilar",
            tint = MintGreen,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, fontWeight = FontWeight.Bold, color = DeepSlate, fontSize = 14.sp)
            Text(text = subtitle, color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
fun IntroSplashScreen(
    viewModel: BusinessViewModel
) {
    val targetScreen by viewModel.splashTargetScreen.collectAsState()
    val crTime by viewModel.costaRicaTime.collectAsState()

    var progress by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        // Increment loading bar smoothly
        while (progress < 100f) {
            progress += 5f
            delay(120)
        }
        viewModel.navigateTo(targetScreen)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GhostWhite),
        contentAlignment = Alignment.Center
    ) {
        NeuralBackground()

        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Outer rotating circle simulation
                CircularProgressIndicator(
                    progress = progress / 100f,
                    modifier = Modifier.size(120.dp),
                    strokeWidth = 6.dp,
                    color = BaseAzure,
                    trackColor = LightAzure
                )
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Loading",
                    tint = CosmicIris,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "CARGANDO SISTEMA PYMES...",
                fontWeight = FontWeight.Bold,
                color = DeepSlate,
                style = MaterialTheme.typography.titleMedium,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "CR: $crTime",
                fontWeight = FontWeight.SemiBold,
                color = CosmicIris,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Optimizando base de datos local y conectores de seguridad...",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "${progress.toInt()}%",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = BaseAzure)
            )
        }

        // Mandatory Future Group CR footer
        Text(
            text = "©All rights reserved to Future Group CR",
            fontSize = 11.sp,
            color = Color.Gray.copy(alpha = 0.5f),
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: BusinessViewModel,
    onBackToPresentation: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(GhostWhite)) {
        NeuralBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Iniciar Sesión",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = BaseAzure)
                        )
                        // Live CR date/time
                        val crTime by viewModel.costaRicaTime.collectAsState()
                        Text(
                            text = crTime,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = CosmicIris)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackToPresentation) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Atrás", tint = BaseAzure)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )

            // Content input fields
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBox,
                    contentDescription = "Login",
                    tint = BaseAzure,
                    modifier = Modifier.size(80.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Consola Corporativa CR",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = DeepSlate)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Introduce contraseñas IT, Administrador u Operativo",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(28.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = {
                        username = it
                        loginError = ""
                    },
                    label = { Text("Nombre de Usuario") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User", tint = BaseAzure) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .testTag("username_input")
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        loginError = ""
                    },
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Pass", tint = BaseAzure) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .testTag("password_input")
                )

                if (loginError.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = loginError,
                        color = CrimsonRed,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Standard Submit Button
                Button(
                    onClick = {
                        if (username.isEmpty() || password.isEmpty()) {
                            loginError = "Por favor completa ambos campos."
                        } else {
                            viewModel.login(
                                username = username,
                                password = password,
                                onSuccess = {
                                    coroutineScope.launch {
                                        val isMilagro = username.trim().equals("Milagro56", ignoreCase = true) && password == "20108629"
                                        if (isMilagro) {
                                            viewModel.triggerSplashNavigation(Screen.PANEL_IT)
                                        } else {
                                            val profile = viewModel.dao.getProfile()
                                            if (profile == null || profile.name.isEmpty()) {
                                                viewModel.triggerSplashNavigation(Screen.PROFILE_SETUP)
                                            } else {
                                                val user = viewModel.currentUser.value
                                                if (user != null) {
                                                    val target = when (user.role) {
                                                        "IT" -> Screen.PANEL_IT
                                                        "ADMIN" -> Screen.PANEL_MIXED
                                                        "MESERO" -> Screen.PANEL_BAR
                                                        "COCINERO" -> Screen.PANEL_COOK
                                                        "SUPER" -> Screen.PANEL_SUPER
                                                        else -> Screen.PRESENTATION
                                                    }
                                                    viewModel.triggerSplashNavigation(target)
                                                }
                                            }
                                        }
                                    }
                                },
                                onError = { loginError = it }
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BaseAzure),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(48.dp)
                        .testTag("login_submit_btn")
                ) {
                    Text("INGRESAR", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Real OAuth Google Signin simulator
                OutlinedButton(
                    onClick = {
                        viewModel.loginWithGoogle {
                            coroutineScope.launch {
                                val profile = viewModel.dao.getProfile()
                                if (profile == null || profile.name.isEmpty()) {
                                    viewModel.triggerSplashNavigation(Screen.PROFILE_SETUP)
                                } else {
                                    viewModel.triggerSplashNavigation(Screen.PANEL_MIXED)
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(48.dp)
                        .testTag("google_login_btn"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CosmicIris)
                ) {
                    Icon(imageVector = Icons.Default.Star, contentDescription = "Google", tint = WarningAmber)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ingresar con cuenta de Google", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Mandatory Future Group CR footer
        Text(
            text = "©All rights reserved to Future Group CR",
            fontSize = 11.sp,
            color = Color.Gray.copy(alpha = 0.5f),
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(
    viewModel: BusinessViewModel
) {
    val crTime by viewModel.costaRicaTime.collectAsState()
    // 5-Question Profile wizard
    var currentStep by remember { mutableStateOf(1) }

    var businessType by remember { mutableStateOf("") } // "Minisuper", "BarRestaurante", "Mixto"
    var businessName by remember { mutableStateOf("") }
    var province by remember { mutableStateOf("") }
    var canton by remember { mutableStateOf("") }
    var employeesCount by remember { mutableStateOf("0") }
    var showPremiumNotice by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(GhostWhite)) {
        NeuralBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Configuración de Perfil", fontWeight = FontWeight.Bold, color = BaseAzure)
                        Text(
                            text = "CR: $crTime",
                            color = CosmicIris,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )

            // Linear Progress indicators
            LinearProgressIndicator(
                progress = currentStep / 4f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                color = CosmicIris,
                trackColor = LightAzure
            )

            // Wizard steps
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (currentStep) {
                    1 -> {
                        Text(
                            text = "Paso 1: ¿Qué tipo de negocio tiene?",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = DeepSlate
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Configura el alcance y paneles iniciales:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        // Selection Cards
                        SelectCard(
                            title = "Minisúper / Supermercado",
                            desc = "Control de abarrotes, SINPE, gestión para reducir pérdidas un 80%",
                            selected = businessType == "Minisuper",
                            onClick = {
                                businessType = "Minisuper"
                                showPremiumNotice = false
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SelectCard(
                            title = "Bar y Restaurante",
                            desc = "Pedidos de mesas, comandas a cocina en tiempo real, comandos de voz",
                            selected = businessType == "BarRestaurante",
                            onClick = {
                                businessType = "BarRestaurante"
                                showPremiumNotice = false
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        SelectCard(
                            title = "Control Mixto Corporativo",
                            desc = "¡Desbloquea ambos negocios al mismo tiempo! (Control Centralizado)",
                            selected = businessType == "Mixto",
                            onClick = {
                                businessType = "Mixto"
                                showPremiumNotice = true
                            }
                        )

                        if (showPremiumNotice) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = LightAzure),
                                modifier = Modifier.fillMaxWidth(0.95f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = "Info", tint = BaseAzure)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Nota: El uso unificado de ambos negocios requiere una mensualidad especial de 10,000 colones (CRC). ¡Haz clic en Siguiente para confirmar activación!",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = DeepSlate
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        Text(
                            text = "Paso 2: Nombre de su Negocio",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = DeepSlate
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        OutlinedTextField(
                            value = businessName,
                            onValueChange = { businessName = it },
                            label = { Text("Nombre Completo de la Empresa") },
                            leadingIcon = { Icon(Icons.Default.Star, contentDescription = "Name", tint = BaseAzure) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth(0.95f)
                                .testTag("biz_name_input")
                        )
                    }

                    3 -> {
                        Text(
                            text = "Paso 3: Ubicación Geográfica",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = DeepSlate
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Especifique la Provincia y Cantón en Costa Rica:",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        OutlinedTextField(
                            value = province,
                            onValueChange = { province = it },
                            label = { Text("Provincia (ej: San José, Alajuela, Cartago)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(0.95f)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = canton,
                            onValueChange = { canton = it },
                            label = { Text("Cantón (ej: Montes de Oca, San Carlos, Curridabat)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(0.95f)
                        )
                    }

                    4 -> {
                        Text(
                            text = "Paso 4: Cantidad de Personal",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = DeepSlate
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Especifique el número de empleados activos en el sistema:",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        OutlinedTextField(
                            value = employeesCount,
                            onValueChange = { employeesCount = it },
                            label = { Text("Número de empleados") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Staff", tint = BaseAzure) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(0.95f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(40.dp))

                // Navigation buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (currentStep > 1) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Atrás")
                        }
                    } else {
                        Spacer(modifier = Modifier.width(48.dp))
                    }

                    Button(
                        onClick = {
                            if (currentStep < 4) {
                                // Validation
                                if (currentStep == 1 && businessType.isEmpty()) return@Button
                                if (currentStep == 2 && businessName.isEmpty()) return@Button
                                currentStep++
                            } else {
                                // Save profile configurations
                                val loc = "$province, $canton"
                                val empsSum = employeesCount.toIntOrNull() ?: 1
                                val premiumUnlocked = (businessType == "Mixto")
                                viewModel.configureProfile(
                                    type = businessType,
                                    name = businessName,
                                    location = loc,
                                    employees = empsSum,
                                    isUnlocked = premiumUnlocked
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BaseAzure),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("wizard_next_btn")
                    ) {
                        Text(if (currentStep == 4) "Finalizar" else "Siguiente", color = Color.White)
                    }
                }
            }
        }

        // Mandatory Future Group CR footer
        Text(
            text = "©All rights reserved to Future Group CR",
            fontSize = 11.sp,
            color = Color.Gray.copy(alpha = 0.5f),
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }
}

@Composable
fun SelectCard(
    title: String,
    desc: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, BaseAzure) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) LightAzure else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selected, onClick = onClick)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, fontWeight = FontWeight.Bold, color = DeepSlate)
            }
            Text(
                text = desc,
                fontSize = 12.sp,
                color = Color.DarkGray,
                modifier = Modifier.padding(start = 36.dp, top = 4.dp)
            )
        }
    }
}
