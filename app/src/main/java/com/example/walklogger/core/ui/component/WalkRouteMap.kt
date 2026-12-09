package com.example.walklogger.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.example.walklogger.R
import com.example.walklogger.core.model.Coordinates
import com.example.walklogger.core.ui.theme.AppRadius
import com.example.walklogger.core.ui.theme.AppSize
import com.example.walklogger.core.ui.theme.AppSpacing
import com.example.walklogger.core.ui.theme.AppTheme
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.RoundCap
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState

/**
 * A walk's route on a Google map, zoomed so every point shows; nothing for fewer than two points.
 * Lite mode draws the map as a still image that takes no gestures, so it can sit in a scrolling
 * screen. The map itself stays light in the dark theme, as lite mode has no colour scheme (#83).
 */
@Composable
fun WalkRouteMap(route: List<Coordinates>, modifier: Modifier = Modifier) {
    val points = remember(route) { route.map { LatLng(it.latitude, it.longitude) } }
    if (points.size < 2) return
    val description = stringResource(R.string.walk_route_map)
    val shape = RoundedCornerShape(AppRadius.xl)
    val cameraPositionState = rememberCameraPositionState()
    val padding = with(LocalDensity.current) { AppSpacing.xxl.roundToPx() }
    var isLoaded by remember { mutableStateOf(false) }
    val routeStart = AppTheme.colors.routeStart
    val routeEnd = AppTheme.colors.routeEnd
    // Lite mode ignores gradient spans, so each segment is its own polyline in an interpolated colour.
    val segments = remember(points, routeStart, routeEnd) {
        val last = (points.size - 2).coerceAtLeast(1)
        points.zipWithNext().mapIndexed { index, (from, to) ->
            listOf(from, to) to lerp(routeStart, routeEnd, index.toFloat() / last)
        }
    }
    // CameraUpdateFactory only works once the map exists, so the camera moves after it has loaded.
    LaunchedEffect(points, isLoaded) {
        if (!isLoaded) return@LaunchedEffect
        val bounds = LatLngBounds.builder().apply { points.forEach(::include) }.build()
        cameraPositionState.move(CameraUpdateFactory.newLatLngBounds(bounds, padding))
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(AppSize.mapHeight)
            .clip(shape)
            .border(1.dp, AppTheme.colors.outline, shape)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        GoogleMap(
            modifier = Modifier.matchParentSize(),
            cameraPositionState = cameraPositionState,
            googleMapOptionsFactory = {
                GoogleMapOptions().liteMode(true).mapToolbarEnabled(false)
            },
            uiSettings = MapUiSettings(mapToolbarEnabled = false, zoomControlsEnabled = false),
            // Without a click listener a lite mode map opens the Google Maps app when tapped.
            onMapClick = {},
            onMapLoaded = { isLoaded = true },
        ) {
            segments.forEach { (segment, color) ->
                // Round caps close the gaps where neighbouring segments meet at an angle.
                Polyline(
                    points = segment,
                    color = color,
                    startCap = RoundCap(),
                    endCap = RoundCap(),
                )
            }
            val outline = AppTheme.colors.routeMarkerOutline
            RouteStartMarker(position = points.first(), color = routeStart, outline = outline)
            RouteEndMarker(position = points.last(), color = routeEnd, outline = outline)
        }
    }
}

private val RouteStartMarkerSize = 16.dp
private val RouteMarkerOutlineWidth = 2.dp
private val RouteEndMarkerSize = 24.dp
private val RouteEndMarkerOutlineOffsets = listOf(-1, 0, 1).flatMap { x ->
    listOf(-1, 0, 1).map { y -> x to y }
} - (0 to 0)

// Bottom of the flag pole in ic_flag_route_end (x 200–280, y 840 of 960), so the pole stands on the
// end. The outline pads the bitmap on every side, which the anchor accounts for.
private val RouteEndMarkerAnchor = run {
    val total = RouteEndMarkerSize + RouteMarkerOutlineWidth * 2
    Offset(
        x = (RouteMarkerOutlineWidth + RouteEndMarkerSize * 0.25f) / total,
        y = (RouteMarkerOutlineWidth + RouteEndMarkerSize * 0.875f) / total,
    )
}

// Colours come in as parameters to the markers below: their content is drawn to a bitmap, so theme
// locals may not reach it. Returning true from onClick stops lite mode opening the Google Maps app.

@Composable
@GoogleMapComposable
private fun RouteStartMarker(position: LatLng, color: Color, outline: Color) {
    MarkerComposable(
        color,
        outline,
        state = rememberUpdatedMarkerState(position = position),
        anchor = Offset(0.5f, 0.5f),
        onClick = { true },
    ) {
        Box(
            modifier = Modifier
                .size(RouteStartMarkerSize)
                .background(color, CircleShape)
                .border(RouteMarkerOutlineWidth, outline, CircleShape),
        )
    }
}

// An icon has no stroke, so the outline is the flag drawn in white, shifted one outline width in
// each of the eight directions, under the coloured flag.
@Composable
@GoogleMapComposable
private fun RouteEndMarker(position: LatLng, color: Color, outline: Color) {
    MarkerComposable(
        color,
        outline,
        state = rememberUpdatedMarkerState(position = position),
        anchor = RouteEndMarkerAnchor,
        onClick = { true },
    ) {
        val flag = painterResource(R.drawable.ic_flag_route_end)
        Box(modifier = Modifier.padding(RouteMarkerOutlineWidth)) {
            RouteEndMarkerOutlineOffsets.forEach { (x, y) ->
                Icon(
                    painter = flag,
                    contentDescription = null,
                    modifier = Modifier
                        .offset(x = RouteMarkerOutlineWidth * x, y = RouteMarkerOutlineWidth * y)
                        .size(RouteEndMarkerSize),
                    tint = outline,
                )
            }
            Icon(
                painter = flag,
                contentDescription = null,
                modifier = Modifier.size(RouteEndMarkerSize),
                tint = color,
            )
        }
    }
}
