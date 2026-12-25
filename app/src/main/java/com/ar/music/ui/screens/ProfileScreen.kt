package com.ar.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ar.music.data.model.CreatorCopy
import com.ar.music.data.model.UserProfile
import com.ar.music.ui.glass.ARGlassPanel
import com.ar.music.ui.glass.SectionHeader
import com.ar.music.ui.theme.LocalARPalette

@Composable
fun ProfileScreen(
    profile: UserProfile,
    likedCount: Int,
    recentCount: Int,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onTogglePrivate: () -> Unit,
    onOpenAboutCreator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 165.dp)
    ) {
        // Profile Header Card (mirrors ProfilePage.tsx)
        item {
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 30.dp) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(p.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = profile.displayName.take(1).uppercase(),
                                color = p.accent,
                                fontFamily = FontFamily.Serif,
                                fontSize = 30.sp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.displayName, color = p.ink, fontFamily = FontFamily.Serif, fontSize = 26.sp)
                            Text("@${profile.username} · ${profile.location}", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                        }
                    }
                    Text(profile.bio, color = p.ink2, fontSize = 14.sp, lineHeight = 20.sp)
                }
            }
        }

        // Section 1: Your listening at a glance
        item {
            SectionHeader(eyebrow = "From your library and recent plays", title = "Your listening at a glance")
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Liked", "$likedCount", Modifier.weight(1f))
                StatCard("Recent", "$recentCount", Modifier.weight(1f))
                StatCard("Genres", "${profile.genres.size}", Modifier.weight(1f))
            }
        }

        // Section 2: Appearance & Private presentation
        item {
            SectionHeader(eyebrow = "Listening", title = "Private presentation")
            Spacer(modifier = Modifier.height(10.dp))
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dark Studio Theme", color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(if (isDark) "Charcoal & coral (#0d0e10)" else "Warm off-white & terracotta (#f4f2ed)", color = p.ink3, fontSize = 12.sp)
                        }
                        Switch(checked = isDark, onCheckedChange = { onToggleTheme() }, colors = SwitchDefaults.colors(checkedThumbColor = p.sky, checkedTrackColor = p.accent))
                    }
                    HorizontalDivider(color = p.line)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Private Profile", color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("Local-first listening stays on this device", color = p.ink3, fontSize = 12.sp)
                        }
                        Switch(checked = profile.isPrivate, onCheckedChange = { onTogglePrivate() }, colors = SwitchDefaults.colors(checkedThumbColor = p.sky, checkedTrackColor = p.accent))
                    }
                }
            }
        }

        // Section 3: Playback source
        item {
            SectionHeader(eyebrow = "Streaming", title = "Playback source")
            Spacer(modifier = Modifier.height(10.dp))
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = p.good)
                    Column(modifier = Modifier.weight(1f)) {
                        Text("JioSaavn Native Engine", color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("320 kbps DES decryption + ExoPlayer + Lyrics", color = p.ink3, fontSize = 12.sp)
                    }
                }
            }
        }

        // Section 4: About the Creator & Signature
        item {
            SectionHeader(eyebrow = "About & Signature", title = "Created by ${CreatorCopy.NAME}")
            Spacer(modifier = Modifier.height(10.dp))
            ARGlassPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAboutCreator() },
                cornerRadius = 26.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(p.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = p.accent)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${CreatorCopy.NAME} · ${CreatorCopy.ROLE}", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("Read the full story, vision & signature (v${CreatorCopy.VERSION})", color = p.ink3, fontSize = 12.sp)
                    }
                    Icon(Icons.Rounded.ArrowOutward, contentDescription = "Open", tint = p.accent)
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    val p = LocalARPalette.current
    ARGlassPanel(modifier = modifier, cornerRadius = 22.dp) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(value, color = p.ink, fontFamily = FontFamily.Serif, fontSize = 28.sp)
            Text(label.uppercase(), color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.sp)
        }
    }
}
