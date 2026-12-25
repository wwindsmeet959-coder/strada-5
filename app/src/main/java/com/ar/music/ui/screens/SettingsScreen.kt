package com.ar.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ar.music.data.model.*
import com.ar.music.ui.glass.ARGlassPanel
import com.ar.music.ui.glass.SectionHeader
import com.ar.music.ui.glass.StudioIconPill
import com.ar.music.ui.theme.LocalARPalette

@Composable
fun SettingsScreen(
    prefs: StudioPreferences,
    onUpdatePrefs: (StudioPreferences) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 48.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("PREFERENCES", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.4.sp)
                    Text("Settings", color = p.ink, fontFamily = FontFamily.Serif, fontSize = 34.sp)
                }
                StudioIconPill(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = p.ink, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Studio Audio Quality (Zero external URLs or provider names)
        item {
            SectionHeader(eyebrow = "AR Studio Audio", title = "Streaming quality")
            Spacer(modifier = Modifier.height(10.dp))
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Choose preferred native bitrate for music playback.", color = p.ink2, fontSize = 13.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AudioQualityOption.entries.forEach { opt ->
                            val selected = prefs.audioQuality == opt
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (selected) p.ink else p.accentSoft)
                                    .clickable { onUpdatePrefs(prefs.copy(audioQuality = opt)) }
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(opt.label, color = if (selected) p.sky else p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                                if (selected) {
                                    Text("ACTIVE", color = if (selected) p.accent else p.ink3, fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Appearance
        item {
            SectionHeader(eyebrow = "Appearance", title = "Studio theme")
            Spacer(modifier = Modifier.height(10.dp))
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeModeOption.entries.forEach { mode ->
                        val selected = prefs.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) p.ink else p.accentSoft)
                                .clickable { onUpdatePrefs(prefs.copy(themeMode = mode)) }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(mode.label, color = if (selected) p.sky else p.ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Liquid Glass Optics
        item {
            SectionHeader(eyebrow = "Liquid Glass", title = "Optics & glow")
            Spacer(modifier = Modifier.height(10.dp))
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StudioSliderRow("Glass intensity", "${(prefs.glassIntensity * 100).toInt()}%", prefs.glassIntensity) {
                        onUpdatePrefs(prefs.copy(glassIntensity = it))
                    }
                    StudioSliderRow("Frosting softness", "${(prefs.frosting * 100).toInt()}%", prefs.frosting) {
                        onUpdatePrefs(prefs.copy(frosting = it))
                    }
                    StudioSliderRow("Ambient glow", "${(prefs.ambientGlow * 100).toInt()}%", prefs.ambientGlow) {
                        onUpdatePrefs(prefs.copy(ambientGlow = it))
                    }
                }
            }
        }

        // Lyrics & Equalizer
        item {
            SectionHeader(eyebrow = "Lyrics & Playback", title = "Style & Equalizer")
            Spacer(modifier = Modifier.height(10.dp))
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Lyric screen style", color = p.ink2, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(LyricStyleOption.entries) { st ->
                            val active = prefs.lyricStyle == st
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (active) p.ink else p.accentSoft)
                                    .clickable { onUpdatePrefs(prefs.copy(lyricStyle = st)) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(st.label, color = if (active) p.sky else p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Text("Equalizer preset", color = p.ink2, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(StudioCatalog.eqPresets) { eq ->
                            val active = prefs.eqPreset == eq
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (active) p.accent else p.accentSoft)
                                    .clickable { onUpdatePrefs(prefs.copy(eqPreset = eq)) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(eq, color = if (active) p.sky else p.ink, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioSliderRow(label: String, valueText: String, value: Float, onValueChange: (Float) -> Unit) {
    val p = LocalARPalette.current
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(valueText, color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
        }
        Slider(
            value = value.coerceIn(0f, 1f),
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(thumbColor = p.accent, activeTrackColor = p.accent, inactiveTrackColor = p.line)
        )
    }
}
