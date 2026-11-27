package com.systempulse.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import com.systempulse.app.R
import com.systempulse.app.data.model.BufferbloatGrade
import com.systempulse.app.ads.AdsConfig
import com.systempulse.app.ui.MainViewModel
import com.systempulse.app.ui.components.AdBannerView
import com.systempulse.app.ui.components.BottleneckBanner
import com.systempulse.app.ui.components.LiveBandwidthChart
import com.systempulse.app.ui.components.QoEGrid
import com.systempulse.app.ui.theme.AmberWarning
import com.systempulse.app.ui.theme.CrimsonAlert
import com.systempulse.app.ui.theme.CyberGreen
import com.systempulse.app.ui.theme.DarkBackground
import com.systempulse.app.ui.theme.DarkSurface
import com.systempulse.app.ui.theme.DarkSurfaceVariant
import com.systempulse.app.ui.theme.ElectricViolet
import com.systempulse.app.ui.theme.NeonCyan
import com.systempulse.app.ui.theme.TextMuted
import com.systempulse.app.ui.theme.TextPrimary

@Composable
fun AnalyticsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val result = state.latestResult

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "DIAGNOSTIC ANALYTICS",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            if (result == null) {
                EmptyAnalyticsCard()
                return@Column
            }

            // 1. Throughput Chart Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Download Throughput",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (state.peakDownloadMbps > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Peak ${String.format(Locale.US, "%.1f", state.peakDownloadMbps)} Mbps",
                                color = NeonCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LiveBandwidthChart(samples = state.liveSamples)
                }
            }

            // 2. Wi-Fi vs. WAN Disambiguation Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Wi-Fi vs. ISP Latency",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Isolating local Wi-Fi router delay from upstream ISP delay",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val gatewayMeasured = state.gatewayPingMs > 0
                        LatencyBox(
                            title = "Router",
                            value = if (gatewayMeasured) "${state.gatewayPingMs.toInt()} ms" else "N/A",
                            subtext = if (gatewayMeasured) "Wi-Fi hop" else "No Wi-Fi",
                            color = if (!gatewayMeasured) TextMuted else if (state.gatewayPingMs < 10) CyberGreen else AmberWarning,
                            modifier = Modifier.weight(1f)
                        )
                        LatencyBox(
                            title = "Internet",
                            value = "${state.wanIdlePingMs.toInt()} ms",
                            subtext = "ISP / CDN hop",
                            color = NeonCyan,
                            modifier = Modifier.weight(1f)
                        )
                        LatencyBox(
                            title = "Jitter",
                            value = "±${String.format(Locale.US, "%.1f", state.jitterMs)}",
                            subtext = "ms variance",
                            color = if (state.jitterMs < 5) CyberGreen else CrimsonAlert,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 3. Bufferbloat & Loaded Latency Card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val grade = state.bufferbloatGrade
                    val gradeColor = when (grade) {
                        BufferbloatGrade.A_PLUS, BufferbloatGrade.A -> CyberGreen
                        BufferbloatGrade.B -> NeonCyan
                        BufferbloatGrade.C -> AmberWarning
                        BufferbloatGrade.D, BufferbloatGrade.F -> CrimsonAlert
                    }

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .background(gradeColor.copy(alpha = 0.15f), CircleShape)
                            .border(1.5.dp, gradeColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = grade.label,
                            color = gradeColor,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bufferbloat: Grade ${grade.label}",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Loaded ping ${state.loadedPingMs.toInt()} ms vs idle ${state.wanIdlePingMs.toInt()} ms",
                            color = TextPrimary.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                        Text(
                            text = grade.description,
                            color = TextMuted,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            // 4. Bottleneck Verdict Banner
            BottleneckBanner(
                verdict = state.qoeRating.bottleneckVerdict,
                explanation = state.qoeRating.bottleneckExplanation
            )

            // 5. QoE Scoring Grid
            Text(
                text = "QUALITY OF EXPERIENCE",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            QoEGrid(
                streamingScore = state.qoeRating.streaming4kScore,
                gamingScore = state.qoeRating.gamingScore,
                videoCallScore = state.qoeRating.videoConferenceScore
            )
        }

        // 6. Bottom Adaptive AdMob Banner
        if (AdsConfig.enabled) {
            AdBannerView()
        }
    }
}

@Composable
fun LatencyBox(
    title: String,
    value: String,
    subtext: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(DarkSurfaceVariant, RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(
                text = title,
                color = TextMuted,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                color = color,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = subtext,
                color = TextMuted.copy(alpha = 0.7f),
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyAnalyticsCard() {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Light disc behind the art: the phone and router are dark navy and vanish on DarkSurface
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .background(Color(0xFFE3EAF3), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.img_empty_analytics),
                    contentDescription = null,
                    modifier = Modifier.size(104.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "No diagnostic yet",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Run a Pulse test to see throughput, bufferbloat, bottleneck and QoE analysis here.",
                color = TextMuted,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}
