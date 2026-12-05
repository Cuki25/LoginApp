package com.example.loginapp.ui.firstaid

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Displays a step illustration for [guideId] and 1-based [stepNumber].
 *
 * Looks for a drawable named `step_<guideId>_<stepNumber>` (e.g. `step_bleeding_1`).
 * Drop PNG/WebP files into `app/src/main/res/drawable/` and rebuild — placeholders
 * disappear automatically when a matching file is present.
 */
@Composable
fun StepVisualCard(guideId: String, stepNumber: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val resName = "step_${guideId.lowercase()}_$stepNumber"
    val resId   = context.resources.getIdentifier(resName, "drawable", context.packageName)

    Box(
        modifier         = modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (resId != 0) {
            androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
                androidx.compose.foundation.Image(
                    painter            = painterResource(id = resId),
                    contentDescription = "Step $stepNumber illustration for $guideId",
                    contentScale       = ContentScale.Fit,
                    modifier           = Modifier.fillMaxSize()
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier            = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector        = Icons.Filled.AddPhotoAlternate,
                    contentDescription = null,
                    tint               = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier           = Modifier.size(32.dp)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text       = "Add image: $resName.png",
                    fontSize   = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color      = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    textAlign  = TextAlign.Center
                )
            }
        }
    }
}

/** Alias kept for existing call sites in FirstAidModuleScreen. */
@Composable
fun StepIllustrationCanvas(moduleId: String, stepIndex: Int, modifier: Modifier = Modifier) =
    StepVisualCard(guideId = moduleId, stepNumber = stepIndex + 1, modifier = modifier)
