package com.systempulse.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import com.systempulse.app.BuildConfig
import com.systempulse.app.R
import com.systempulse.app.data.model.SpeedTestResult
import com.systempulse.app.ui.MainViewModel
import com.systempulse.app.ui.theme.AmberWarning
import com.systempulse.app.ui.theme.CrimsonAlert
import com.systempulse.app.ui.theme.CyberGreen
import com.systempulse.app.ui.theme.DarkBackground
import com.systempulse.app.ui.theme.DarkSurface
import com.systempulse.app.ui.theme.DarkSurfaceVariant
import com.systempulse.app.ui.theme.NeonCyan
import com.systempulse.app.ui.theme.TextMuted
import com.systempulse.app.ui.theme.TextPrimary
import java.util.Locale
import kotlin.math.max

@Composable
fun CoverageMapScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val communityTests by viewModel.communityMapTests.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val filteredTests = communityTests.filter {
        it.ispInfo.ispName.contains(searchQuery, ignoreCase = true) ||
                it.location?.city?.contains(searchQuery, ignoreCase = true) == true
    }
    val located = filteredTests.filter { it.location?.let { l -> l.latitude != 0.0 || l.longitude != 0.0 } == true }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Search & Filter Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Filter by ISP or city", color = TextMuted, fontSize = 13.sp, maxLines = 1) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = NeonCyan,
                    modifier = Modifier.size(20.dp)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = DarkSurfaceVariant,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface
            ),
            singleLine = true
        )

        // Map View Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(DarkSurface)
        ) {
            if (BuildConfig.HAS_MAPS_KEY) {
                TestsGoogleMap(located)
            } else {
                CoverageRadar(located)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val summary = located.takeIf { it.isNotEmpty() }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryTile("Tests", "${filteredTests.size}", NeonCyan, Modifier.weight(1f))
            SummaryTile(
                "Avg down",
                filteredTests.takeIf { it.isNotEmpty() }?.let { fmt(it.map { t -> t.metrics.downloadMbps }.average()) } ?: "--",
                CyberGreen,
                Modifier.weight(1f)
            )
            SummaryTile(
                "Area",
                summary?.first()?.location?.geohash?.take(5)?.ifEmpty { null } ?: "--",
                AmberWarning,
                Modifier.weight(1f)
            )
        }

        Text(
            text = "RECENT TESTS",
            color = TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)
        )

        if (communityTests.isEmpty()) {
            Image(
                painter = painterResource(R.drawable.img_empty_coverage),
                contentDescription = null,
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 8.dp)
                    .size(120.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }

        if (filteredTests.isEmpty()) {
            Text(
                text = if (communityTests.isEmpty()) "Run a Pulse test to add your first coverage point."
                else "No tests match \"$searchQuery\".",
                color = TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredTests, key = { it.testId }) { test ->
                IspBenchmarkRow(test = test)
            }
        }
    }
}

@Composable
private fun TestsGoogleMap(tests: List<SpeedTestResult>) {
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(0.0, 0.0), 1f)
    }
    val focus = tests.firstOrNull()?.location
    LaunchedEffect(focus?.latitude, focus?.longitude) {
        if (focus != null) {
            cameraPositionState.move(CameraUpdateFactory.newLatLngZoom(LatLng(focus.latitude, focus.longitude), 12f))
        }
    }
    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        uiSettings = MapUiSettings(zoomControlsEnabled = false, compassEnabled = true)
    ) {
        tests.forEach { test ->
            val loc = test.location ?: return@forEach
            Marker(
                state = rememberMarkerState(key = test.testId, position = LatLng(loc.latitude, loc.longitude)),
                title = "${test.ispInfo.ispName}: ${fmt(test.metrics.downloadMbps)} Mbps",
                snippet = "Ping: ${test.metrics.pingMs.toInt()}ms | Geohash: ${loc.geohash}"
            )
        }
    }
}

/**
 * Native fallback when no Maps API key is configured: plots test cells on a radar
 * around the most recent location (positions are the privacy-rounded coordinates).
 */
@Composable
private fun CoverageRadar(tests: List<SpeedTestResult>) {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            val maxR = size.minDimension / 2f - 16.dp.toPx()

            // Grid
            val step = 28.dp.toPx()
            var x = 0f
            while (x < size.width) {
                drawLine(DarkSurfaceVariant.copy(alpha = 0.5f), Offset(x, 0f), Offset(x, size.height), 1f)
                x += step
            }
            var y = 0f
            while (y < size.height) {
                drawLine(DarkSurfaceVariant.copy(alpha = 0.5f), Offset(0f, y), Offset(size.width, y), 1f)
                y += step
            }
            for (i in 1..3) {
                drawCircle(NeonCyan.copy(alpha = 0.18f), radius = maxR * i / 3f, center = c, style = Stroke(1.5.dp.toPx()))
            }

            val origin = tests.firstOrNull()?.location ?: return@Canvas
            val span = max(
                0.01,
                tests.maxOf { maxOf(kotlin.math.abs(it.location!!.latitude - origin.latitude), kotlin.math.abs(it.location!!.longitude - origin.longitude)) }
            )
            // Draw oldest first so the newest sits on top
            tests.asReversed().forEach { t ->
                val loc = t.location!!
                val px = c.x + ((loc.longitude - origin.longitude) / span * maxR).toFloat()
                val py = c.y - ((loc.latitude - origin.latitude) / span * maxR).toFloat()
                val color = speedColor(t.metrics.downloadMbps)
                drawCircle(color.copy(alpha = 0.18f), radius = 18.dp.toPx(), center = Offset(px, py))
                drawCircle(color, radius = 6.dp.toPx(), center = Offset(px, py))
            }
        }

        val loc = tests.firstOrNull()?.location
        Text(
            text = when {
                loc != null -> "${loc.city.ifEmpty { "Your area" }} • ${tests.size} test${if (tests.size == 1) "" else "s"} • ~500 m grid"
                else -> "Enable location & run a test to plot coverage"
            },
            color = TextPrimary,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(DarkBackground.copy(alpha = 0.8f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun SummaryTile(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(DarkSurface, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(text = title, color = TextMuted, fontSize = 10.sp, maxLines = 1)
        Text(
            text = value,
            color = color,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun speedColor(speed: Double): Color = when {
    speed >= 100 -> CyberGreen
    speed >= 50 -> NeonCyan
    speed >= 25 -> AmberWarning
    else -> CrimsonAlert
}

private fun fmt(v: Double): String = String.format(Locale.US, "%.1f", v)

@Composable
fun IspBenchmarkRow(test: SpeedTestResult) {
    val speed = test.metrics.downloadMbps
    val speedColor = speedColor(speed)

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(speedColor, CircleShape)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = test.ispInfo.ispName,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val loc = test.location
                Text(
                    text = "${relativeTime(test.timestamp)} • " +
                            (loc?.let { "${it.city.ifEmpty { "Area" }} ${it.geohash}" } ?: "No location"),
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${fmt(speed)} Mbps",
                    color = speedColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1
                )
                Text(
                    text = "↑${fmt(test.metrics.uploadMbps)} • ${test.metrics.pingMs.toInt()}ms",
                    color = TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }
    }
}

private fun relativeTime(ts: Long): String {
    val mins = (System.currentTimeMillis() - ts) / 60_000
    return when {
        mins < 1 -> "now"
        mins < 60 -> "${mins}m ago"
        mins < 60 * 24 -> "${mins / 60}h ago"
        else -> "${mins / (60 * 24)}d ago"
    }
}
