package tj.soni.turbomode

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

private val Background = Color(0xFF080A10)
private val Panel = Color(0xCC171C29)
private val Red = Color(0xFFFF304F)
private val White = Color(0xFFF5F5F5)
private val Gray = Color(0xFF9299A8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.rgb(9, 11, 16)
        window.navigationBarColor = android.graphics.Color.rgb(9, 11, 16)

        setContent {
            TurboApp()
        }
    }
}

@Composable
fun NeonBackground(): Brush {
    val transition = rememberInfiniteTransition(label = "neonBackground")

    val glow by transition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "neonGlow"
    )

    return Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFF1744).copy(alpha = glow),
            Color(0xFF10101A),
            Color(0xFF080A10)
        )
    )
}

@Composable
fun PulseLogo() {
    val transition = rememberInfiniteTransition(label = "logoPulse")

    val scale by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoScale"
    )

    Text(
        "TURBOMODE",
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        color = Red,
        fontSize = 32.sp,
        fontWeight = FontWeight.Black
    )
}

@Composable
fun TurboApp() {
    val context = LocalContext.current

    var keepScreen by remember { mutableStateOf(false) }
    var brightness by remember { mutableFloatStateOf(1f) }
    var gamingMode by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }

    fun setGamingMode(enabled: Boolean) {
        gamingMode = enabled
        keepScreen = enabled
        brightness = if (enabled) 1f else 0.7f

        val activity = context as? Activity
        activity?.window?.let { window ->
            if (enabled) {
                window.addFlags(
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                )
            } else {
                window.clearFlags(
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                )
            }

            val params = window.attributes
            params.screenBrightness = brightness
            window.attributes = params
        }

        message = if (enabled) {
            "GAMING MODE фаъол шуд."
        } else {
            "GAMING MODE хомӯш шуд."
        }
    }

    val activityManager = context.getSystemService(
        Context.ACTIVITY_SERVICE
    ) as ActivityManager

    val memory = ActivityManager.MemoryInfo()
    activityManager.getMemoryInfo(memory)

    val totalRam = memory.totalMem / (1024.0 * 1024 * 1024)
    val freeRam = memory.availMem / (1024.0 * 1024 * 1024)
    val usedRam = totalRam - freeRam

    val connectivity = context.getSystemService(
        Context.CONNECTIVITY_SERVICE
    ) as ConnectivityManager

    val capabilities = connectivity.getNetworkCapabilities(
        connectivity.activeNetwork
    )

    val online =
        capabilities?.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) == true &&
        capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_VALIDATED
        )

    fun launchGame(packageName: String) {
        try {
            val intent = context.packageManager
                .getLaunchIntentForPackage(packageName)

            if (intent != null) {
                context.startActivity(intent)
            } else {
                message = "Ин бозӣ насб нашудааст."
            }
        } catch (e: Exception) {
            message = "Кушодани бозӣ имкон надод."
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Red,
            background = Background,
            surface = Panel
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    NeonBackground()
                )
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {

            PulseLogo()

            Text(
                "ULTIMATE GAMING CONTROL",
                color = Gray,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(25.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(
                    1.dp,
                    Color.White.copy(alpha = 0.10f)
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 7.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "PERFORMANCE CENTER",
                        color = Gray,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "TURBO READY",
                        color = Red,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        "HONOR • KIRIN 710A",
                        color = White,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(15.dp))

                    val animatedGamingColor by animateColorAsState(
                        targetValue = if (gamingMode) Color(0xFF238636) else Red,
                        animationSpec = tween(durationMillis = 650),
                        label = "gamingModeColor"
                    )

                    Button(
                        onClick = {
                            setGamingMode(!gamingMode)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = animatedGamingColor
                        )
                    ) {
                        Text(
                            if (gamingMode) "GAMING MODE: ACTIVE" else "ACTIVATE GAMING MODE",
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(Modifier.height(15.dp))

                    Button(
                        onClick = {
                            activityManager.getMemoryInfo(memory)
                            message = "Санҷиши система анҷом ёфт."
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Red
                        )
                    ) {
                        Text("RUN SYSTEM CHECK")
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            Text(
                "SYSTEM MONITOR",
                color = White,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MonitorCard(
                    "RAM USED",
                    String.format(Locale.US, "%.2f GB", usedRam),
                    Modifier.weight(1f),
                    gamingMode = gamingMode
                )

                MonitorCard(
                    "RAM FREE",
                    String.format(Locale.US, "%.2f GB", freeRam),
                    Modifier.weight(1f),
                    gamingMode = gamingMode
                )
            }

            Spacer(Modifier.height(10.dp))

            MonitorCard(
                "INTERNET STATUS",
                if (online) "CONNECTED" else "NO CONNECTION",
                Modifier.fillMaxWidth(),
                gamingMode = gamingMode
            )

            Spacer(Modifier.height(22.dp))

            Text(
                "SELECT YOUR GAME",
                color = White,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            GameButton("FREE FIRE") {
                launchGame("com.dts.freefireth")
            }

            Spacer(Modifier.height(10.dp))

            GameButton("FREE FIRE MAX") {
                launchGame("com.dts.freefiremax")
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "FLOATING GAMING MENU",
                color = White,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    if (android.provider.Settings.canDrawOverlays(context)) {
                        context.startService(
                            Intent(context, FloatingMenuService::class.java)
                        )
                        message = "Floating Menu фаъол шуд."
                    } else {
                        message = "Барои фаъол кардан иҷозати Display over other apps лозим аст."
                        context.startActivity(
                            Intent(
                                android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                android.net.Uri.parse("package:" + context.packageName)
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Red
                )
            ) {
                Text("ACTIVATE FLOATING MENU")
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "GAMING TOOLS",
                color = White,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            Card(
                border = BorderStroke(
                    1.dp,
                    Color.White.copy(alpha = 0.10f)
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 7.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "KEEP SCREEN ON",
                                color = White
                            )
                            Text(
                                "Ҳангоми бозӣ экран хомӯш нашавад",
                                color = Gray,
                                fontSize = 11.sp
                            )
                        }

                        Switch(
                            checked = keepScreen,
                            onCheckedChange = {
                                keepScreen = it

                                val activity = context as? Activity

                                if (it) {
                                    activity?.window?.addFlags(
                                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                                    )
                                } else {
                                    activity?.window?.clearFlags(
                                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                                    )
                                }
                            }
                        )
                    }

                    HorizontalDivider(
                        color = Gray.copy(alpha = 0.2f)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "SCREEN BRIGHTNESS",
                        color = White
                    )

                    Slider(
                        value = brightness,
                        onValueChange = {
                            brightness = it

                            val activity = context as? Activity
                            activity?.window?.let { window ->
                                val params = window.attributes
                                params.screenBrightness = it
                                window.attributes = params
                            }
                        },
                        valueRange = 0.1f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = Red,
                            activeTrackColor = Red
                        )
                    )

                    HorizontalDivider(
                        color = Gray.copy(alpha = 0.2f)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "SCREEN PINNING",
                        color = White,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Free Fire-ро дар экран нигоҳ дор, то тасодуфан аз бозӣ набароӣ.",
                        color = Gray,
                        fontSize = 11.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            message = "1. Танзимоти Screen Pinning-ро фаъол кун.\n\n2. Free Fire-ро кушо.\n\n3. Recent Apps-ро пахш кун.\n\n4. Нишонаи Free Fire-ро интихоб карда, Pin this app-ро пахш кун.\n\nБарои баромадан аз Pinning, тугмаҳои Back ва Recent Apps-ро якҷоя нигоҳ дор."
                            try {
                                context.startActivity(
                                    Intent(Settings.ACTION_SECURITY_SETTINGS)
                                )
                            } catch (e: Exception) {
                                message = "Танзимоти Screen Pinning-ро аз Settings дастӣ ҷустуҷӯ кун."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("OPEN SCREEN PINNING SETTINGS")
                    }

                    HorizontalDivider(
                        color = Gray.copy(alpha = 0.2f)
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "DO NOT DISTURB",
                        color = White
                    )

                    Text(
                        "Барои иҷозати DND танзимоти Android-ро кушо.",
                        color = Gray,
                        fontSize = 11.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            try {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS
                                    )
                                )
                            } catch (e: Exception) {
                                message = "Танзимоти DND дастрас нест."
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("OPEN DND SETTINGS")
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            Text(
                "TURBOMODE v1.0",
                color = Gray,
                fontSize = 11.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Text(
                "POWERED BY SONI DEV",
                color = Red,
                fontSize = 10.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(20.dp))
        }
    }

    if (message.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { message = "" },
            title = {
                Text("TURBOMODE")
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(onClick = { message = "" }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun MonitorCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    gamingMode: Boolean = false
) {
    val animatedBorderColor by animateColorAsState(
        targetValue = if (gamingMode) {
            Red.copy(alpha = 0.65f)
        } else {
            Color.White.copy(alpha = 0.12f)
        },
        animationSpec = tween(700),
        label = "monitorNeonBorder"
    )

    AnimatedVisibility(
        visible = true,
        modifier = modifier,
        enter = fadeIn(
            animationSpec = tween(650)
        ) + expandVertically(
            animationSpec = tween(650)
        )
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(
                1.dp,
                animatedBorderColor
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = Panel
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    title,
                    color = Gray,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    value,
                    color = Red,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun GameButton(
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
                    1.dp,
                    Color.White.copy(alpha = 0.10f)
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 7.dp
                ),
                colors = CardDefaults.cardColors(
            containerColor = Panel
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                color = White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Red
                )
            ) {
                Text("PLAY")
            }
        }
    }
}
