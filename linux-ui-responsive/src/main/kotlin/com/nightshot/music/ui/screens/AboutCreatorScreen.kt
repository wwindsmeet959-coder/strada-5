package com.nightshot.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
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
import com.nightshot.music.data.model.CreatorCopy
import com.nightshot.music.ui.glass.ARGlassPanel
import com.nightshot.music.ui.glass.StudioIconPill
import com.nightshot.music.ui.theme.LocalARPalette

@Composable
fun AboutCreatorScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 14.dp, bottom = 48.dp)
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
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "NIGHT SHOT v${CreatorCopy.VERSION}",
                        color = p.ink,
                        fontFamily = FontFamily.Serif,
                        fontSize = 32.sp
                    )
                }
                StudioIconPill(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = p.ink, modifier = Modifier.size(18.dp))
                }
            }
        }

        item {
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(p.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("N", color = p.accent, fontFamily = FontFamily.Serif, fontSize = 34.sp)
                    }
                    Column {
                        Text(CreatorCopy.NAME, color = p.ink, fontFamily = FontFamily.Serif, fontSize = 30.sp)
                        Text(CreatorCopy.ROLE, color = p.accent, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Text("THE STORY", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.4.sp)
                    }
                    CreatorCopy.STORY.forEach { para ->
                        Text(text = para, color = p.ink2, fontSize = 14.sp, lineHeight = 21.sp)
                    }
                }
            }
        }

        item {
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Text("VISION", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.4.sp)
                    }
                    Text(
                        text = CreatorCopy.VISION,
                        color = p.ink,
                        fontFamily = FontFamily.Serif,
                        fontSize = 22.sp,
                        lineHeight = 29.sp
                    )
                }
            }
        }

        item {
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Text("MESSAGE", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.4.sp)
                    }
                    Text(
                        text = CreatorCopy.MESSAGE,
                        color = p.ink2,
                        fontSize = 14.sp,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 21.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.accentSoft)
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "— Crafted by ${CreatorCopy.NAME}",
                            color = p.accent,
                            fontFamily = FontFamily.Serif,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
