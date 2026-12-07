package com.example.expensetracker.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.R
import com.example.expensetracker.ui.components.AnimalAvatar

data class ProfileAvatarOption(
    val id: String,
    val name: String
)

data class PaletteOption(
    val id: String,
    val name: String,
    val isDark: Boolean,
    val colors: List<Color>
)

@Composable
fun SetupWizardScreen(
    onBackToWelcome: () -> Unit,
    onLiveThemeChange: (paletteId: String, isDark: Boolean) -> Unit,
    onCompleteSetup: (name: String, age: Int, job: String, balance: Double, avatarId: String, currency: String, paletteId: String, isDark: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(1) }

    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var job by remember { mutableStateOf("") }
    var balance by remember { mutableStateOf("0") }

    val avatars = listOf(
        ProfileAvatarOption("dog", "Kuma"),
        ProfileAvatarOption("cat", "Mochi"),
        ProfileAvatarOption("skunk", "Bandit"),
        ProfileAvatarOption("pig", "Truffle"),
        ProfileAvatarOption("panda", "Bao"),
        ProfileAvatarOption("red_panda", "Ember"),
        ProfileAvatarOption("squirrel", "Acorn"),
        ProfileAvatarOption("fox", "Fenn")
    )

    val currencies = listOf("$", "€", "£", "¥", "₹", "₱", "C$", "A$", "₩")

    val palettes = listOf(
        PaletteOption("dark_artistic", "Artistic Dark", true, listOf(Color(0xFF1E1B4B), Color(0xFF6B21A8), Color(0xFF3B82F6))),
        PaletteOption("dark_cyberpunk", "Cyber Emerald", true, listOf(Color(0xFF0F172A), Color(0xFF059669), Color(0xFF10B981))),
        PaletteOption("dark_midnight", "Midnight Coral", true, listOf(Color(0xFF18181B), Color(0xFFF43F5E), Color(0xFFFB7185))),
        PaletteOption("light_pastel", "Pastel Spring", false, listOf(Color(0xFFF1F5F9), Color(0xFF10B981), Color(0xFF34D399))),
        PaletteOption("light_rose", "Sunrise Rose", false, listOf(Color(0xFFFFF1F2), Color(0xFFE11D48), Color(0xFFFB7185))),
        PaletteOption("light_minimal", "Minimal Blue", false, listOf(Color(0xFFF8FAFC), Color(0xFF2563EB), Color(0xFF60A5FA)))
    )

    var selectedAvatar by remember { mutableStateOf(avatars[0]) }
    var selectedCurrency by remember { mutableStateOf(currencies[0]) }
    var selectedPalette by remember { mutableStateOf(palettes[0]) }
    var showError by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // Welcome Background Image across Setup Wizard steps 1, 2, and 3
        Image(
            painter = painterResource(id = R.drawable.welcome_background),
            contentDescription = "Setup Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dark overlay gradient for gorgeous readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.5f),
                            Color.Black.copy(alpha = 0.75f),
                            Color.Black.copy(alpha = 0.9f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
                .padding(bottom = 90.dp)
        ) {
            // Header Row with Back Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (step > 1) step-- else onBackToWelcome()
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = "Step $step of 3",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(300)) + slideInHorizontally(animationSpec = tween(300), initialOffsetX = { it / 4 }))
                        .togetherWith(fadeOut(animationSpec = tween(200)) + slideOutHorizontally(animationSpec = tween(200), targetOffsetX = { -it / 4 }))
                },
                label = "WizardStepAnimation"
            ) { currentStep ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    when (currentStep) {
                        // STEP 1: Personal Information & Starting Balance / Currency
                        1 -> {
                            Text(
                                text = "Personal & Financial",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Tell us about yourself and your default currency.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.LightGray.copy(alpha = 0.8f)
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Your Full Name") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                                    focusedLabelColor = Color.White,
                                    unfocusedLabelColor = Color.LightGray
                                )
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedTextField(
                                    value = age,
                                    onValueChange = { age = it },
                                    label = { Text("Age") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(16.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                                        focusedLabelColor = Color.White,
                                        unfocusedLabelColor = Color.LightGray
                                    )
                                )

                                OutlinedTextField(
                                    value = job,
                                    onValueChange = { job = it },
                                    label = { Text("Job / Profession") },
                                    modifier = Modifier.weight(1.8f),
                                    shape = RoundedCornerShape(16.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                                        focusedLabelColor = Color.White,
                                        unfocusedLabelColor = Color.LightGray
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            OutlinedTextField(
                                value = balance,
                                onValueChange = { balance = it },
                                label = { Text("Initial Bank Balance ($selectedCurrency)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                                    focusedLabelColor = Color.White,
                                    unfocusedLabelColor = Color.LightGray
                                )
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Select Currency Symbol",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(currencies) { curr ->
                                    val isSelected = selectedCurrency == curr
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else Color.White.copy(alpha = 0.15f)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.3f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { selectedCurrency = curr },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = curr,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            if (showError) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Please enter your name and valid starting balance.",
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // STEP 2: Companion Avatar Selection (4 per line, wrapped)
                        2 -> {
                            Text(
                                text = "Choose Companion Avatar",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Select your artistic mascot companion for PouchPals.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.LightGray.copy(alpha = 0.8f)
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                avatars.chunked(4).forEach { rowAvatars ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        rowAvatars.forEach { avatar ->
                                            val isSelected = selectedAvatar.id == avatar.id
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                                        else Color.White.copy(alpha = 0.1f)
                                                    )
                                                    .border(
                                                        width = 2.dp,
                                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.2f),
                                                        shape = RoundedCornerShape(20.dp)
                                                    )
                                                    .clickable { selectedAvatar = avatar }
                                                    .padding(vertical = 14.dp, horizontal = 4.dp)
                                            ) {
                                                AnimalAvatar(avatarId = avatar.id, size = 52.dp)
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = avatar.name,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = Color.White,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // STEP 3: Theme Palette Selection (Live & Immediate Result)
                        3 -> {
                            Text(
                                text = "Choose Theme Palette",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black
                                ),
                                color = Color.White
                            )
                            Text(
                                text = "Toggle themes for instant live preview results.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.LightGray.copy(alpha = 0.8f)
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                palettes.forEach { palette ->
                                    val isSelected = selectedPalette.id == palette.id
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                                else Color.White.copy(alpha = 0.1f)
                                            )
                                            .border(
                                                width = 2.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(18.dp)
                                            )
                                            .clickable {
                                                selectedPalette = palette
                                                onLiveThemeChange(palette.id, palette.isDark)
                                            }
                                            .padding(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(palette.colors.first()),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = if (palette.isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = palette.name,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        text = if (palette.isDark) "Dark Theme" else "Light Theme",
                                                        fontSize = 12.sp,
                                                        color = Color.LightGray.copy(alpha = 0.8f)
                                                    )
                                                }
                                            }

                                            if (isSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(26.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.primary),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Selected",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Right Minimalist Arrow Button (Transparent background, just the arrow icon)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(28.dp)
                .size(48.dp)
                .clip(CircleShape)
                .clickable {
                    if (step < 3) {
                        if (step == 1) {
                            val parsedBalance = balance.toDoubleOrNull()
                            if (name.isBlank() || parsedBalance == null) {
                                showError = true
                            } else {
                                showError = false
                                step++
                            }
                        } else {
                            step++
                        }
                    } else {
                        val parsedBalance = balance.toDoubleOrNull() ?: 0.0
                        onCompleteSetup(
                            name.trim().ifEmpty { "Financial Explorer" },
                            age.toIntOrNull() ?: 18,
                            job.trim().ifEmpty { "Financial Explorer" },
                            parsedBalance,
                            selectedAvatar.id,
                            selectedCurrency,
                            selectedPalette.id,
                            selectedPalette.isDark
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Next",
                tint = Color.White,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
