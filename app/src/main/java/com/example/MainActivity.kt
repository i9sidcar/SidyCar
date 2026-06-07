package com.example

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Start our background tick service to keep widgets automatically updated
        try {
            startService(Intent(this, ClockUpdateService::class.java))
        } catch (e: Exception) {
            e.printStackTrace()
        }

        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ComposeColor(0xFF0F0F12))
                ) { innerPadding ->
                    ChronoDashboardScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ChronoDashboardScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    
    // Core custom configuration state
    var config by remember { mutableStateOf(WidgetConfig.loadFromPrefs(context)) }

    // Auto-save configuration changes locally on any modification,
    // mirroring seamless browser-like local persistence instantly!
    LaunchedEffect(config) {
        config.saveToPrefs(context)
        // Broadcast change to widget providers for real-time live replication
        val refreshIntent = Intent(ClockWidgetProvider.ACTION_REFRESH_WIDGET).apply {
            setPackage(context.packageName)
        }
        context.sendBroadcast(refreshIntent)
    }
    
    // Ticking time for live preview inside our sandbox
    var calendarState by remember { mutableStateOf(Calendar.getInstance()) }
    
    // Update preview ticking clock every second (keeps hours/minutes/seconds perfect)
    LaunchedEffect(Unit) {
        while (true) {
            calendarState = Calendar.getInstance()
            delay(1000)
        }
    }

    // List of preconfigured presets for quick and fun styling
    val presets = listOf(
        PresetItem("Neon Ciano", "neon", WidgetConfig()),
        PresetItem("Classique Analógico", "analog", WidgetConfig.getPreset("analog")),
        PresetItem("Led Vintage", "led", WidgetConfig.getPreset("led")),
        PresetItem("Glassmorphism", "glass", WidgetConfig.getPreset("glass")),
        PresetItem("Chic Minimal", "minimal", WidgetConfig.getPreset("minimal"))
    )

    // Vibrant custom palette colors
    val colorPalette = listOf(
        ColorItem("Cyan", "#00FFFF"),
        ColorItem("Neon Pink", "#FF007F"),
        ColorItem("Lime", "#39FF14"),
        ColorItem("Sunset Gold", "#FF9500"),
        ColorItem("Ruby Red", "#FF3B30"),
        ColorItem("Amethyst Purple", "#AF52DE"),
        ColorItem("Sky Ice", "#5AC8FA"),
        ColorItem("Warm Ivory", "#FFF8E7"),
        ColorItem("Polar White", "#FFFFFF"),
        ColorItem("Steel Grey", "#8E8E93"),
        ColorItem("Subtle Olive", "#A4B196"),
        ColorItem("Carbon Slate", "#2C2C2E")
    )

    // Selected customization category: 0 = Temas, 1 = Cores, 2 = Layout, 3 = Extras
    var activeTab by remember { mutableIntStateOf(0) }
    
    // Which color property is currently being picked: "text", "glow", "bg", "border", "date"
    var activeColorTarget by remember { mutableStateOf("text") }

    // State for help dialog
    var showHelpDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .background(ComposeColor(0xFF0F0F12)) // Stylish obsidian background
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "CHRONO WIDGETS",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = ComposeColor.White
                )
                Text(
                    text = "Aesthetic Clock Customizer",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = ComposeColor.Gray,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(ComposeColor(0xFF39FF14), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sincronizado no Armazenamento Local",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = ComposeColor(0xFF39FF14)
                    )
                }
            }
            IconButton(
                onClick = { showHelpDialog = true },
                modifier = Modifier
                    .background(ComposeColor(0xFF1E1E24), CircleShape)
                    .testTag("help_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Como instalar o Widget",
                    tint = ComposeColor.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // LIVE REAL-TIME CLOCK PREVIEW CARD
        Text(
            text = "PRÉ-VISUALIZAÇÃO EM TEMPO REAL",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = ComposeColor.Gray,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        
        Spacer(modifier = Modifier.height(6.dp))

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = ComposeColor(0xFF18181C)),
            border = BorderStroke(1.dp, ComposeColor(0xFF2C2C34)),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f)
                .testTag("clock_preview_card")
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Dynamically render our custom clock onto a bitmap in real-time!
                val previewBitmap = remember(calendarState, config) {
                    WidgetDrawer.drawClockToBitmap(context, 750, 375, calendarState, config)
                }
                Image(
                    bitmap = previewBitmap.asImageBitmap(),
                    contentDescription = "Clock Sandbox Preview",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // CATEGORIES SELECTOR TABS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ComposeColor(0xFF16161C), RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val tabs = listOf("Presets", "Layout", "Cores", "Extras")
            tabs.forEachIndexed { index, title ->
                val isSelected = activeTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) ComposeColor(0xFF2F303B) else ComposeColor.Transparent)
                        .clickable { activeTab = index }
                        .padding(vertical = 10.dp)
                        .testTag("tab_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) ComposeColor.White else ComposeColor.LightGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // CONTENT DOCKED BASED ON SELECTED TAB
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ComposeColor(0xFF16161C)),
            border = BorderStroke(1.dp, ComposeColor(0xFF25252D)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                when (activeTab) {
                    // TAB 0: PRESET THEMES LIST
                    0 -> {
                        Text(
                            text = "Galeria de Temas Estéticos",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ComposeColor.White
                        )
                        Text(
                            text = "Toque em qualquer tema para aplicar instantaneamente a sua predefinição de cores, brilho e layout.",
                            fontSize = 11.sp,
                            color = ComposeColor.Gray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            presets.forEach { preset ->
                                val isCurrentTheme = config.theme == preset.themeKey
                                val themeAccentColor = when (preset.themeKey) {
                                    "led" -> ComposeColor(0xFFFF3B30)
                                    "analog" -> ComposeColor(0xFFFF9500)
                                    "glass" -> ComposeColor(0xFFFFFFFF)
                                    "minimal" -> ComposeColor(0xFF8E8E93)
                                    else -> ComposeColor(0xFF00FFFF)
                                }
                                
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isCurrentTheme) ComposeColor(0xFF222630) else ComposeColor(0xFF1B1B22)
                                    ),
                                    border = BorderStroke(
                                        width = if (isCurrentTheme) 2.dp else 1.dp,
                                        color = if (isCurrentTheme) themeAccentColor else ComposeColor(0xFF25252E)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { config = preset.widgetConfig }
                                        .testTag("preset_${preset.themeKey}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // 1. Miniature Live-Like Preview Indicator
                                        Box(
                                            modifier = Modifier
                                                .size(width = 76.dp, height = 48.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    when (preset.themeKey) {
                                                        "glass" -> ComposeColor(0x33FFFFFF)
                                                        "led" -> ComposeColor(0xFF000000)
                                                        "analog" -> ComposeColor(0xFF121214)
                                                        "minimal" -> ComposeColor(0xFF1E1E1E)
                                                        else -> ComposeColor(0xFF080D1A)
                                                    }
                                                )
                                                .border(
                                                    width = if (preset.themeKey == "minimal") 0.dp else 1.dp,
                                                    color = when (preset.themeKey) {
                                                        "glass" -> ComposeColor(0x66FFFFFF)
                                                        "led" -> ComposeColor(0xFF25252D)
                                                        "analog" -> ComposeColor(0xFF554124)
                                                        "minimal" -> ComposeColor.Transparent
                                                        else -> ComposeColor(0x4400FFFF)
                                                    },
                                                    shape = RoundedCornerShape(6.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (preset.themeKey == "analog") {
                                                Canvas(modifier = Modifier.size(24.dp)) {
                                                    val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
                                                    drawCircle(
                                                        color = themeAccentColor.copy(alpha = 0.3f),
                                                        radius = size.minDimension / 2f,
                                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                                                    )
                                                    drawCircle(color = themeAccentColor, radius = 1.5f.dp.toPx())
                                                    drawLine(
                                                        color = ComposeColor.White,
                                                        start = center,
                                                        end = androidx.compose.ui.geometry.Offset(center.x + 4.dp.toPx(), center.y - 4.dp.toPx()),
                                                        strokeWidth = 1.5f.dp.toPx()
                                                    )
                                                    drawLine(
                                                        color = themeAccentColor,
                                                        start = center,
                                                        end = androidx.compose.ui.geometry.Offset(center.x + 7.dp.toPx(), center.y + 1.dp.toPx()),
                                                        strokeWidth = 1.dp.toPx()
                                                    )
                                                }
                                            } else {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(
                                                        text = "12:00",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = if (preset.themeKey == "minimal") ComposeColor.White else themeAccentColor,
                                                        fontFamily = if (preset.themeKey == "led") FontFamily.Monospace else FontFamily.Default,
                                                        letterSpacing = if (preset.themeKey == "led") 0.5.sp else 0.sp
                                                    )
                                                }
                                            }
                                        }

                                        // 2. Info Description Text Column
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = preset.name,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ComposeColor.White
                                                )
                                                if (isCurrentTheme) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .background(themeAccentColor, CircleShape)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = when (preset.themeKey) {
                                                    "neon" -> "Display ciano neon pulsante moderno e brilhante."
                                                    "analog" -> "Mostrador analógico circular refinado em ouro metálico."
                                                    "led" -> "Tipografia nostálgica estilo segmentada vermelha anos 80."
                                                    "glass" -> "Vidro esmerilhado iOS translúcido com sombreado fino."
                                                    "minimal" -> "Design super clean com tipografia encorpada e leve."
                                                    else -> "Aparência customizada para a tela inicial."
                                                },
                                                fontSize = 10.sp,
                                                color = ComposeColor.Gray,
                                                lineHeight = 13.sp
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            
                                            // 3. Mini visual metadata tags
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                val tags = when (preset.themeKey) {
                                                    "neon" -> listOf("Glow Ciano", "Cyberpunk")
                                                    "analog" -> listOf("Ouro", "Realista")
                                                    "led" -> listOf("Retro 80s", "LCD Segment")
                                                    "glass" -> listOf("iOS Vidro", "Opaco")
                                                    "minimal" -> listOf("Monocromo", "Limpo")
                                                    else -> listOf("Personalizado")
                                                }
                                                tags.forEach { tag ->
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(ComposeColor(0xFF272733))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = tag,
                                                            fontSize = 8.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isCurrentTheme) themeAccentColor.copy(alpha = 0.9f) else ComposeColor.Gray
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // 4. End element selection icon
                                        Icon(
                                            imageVector = if (isCurrentTheme) Icons.Default.Check else Icons.Default.Add,
                                            contentDescription = if (isCurrentTheme) "Ativo" else "Selecionar",
                                            tint = if (isCurrentTheme) themeAccentColor else ComposeColor.DarkGray,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // TAB 1: CORE LAYOUT SETTINGS
                    1 -> {
                        Text(
                            text = "Estrutura do Relógio",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ComposeColor.White
                        )
                        
                        Spacer(modifier = Modifier.height(12.dp))

                        // Base clock layout selection card
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { config = config.copy(theme = "neon") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (config.theme != "analog") ComposeColor(0xFF2D2E38) else ComposeColor(0xFF22222B)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("layout_digital_button")
                            ) {
                                Icon(Icons.Default.Build, contentDescription = null, tint = ComposeColor.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Digital")
                            }

                            Button(
                                onClick = { config = config.copy(theme = "analog") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (config.theme == "analog") ComposeColor(0xFF2D2E38) else ComposeColor(0xFF22222B)
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("layout_analog_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = ComposeColor.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Analógico")
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Rounding corners
                        Text(
                            text = "Arredondamento: ${config.cornerRadius.toInt()}dp",
                            fontSize = 12.sp,
                            color = ComposeColor.LightGray
                        )
                        Slider(
                            value = config.cornerRadius,
                            onValueChange = { config = config.copy(cornerRadius = it) },
                            valueRange = 0f..40f,
                            colors = SliderDefaults.colors(
                                thumbColor = ComposeColor.White,
                                activeTrackColor = ComposeColor(0xFF00FFFF)
                            ),
                            modifier = Modifier.testTag("rounding_slider")
                        )

                        // Outline thinness
                        Text(
                            text = "Espessura da Borda: ${"%.1f".format(config.borderWidth)}dp",
                            fontSize = 12.sp,
                            color = ComposeColor.LightGray
                        )
                        Slider(
                            value = config.borderWidth,
                            onValueChange = { config = config.copy(borderWidth = it) },
                            valueRange = 0f..5f,
                            colors = SliderDefaults.colors(
                                thumbColor = ComposeColor.White,
                                activeTrackColor = ComposeColor(0xFF00FFFF)
                            ),
                            modifier = Modifier.testTag("border_width_slider")
                        )

                        // Glow strength (for neon text effect)
                        if (config.theme != "minimal") {
                            Text(
                                text = "Intensidade do Brilho: ${config.glowRadius.toInt()}px",
                                fontSize = 12.sp,
                                color = ComposeColor.LightGray
                            )
                            Slider(
                                value = config.glowRadius,
                                onValueChange = { config = config.copy(glowRadius = it) },
                                valueRange = 0f..25f,
                                colors = SliderDefaults.colors(
                                    thumbColor = ComposeColor.White,
                                    activeTrackColor = ComposeColor(0xFF00FFFF)
                                ),
                                modifier = Modifier.testTag("glow_slider")
                            )
                        }
                    }

                    // TAB 2: ADVANCED COLOR PICKING SANDBOX
                    2 -> {
                        Text(
                            text = "Colorir Elementos do Relógio",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ComposeColor.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Toque na categoria abaixo e selecione a cor na barra:",
                            fontSize = 11.sp,
                            color = ComposeColor.Gray
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Row selection to target colors: Text, Glow, Background or Border
                        val paintTargets = listOf(
                            ColorTargetItem("Relógio", "text", config.textColor),
                            ColorTargetItem("Brilho", "glow", config.glowColor),
                            ColorTargetItem("Fundo", "bg", config.backgroundColor),
                            ColorTargetItem("Borda", "border", config.borderColor),
                            ColorTargetItem("Data/Label", "date", config.dateColor)
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            paintTargets.forEach { item ->
                                val isActive = activeColorTarget == item.key
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isActive) ComposeColor(0xFF2D2E38) else ComposeColor.Transparent)
                                        .clickable { activeColorTarget = item.key }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .background(
                                                    ComposeColor(
                                                        android.graphics.Color.parseColor(
                                                            if (item.hexValue.length == 9) "#" + item.hexValue.takeLast(6) else item.hexValue
                                                        )
                                                    ), CircleShape
                                                )
                                                .border(
                                                    1.dp,
                                                    ComposeColor.White.copy(alpha = 0.5f),
                                                    CircleShape
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = item.label,
                                            color = if (isActive) ComposeColor.White else ComposeColor.LightGray,
                                            fontSize = 13.sp,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                    if (isActive) {
                                        Text(
                                            text = "EDITANDO",
                                            color = ComposeColor(0xFF00FFFF),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // HORIZONTAL COLOR PALETTE PALETTE
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(colorPalette) { cp ->
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(ComposeColor(android.graphics.Color.parseColor(cp.hex)))
                                        .border(2.dp, ComposeColor.White.copy(alpha = 0.8f), CircleShape)
                                        .clickable {
                                            // Assign picked color to targeted layer property
                                            when (activeColorTarget) {
                                                "text" -> config = config.copy(textColor = cp.hex)
                                                "glow" -> config = config.copy(glowColor = cp.hex)
                                                "bg" -> {
                                                    // Preserve existing opacity for backgrounds while changing rgb
                                                    val alphaPart =
                                                        if (config.backgroundColor.length == 9) config.backgroundColor.take(
                                                            3
                                                        ) else "#44"
                                                    config =
                                                        config.copy(backgroundColor = alphaPart + cp.hex.removePrefix("#"))
                                                }

                                                "border" -> {
                                                    val alphaPart =
                                                        if (config.borderColor.length == 9) config.borderColor.take(
                                                            3
                                                        ) else "#88"
                                                    config =
                                                        config.copy(borderColor = alphaPart + cp.hex.removePrefix("#"))
                                                }

                                                "date" -> config = config.copy(dateColor = cp.hex)
                                            }
                                        }
                                        .testTag("color_${cp.name}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // BACKGROUND ALPHA TRANSPARENCY
                        Text(
                            text = "Opacidade do Fundo",
                            fontSize = 12.sp,
                            color = ComposeColor.LightGray
                        )
                        val opacityValue = remember(config.backgroundColor) {
                            val hexVal = config.backgroundColor.removePrefix("#")
                            if (hexVal.length == 8) {
                                hexVal.substring(0, 2).toInt(16) / 255f
                            } else {
                                0.3f
                            }
                        }
                        Slider(
                            value = opacityValue,
                            onValueChange = { op ->
                                val opInt = (op * 255).toInt()
                                val opHex = String.format("%02X", opInt)
                                val rgbHex = if (config.backgroundColor.length == 9) {
                                    config.backgroundColor.takeLast(6)
                                } else {
                                    config.backgroundColor.removePrefix("#")
                                }
                                config = config.copy(backgroundColor = "#$opHex$rgbHex")
                            },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = ComposeColor.White,
                                activeTrackColor = ComposeColor(0xFF00FFFF)
                            ),
                            modifier = Modifier.testTag("opacity_slider")
                        )
                    }

                    // TAB 3: TOGGLES AND CUSTOM TEXT
                    3 -> {
                        Text(
                            text = "Configurações Extras",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = ComposeColor.White
                        )
                        
                        Spacer(modifier = Modifier.height(10.dp))

                        // Custom label input
                        OutlinedTextField(
                            value = config.customLabel,
                            onValueChange = { config = config.copy(customLabel = it) },
                            label = { Text("Texto/Etiqueta Personalizado(a)", color = ComposeColor.LightGray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = ComposeColor.White,
                                unfocusedTextColor = ComposeColor.White,
                                focusedBorderColor = ComposeColor(0xFF00FFFF),
                                unfocusedBorderColor = ComposeColor.DarkGray
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_label_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Show Date Toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Mostrar Data", color = ComposeColor.White, fontSize = 13.sp)
                            Switch(
                                checked = config.showDate,
                                onCheckedChange = { config = config.copy(showDate = it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = ComposeColor(0xFF00FFFF)),
                                modifier = Modifier.testTag("toggle_date")
                            )
                        }

                        if (config.showDate) {
                            Spacer(modifier = Modifier.height(6.dp))
                            // Format selector dropdown alternatives (using visual row button clicks for supreme visual stability)
                            Text("Estilo de Data:", color = ComposeColor.Gray, fontSize = 11.sp)
                            
                            val dateFormats = listOf(
                                "EEE, d MMM" to "Seg, 7 Jun",
                                "d/M/yyyy" to "07/06/2026",
                                "d 'de' MMMM" to "7 de Junho",
                                "yyyy-MM-dd" to "2026-06-07"
                            )
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                dateFormats.forEach { item ->
                                    val isSelected = config.dateFormat == item.first
                                    Card(
                                        shape = RoundedCornerShape(8.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelected) ComposeColor(0xFF2D2E38) else ComposeColor(0xFF22222B)
                                        ),
                                        border = BorderStroke(1.dp, if (isSelected) ComposeColor(0xFF00FFFF) else ComposeColor.Transparent),
                                        modifier = Modifier
                                            .clickable { config = config.copy(dateFormat = item.first) }
                                            .padding(2.dp)
                                            .testTag("date_format_${item.first}")
                                    ) {
                                        Text(
                                            text = item.second,
                                            fontSize = 11.sp,
                                            color = ComposeColor.White,
                                            modifier = Modifier.padding(8.dp)
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = ComposeColor(0xFF2A2A35), modifier = Modifier.padding(vertical = 8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Mostrar Bateria 🔋", color = ComposeColor.White, fontSize = 13.sp)
                            Switch(
                                checked = config.showBattery,
                                onCheckedChange = { config = config.copy(showBattery = it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = ComposeColor(0xFF00FFFF)),
                                modifier = Modifier.testTag("toggle_battery")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Mostrar Próximo Alarme ⏰", color = ComposeColor.White, fontSize = 13.sp)
                            Switch(
                                checked = config.showAlarm,
                                onCheckedChange = { config = config.copy(showAlarm = it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = ComposeColor(0xFF00FFFF)),
                                modifier = Modifier.testTag("toggle_alarm")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Formato de 24 Horas", color = ComposeColor.White, fontSize = 13.sp)
                            Switch(
                                checked = config.use24Hour,
                                onCheckedChange = { config = config.copy(use24Hour = it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = ComposeColor(0xFF00FFFF)),
                                modifier = Modifier.testTag("toggle_24h")
                            )
                        }

                        HorizontalDivider(color = ComposeColor(0xFF2A2A35), modifier = Modifier.padding(vertical = 8.dp))

                        // Click action picker
                        Text("Ao Clicar no Widget da Tela Inicial:", color = ComposeColor.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        
                        Spacer(modifier = Modifier.height(8.dp))

                        val actionsList = listOf(
                            "OPEN_APP" to "Abrir este App",
                            "OPEN_ALARM" to "Abrir Alarmes",
                            "OPEN_CALENDAR" to "Abrir Calendário"
                        )
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            actionsList.forEach { valAction ->
                                val isSelected = config.clickAction == valAction.first
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) ComposeColor(0xFF2D2E38) else ComposeColor(0xFF22222B))
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) ComposeColor(0xFF00FFFF) else ComposeColor.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { config = config.copy(clickAction = valAction.first) }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = valAction.second,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) ComposeColor.White else ComposeColor.Gray,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // CENTRAL ACTION BUTTON: SAVE AND RELOAD ACTIVE WIDGETS
        Button(
            onClick = {
                // Save globally
                config.saveToPrefs(context)
                
                // Immediately broadcast to refresh any active widgets!
                val refreshIntent = Intent(ClockWidgetProvider.ACTION_REFRESH_WIDGET).apply {
                    setPackage(context.packageName)
                }
                context.sendBroadcast(refreshIntent)

                Toast.makeText(context, "Configurações Aplicadas aos Widgets com Sucesso! ⏰", Toast.LENGTH_LONG).show()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = ComposeColor(0xFF00FFFF),
                contentColor = ComposeColor.Black
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("save_and_apply_button")
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = ComposeColor.Black,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "SALVAR E APLICAR NOS WIDGETS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // QUICK GUIDE SECTION (INSET GRAPHIC LOOK)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = ComposeColor(0xFF131317)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = ComposeColor(0xFF00FFFF),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Tem widgets de relógio na tela inicial?",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ComposeColor.White
                    )
                    Text(
                        text = "Eles se atualizarão instantaneamente com todas as suas novas customizações ao clicar no botão acima!",
                        fontSize = 11.sp,
                        color = ComposeColor.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // MODERN MATERIAL 3 HOW-TO-ADD DIALOG
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = {
                Text(
                    text = "Como adicionar o Widget",
                    fontWeight = FontWeight.Bold,
                    color = ComposeColor.White
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Siga estes passos simples para adicionar o Chrono Widget à sua tela inicial:",
                        color = ComposeColor.LightGray,
                        fontSize = 13.sp
                    )
                    
                    val stepsList = listOf(
                        "1. Vá para a tela inicial do seu celular.",
                        "2. Pressione e segure o dedo em qualquer espaço vazio.",
                        "3. Toque na opção 'Widgets' ou 'Adicionar widget'.",
                        "4. Procure e selecione 'Chrono Widgets' na lista.",
                        "5. Toque e solte o widget na posição desejada.",
                        "6. Você pode redimensionar segurando as bordas!"
                    )
                    
                    stepsList.forEach { stepText ->
                        Text(
                            text = stepText,
                            fontSize = 13.sp,
                            color = ComposeColor.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showHelpDialog = false },
                    modifier = Modifier.testTag("help_confirm_button")
                ) {
                    Text("Entendi!", color = ComposeColor(0xFF00FFFF), fontWeight = FontWeight.Bold)
                }
            },
            containerColor = ComposeColor(0xFF1A1A22),
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// Simple layout holders/wrappers for state arrays
data class ColorItem(val name: String, val hex: String)
data class PresetItem(val name: String, val themeKey: String, val widgetConfig: WidgetConfig)
data class ColorTargetItem(val label: String, val key: String, val hexValue: String)
