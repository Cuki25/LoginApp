package com.example.loginapp.ui.firstaid

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Displays a step illustration for [guideId] and 1-based [stepNumber].
 *
 * First checks for two-frame animation files: `step_<guideId>_<stepNumber>_1` and `_2`.
 * If both exist, alternates between them with a crossfade animation every 1.8 seconds.
 * Otherwise, looks for a single-frame file: `step_<guideId>_<stepNumber>`.
 * The entire box is hidden when no image files exist.
 */
@Composable
fun StepVisualCard(guideId: String, stepNumber: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    
    // Check for two-frame animation files
    val frame1Id = context.resources.getIdentifier(
        "step_${guideId.lowercase()}_${stepNumber}_1", 
        "drawable", 
        context.packageName
    )
    val frame2Id = context.resources.getIdentifier(
        "step_${guideId.lowercase()}_${stepNumber}_2", 
        "drawable", 
        context.packageName
    )
    
    // Check for single-frame file
    val singleFrameId = context.resources.getIdentifier(
        "step_${guideId.lowercase()}_$stepNumber", 
        "drawable", 
        context.packageName
    )
    
    // Two-frame animation logic
    if (frame1Id != 0 && frame2Id != 0) {
        var showSecondFrame by remember(frame1Id, frame2Id) { mutableStateOf(false) }
        
        LaunchedEffect(frame1Id, frame2Id) {
            while (true) {
                delay(1800L)
                showSecondFrame = !showSecondFrame
            }
        }
        
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Crossfade(
                targetState = showSecondFrame,
                animationSpec = tween(500),
                label = "stepFrameCrossfade",
                modifier = Modifier.fillMaxSize()
            ) { isSecondFrame ->
                androidx.compose.foundation.Image(
                    painter = painterResource(id = if (isSecondFrame) frame2Id else frame1Id),
                    contentDescription = "Step $stepNumber illustration frame ${if (isSecondFrame) 2 else 1} for $guideId",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            
            // Frame indicator badge in top-right corner
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (showSecondFrame) "2 / 2" else "1 / 2",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }
    }
    // Single-frame image
    else if (singleFrameId != 0) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(id = singleFrameId),
                contentDescription = "Step $stepNumber illustration for $guideId",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
    // If no images exist, render nothing (no placeholder box)
}

/** Alias kept for existing call sites in FirstAidModuleScreen. */
@Composable
fun StepIllustrationCanvas(moduleId: String, stepIndex: Int, modifier: Modifier = Modifier) =
    StepVisualCard(guideId = moduleId, stepNumber = stepIndex + 1, modifier = modifier)
