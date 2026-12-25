package com.ar.music.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ar.music.ui.glass.ARGlassCard
import com.ar.music.ui.theme.ARAccent
import com.ar.music.ui.theme.ARGlassBorder
import com.ar.music.ui.theme.ARGlassFillSoft
import com.ar.music.ui.theme.ARTextPrimary
import com.ar.music.ui.theme.ARTextSecondary

@Composable
fun SearchScreen(modifier: Modifier = Modifier) {
    var query by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Search",
            color = ARTextPrimary,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search tracks, artists...", color = ARTextSecondary) },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = ARTextSecondary)
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = ARTextSecondary)
                    }
                }
            },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = ARTextPrimary,
                unfocusedTextColor = ARTextPrimary,
                focusedBorderColor = ARAccent,
                unfocusedBorderColor = ARGlassBorder,
                focusedContainerColor = ARGlassFillSoft,
                unfocusedContainerColor = ARGlassFillSoft,
                cursorColor = ARAccent
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        ARGlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (query.isBlank()) {
                    "Connect a MusicSource to enable search."
                } else {
                    "Ready to search \"$query\" once a source is connected."
                },
                color = ARTextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(20.dp)
            )
        }
    }
}
