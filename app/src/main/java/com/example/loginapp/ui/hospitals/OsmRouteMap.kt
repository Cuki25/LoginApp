package com.example.loginapp.ui.hospitals

import android.graphics.drawable.BitmapDrawable
import android.view.MotionEvent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File

/**
 * Interactive, pinch-zoomable OpenStreetMap widget displaying a hospital route
 * from STI College Global City with accurate GPS waypoints.
 *
 * Features:
 * - Pinch-to-zoom and drag gestures
 * - Polyline route with waypoint markers
 * - Re-center button to snap back to full route view
 * - Proper lifecycle management (onResume/onPause/onDetach)
 * - Touch conflict prevention with parent scrollable containers
 */
@Composable
fun OsmRouteMap(
    hospital: HospitalInfo,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Initialize OSM configuration once
    DisposableEffect(Unit) {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidTileCache = File(context.cacheDir, "osmdroid")
        }
        onDispose { }
    }

    var mapView by remember { mutableStateOf<MapView?>(null) }

    Box(modifier = modifier) {
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    // Enable Mapnik tiles (OpenStreetMap)
                    setTileSource(TileSourceFactory.MAPNIK)
                    
                    // Enable multi-touch controls for pinch-zoom
                    setMultiTouchControls(true)
                    
                    // Prevent parent scroll/sheet from intercepting map gestures
                    setOnTouchListener { v, event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                                v.parent?.requestDisallowInterceptTouchEvent(true)
                            }
                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                v.parent?.requestDisallowInterceptTouchEvent(false)
                            }
                        }
                        false // Let MapView handle the event
                    }

                    // Build route polyline and markers
                    setupRouteOverlays(hospital)

                    // Frame camera to show full route
                    post {
                        zoomToRoute(hospital.routeWaypoints)
                    }

                    mapView = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Re-center button overlay
        FilledTonalIconButton(
            onClick = {
                mapView?.zoomToRoute(hospital.routeWaypoints)
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MyLocation,
                contentDescription = "Re-center map",
                modifier = Modifier.size(20.dp)
            )
        }
    }

    // Lifecycle management
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView?.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView?.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView?.onDetach()
        }
    }
}

/**
 * Configure map overlays: polyline route + start/end markers
 */
private fun MapView.setupRouteOverlays(hospital: HospitalInfo) {
    overlays.clear()

    // Convert waypoints to GeoPoints
    val geoPoints = hospital.routeWaypoints.map { (lat, lon) ->
        GeoPoint(lat, lon)
    }

    if (geoPoints.isEmpty()) return

    // Draw polyline route
    val polyline = Polyline(this).apply {
        setPoints(geoPoints)
        outlinePaint.color = android.graphics.Color.parseColor("#1D7D4F")
        outlinePaint.strokeWidth = 10f
    }
    overlays.add(polyline)

    // Start marker (STI College)
    val startMarker = Marker(this).apply {
        position = GeoPoint(STI_CAMPUS_ORIGIN.first, STI_CAMPUS_ORIGIN.second)
        title = "STI College BGC"
        snippet = "Start"
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        
        // Try to use a default marker icon
        try {
            icon = ContextCompat.getDrawable(context, android.R.drawable.ic_menu_mylocation)
                ?.let { BitmapDrawable(context.resources, android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888)) }
        } catch (e: Exception) {
            // Use default marker if custom icon fails
        }
    }
    overlays.add(startMarker)

    // Destination marker (Hospital)
    val endMarker = Marker(this).apply {
        position = GeoPoint(hospital.latitude, hospital.longitude)
        title = hospital.name
        snippet = "${hospital.distance} • ${hospital.estimatedTime}"
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
    }
    overlays.add(endMarker)

    invalidate()
}

/**
 * Zoom map to fit all route waypoints with 35% padding
 */
private fun MapView.zoomToRoute(waypoints: List<Pair<Double, Double>>) {
    if (waypoints.isEmpty()) return

    val geoPoints = waypoints.map { (lat, lon) -> GeoPoint(lat, lon) }
    val boundingBox = BoundingBox.fromGeoPoints(geoPoints)
    val expandedBox = boundingBox.increaseByScale(1.35f)

    post {
        zoomToBoundingBox(expandedBox, false)
    }
}
