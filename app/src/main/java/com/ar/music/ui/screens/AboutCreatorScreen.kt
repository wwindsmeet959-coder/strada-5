package com.ar.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ar.music.data.model.CreatorCopy
import com.ar.music.ui.glass.ARGlassPanel
import com.ar.music.ui.theme.LocalARPalette

@Composable
fun AboutCreatorScreen(onClose: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalARPalette.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 48.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ABOUT THE CREATOR",
                        color = p.accent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "AR MUSIC v${CreatorCopy.VERSION}",
                        color = p.ink,
                        fontFamily = FontFamily.Serif,
                        fontSize = 30.sp
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = p.ink)
                }
            }
        }

        // Signature Creator Card
        item {
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(p.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "N",
                            color = p.accent,
                            fontFamily = FontFamily.Serif,
                            fontSize = 32.sp
                        )
                    }
                    Column {
                        Text(
                            text = CreatorCopy.NAME,
                            color = p.ink,
                            fontFamily = FontFamily.Serif,
                            fontSize = 28.sp
                        )
                        Text(
                            text = CreatorCopy.ROLE,
                            color = p.accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Story Card
        item {
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Text("THE STORY", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 11.sp, letterSpacing = 1.4.sp)
                    }
                    CreatorCopy.STORY.forEach { para ->
                        Text(text = para, color = p.ink2, fontSize = 14.sp, lineHeight = 21.sp)
                    }
                }
            }
        }

        // Vision Card
        item {
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Text("VISION", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 11.sp, letterSpacing = 1.4.sp)
                    }
                    Text(
                        text = CreatorCopy.VISION,
                        color = p.ink,
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp,
                        lineHeight = 27.sp
                    )
                }
            }
        }

        // Message Card
        item {
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Text("MESSAGE", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 11.sp, letterSpacing = 1.4.sp)
                    }
                    Text(
                        text = CreatorCopy.MESSAGE,
                        color = p.ink2,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 21.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(p.accentSoft)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "— Crafted by ${CreatorCopy.NAME}",
                            color = p.accent,
                            fontFamily = FontFamily.Serif,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}
