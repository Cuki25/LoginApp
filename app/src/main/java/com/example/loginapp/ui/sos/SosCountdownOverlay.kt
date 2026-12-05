package com.example.loginapp.ui.sos

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.loginapp.ui.theme.AppLanguage
import com.example.loginapp.ui.theme.SosS
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SosRed = Color(0xFFE53935)

@Composable
fun SosCountdownOverlay(
    lang:         AppLanguage,
    onCancelled:  () -> Unit,
    onTimerDone:  () -> Unit
) {
    val context = LocalContext.current
    val scope   = rememberCoroutineScope()

    var secondsLeft  by remember { mutableIntStateOf(5) }
    var cancelled    by remember { mutableStateOf(false) }

    // Animated ring progress (5 → 0)
    val progress by animateFloatAsState(
        targetValue   = secondsLeft / 5f,
        animationSpec = tween(900, easing = LinearEasing),
        label         = "countdown"
    )

    // Swipe-to-cancel thumb offset (0..1)
    var thumbFraction by remember { mutableFloatStateOf(0f) }

    // Countdown effect
    LaunchedEffect(Unit) {
        repeat(5) { i ->
            if (cancelled) return@LaunchedEffect
            tickHaptic(context)
            delay(1000)
            if (!cancelled) secondsLeft = 4 - i
        }
        if (!cancelled) onTimerDone()
    }

    Dialog(
        onDismissRequest = {},
        properties       = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress      = false,
            dismissOnClickOutside   = false
        )
    ) {
        Box(
            modifier         = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier            = Modifier.padding(32.dp)
            ) {
                // ── Circular countdown ────────────────────────────────────────
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(180.dp)) {
                    CircularProgressIndicator(
                        progress          = { progress },
                        modifier          = Modifier.fillMaxSize(),
                        color             = SosRed,
                        trackColor        = Color.White.copy(alpha = 0.15f),
                        strokeWidth       = 10.dp
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$secondsLeft",
                            fontSize   = 72.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color.White)
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    SosS.countdownTitle(lang, secondsLeft),
                    fontSize  = 15.sp,
                    color     = Color.White,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 22.sp
                )

                Spacer(Modifier.height(40.dp))

                // ── Swipe-to-cancel track ─────────────────────────────────────
                Text(SosS.countdownCancel(lang),
                    fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                Spacer(Modifier.height(8.dp))

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val trackWidthPx = constraints.maxWidth.toFloat()
                    val thumbDiameter = 56.dp

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(30.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (thumbFraction >= 0.80f) {
                                            cancelled = true
                                            onCancelled()
                                        } else {
                                            scope.launch {
                                                // Spring back to start
                                                val start = thumbFraction
                                                val steps = 20
                                                repeat(steps) { step ->
                                                    thumbFraction = start * (1f - (step + 1f) / steps)
                                                    delay(16)
                                                }
                                                thumbFraction = 0f
                                            }
                                        }
                                    }
                                ) { _, drag ->
                                    val newFraction = (thumbFraction + drag / trackWidthPx).coerceIn(0f, 1f)
                                    thumbFraction = newFraction
                                }
                            }
                    ) {
                        // Track hint text
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(SosS.countdownHint(lang),
                                fontSize = 12.sp, color = Color.White.copy(alpha = 0.4f))
                        }

                        // Draggable thumb
                        val thumbOffsetFraction = thumbFraction.coerceIn(0f, 0.85f)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .aspectRatio(1f)
                                .offset(
                                    x = with(LocalContext.current) {
                                        (thumbOffsetFraction * (trackWidthPx - with(this) {
                                            thumbDiameter.value * resources.displayMetrics.density
                                        })).dp / resources.displayMetrics.density
                                    }
                                )
                                .clip(CircleShape)
                                .background(SosRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Close, null, tint = Color.White,
                                modifier = Modifier.size(24.dp))
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                TextButton(onClick = { cancelled = true; onCancelled() }) {
                    Text(SosS.slideBack(lang).replace("Back", "Cancel").replace("Bumalik", "Kanselahin"),
                        color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp)
                }
            }
        }
    }
}

private fun tickHaptic(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val v = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                v.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
            else v.vibrate(40)
        }
    } catch (_: Exception) {}
}
