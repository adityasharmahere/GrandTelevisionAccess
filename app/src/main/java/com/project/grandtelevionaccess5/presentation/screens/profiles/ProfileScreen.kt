package com.project.grandtelevionaccess5.presentation.screens.profiles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Button
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.project.grandtelevionaccess5.data.local.ProfileEntity
import com.project.grandtelevionaccess5.presentation.theme.*

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ProfileScreen(
    profiles: List<ProfileEntity>,
    onProfileSelected: (ProfileEntity) -> Unit,
    onCreateProfile: (name: String, colorHex: String, tagline: String) -> Unit,
    onDeleteProfile: (ProfileEntity) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var manageMode by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GtaBlack),
        contentAlignment = Alignment.Center
    ) {
        if (!showCreateDialog) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Text(
                    text = "GRAND TELEVISION ACCESS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = GtaGreen
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (manageMode) "Manage Local Profiles (Click to Delete)" else "Who's Watching?",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(36.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(profiles) { profile ->
                        ProfileCard(
                            profile = profile,
                            manageMode = manageMode,
                            onClick = {
                                if (manageMode) {
                                    onDeleteProfile(profile)
                                } else {
                                    onProfileSelected(profile)
                                }
                            }
                        )
                    }

                    item {
                        Button(
                            onClick = { showCreateDialog = true },
                            modifier = Modifier.size(width = 165.dp, height = 185.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(text = "+", fontSize = 42.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(text = "Add Profile", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(36.dp))

                if (profiles.size > 1) {
                    Button(onClick = { manageMode = !manageMode }) {
                        Text(text = if (manageMode) "\u2713 Done Managing" else "Manage Profiles")
                    }
                }
            }
        } else {
            CreateProfileModal(
                onDismiss = { showCreateDialog = false },
                onSave = { name, color, tagline ->
                    onCreateProfile(name, color, tagline)
                    showCreateDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun ProfileCard(
    profile: ProfileEntity,
    manageMode: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val avatarColor = remember(profile.avatarColorHex) {
        try {
            Color(android.graphics.Color.parseColor(profile.avatarColorHex))
        } catch (e: Exception) {
            GtaGreen
        }
    }

    Column(
        modifier = Modifier
            .width(165.dp)
            .height(185.dp)
            .background(GtaCardBg, RoundedCornerShape(16.dp))
            .border(
                BorderStroke(
                    width = if (isFocused) 3.dp else 1.dp,
                    color = if (manageMode) GtaCrimson else if (isFocused) GtaGreen else Color(0x33FFFFFF)
                ),
                RoundedCornerShape(16.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(avatarColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = profile.name.take(1).uppercase(),
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = profile.name,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = if (manageMode) "Remove" else profile.tagline,
            fontSize = 12.sp,
            color = if (manageMode) GtaCrimson else GtaTextSecondary
        )
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun CreateProfileModal(
    onDismiss: () -> Unit,
    onSave: (name: String, colorHex: String, tagline: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf("#4CAF50") }
    val presetNames = listOf("Lester", "Lamar", "Amanda", "Kids Room", "Cinema VIP")
    val colorOptions = listOf("#4CAF50", "#3B82F6", "#E50914", "#F97316", "#A855F7", "#14B8A6")

    Column(
        modifier = Modifier
            .width(560.dp)
            .background(GtaSurface, RoundedCornerShape(20.dp))
            .border(2.dp, GtaGreen, RoundedCornerShape(20.dp))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Create Local Profile",
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "No account required \u2022 Separate Watchlist & Viewing Progress",
            fontSize = 13.sp,
            color = GtaTextSecondary
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Text Field Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(GtaCardBg, RoundedCornerShape(10.dp))
                .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(10.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (name.isEmpty()) {
                Text(text = "Type profile name or pick a preset below...", color = GtaTextSecondary)
            }
            BasicTextField(
                value = name,
                onValueChange = { name = it },
                textStyle = TextStyle(color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                cursorBrush = SolidColor(GtaGreen),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Quick TV Remote Preset Name Chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presetNames.forEach { preset ->
                Button(onClick = { name = preset }) {
                    Text(text = preset, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text(text = "Choose Avatar Color:", fontSize = 14.sp, color = GtaTextSecondary)
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            colorOptions.forEach { hex ->
                val parsed = Color(android.graphics.Color.parseColor(hex))
                Button(onClick = { selectedColor = hex }) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(parsed, CircleShape)
                    )
                    if (selectedColor == hex) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "\u2713")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name, selectedColor, "5-Star Binger") }
            ) {
                Text(text = "\u2713 Save Profile")
            }
            Button(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        }
    }
}