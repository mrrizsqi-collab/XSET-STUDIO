package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R

private val ObsidianTop = Color(0xFF060606)
private val ObsidianMid = Color(0xFF101312)
private val GoldAccent = Color(0xFFDDBA5C)
private val GoldAccentLight = Color(0xFFF3D98B)
private val GoldInkDark = Color(0xFF1A1405)
private val DarkFieldBg = Color(0xFF151918)
private val DarkFieldBorder = Color(0xFF2B3532)
private val DarkTextPrimary = Color(0xFFF7F4EA)
private val DarkTextMuted = Color(0xFFA6B0AC)
private val ErrorSoftRed = Color(0xFFFF7A72)

@Composable
fun LoginScreen(
    hasExistingAccount: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onLogin: (username: String, password: String) -> Unit,
    onRegister: (fullName: String, username: String, password: String, confirmPassword: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isRegisterMode by rememberSaveable(hasExistingAccount) {
        mutableStateOf(!hasExistingAccount)
    }

    var fullName by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianTop, ObsidianMid, Color(0xFF0A1412))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Luxury XSET STUDIO Logo Crest
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.Black)
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                GoldAccent.copy(alpha = 0.65f),
                                GoldAccentLight.copy(alpha = 0.25f),
                                GoldAccent.copy(alpha = 0.65f)
                            )
                        ),
                        shape = RoundedCornerShape(32.dp)
                    )
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_xset_studio),
                    contentDescription = "Logo XSET STUDIO",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(26.dp))
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (isRegisterMode) {
                    if (hasExistingAccount) "Daftar Akun Baru" else "Setup Akun Admin"
                } else {
                    "Selamat Datang"
                },
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = DarkTextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isRegisterMode) {
                    if (hasExistingAccount) {
                        "Buat akun lokal tambahan untuk operasional tim"
                    } else {
                        "Buat akun pertama untuk mengamankan catatan operasional Anda"
                    }
                } else {
                    "Masuk untuk mengelola pengeluaran supir, kasbon crew, dan laporan keuangan"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = DarkTextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Form Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF111615),
                border = BorderStroke(1.dp, DarkFieldBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Mode Tabs (when an account already exists)
                    if (hasExistingAccount) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0A0D0C),
                            border = BorderStroke(1.dp, DarkFieldBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        isRegisterMode = false
                                        onClearError()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (!isRegisterMode) GoldAccent else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("login_tab_masuk")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Masuk",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (!isRegisterMode) GoldInkDark else DarkTextMuted
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        isRegisterMode = true
                                        onClearError()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isRegisterMode) GoldAccent else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("login_tab_daftar")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Daftar",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isRegisterMode) GoldInkDark else DarkTextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = DarkFieldBorder,
                        focusedLabelColor = GoldAccentLight,
                        unfocusedLabelColor = DarkTextMuted,
                        focusedTextColor = DarkTextPrimary,
                        unfocusedTextColor = DarkTextPrimary,
                        cursorColor = GoldAccent,
                        focusedContainerColor = DarkFieldBg,
                        unfocusedContainerColor = DarkFieldBg,
                        focusedLeadingIconColor = GoldAccent,
                        unfocusedLeadingIconColor = DarkTextMuted,
                        focusedTrailingIconColor = GoldAccentLight,
                        unfocusedTrailingIconColor = DarkTextMuted
                    )

                    AnimatedContent(
                        targetState = isRegisterMode,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        label = "auth_form_fields"
                    ) { registering ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (registering) {
                                OutlinedTextField(
                                    value = fullName,
                                    onValueChange = {
                                        fullName = it
                                        onClearError()
                                    },
                                    label = { Text("Nama Lengkap") },
                                    placeholder = { Text("Contoh: Dedi Setiawan", color = DarkTextMuted.copy(alpha = 0.6f)) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Badge, contentDescription = null)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_fullname_input")
                                )
                            }

                            OutlinedTextField(
                                value = username,
                                onValueChange = {
                                    username = it
                                    onClearError()
                                },
                                label = { Text("Username atau Email") },
                                placeholder = { Text("contoh: admin", color = DarkTextMuted.copy(alpha = 0.6f)) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Person, contentDescription = null)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Next
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_username_input")
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = {
                                    password = it
                                    onClearError()
                                },
                                label = { Text("Kata Sandi") },
                                placeholder = {
                                    Text(
                                        if (registering) "Minimal 6 karakter" else "Masukkan kata sandi",
                                        color = DarkTextMuted.copy(alpha = 0.6f)
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Lock, contentDescription = null)
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { passwordVisible = !passwordVisible },
                                        modifier = Modifier.testTag("auth_toggle_password")
                                    ) {
                                        Icon(
                                            imageVector = if (passwordVisible) {
                                                Icons.Rounded.VisibilityOff
                                            } else {
                                                Icons.Rounded.Visibility
                                            },
                                            contentDescription = if (passwordVisible) {
                                                "Sembunyikan kata sandi"
                                            } else {
                                                "Tampilkan kata sandi"
                                            }
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = if (registering) ImeAction.Next else ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (!registering) onLogin(username, password)
                                    }
                                ),
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_password_input")
                            )

                            if (registering) {
                                OutlinedTextField(
                                    value = confirmPassword,
                                    onValueChange = {
                                        confirmPassword = it
                                        onClearError()
                                    },
                                    label = { Text("Konfirmasi Kata Sandi") },
                                    placeholder = { Text("Ulangi kata sandi", color = DarkTextMuted.copy(alpha = 0.6f)) },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Lock, contentDescription = null)
                                    },
                                    visualTransformation = if (passwordVisible) {
                                        VisualTransformation.None
                                    } else {
                                        PasswordVisualTransformation()
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Password,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            onRegister(fullName, username, password, confirmPassword)
                                        }
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_confirm_password_input")
                                )
                            }
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ErrorSoftRed.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, ErrorSoftRed.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = ErrorSoftRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ErrorSoftRed
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Button(
                        onClick = {
                            if (isRegisterMode) {
                                onRegister(fullName, username, password, confirmPassword)
                            } else {
                                onLogin(username, password)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldAccent,
                            contentColor = GoldInkDark
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_submit_button")
                    ) {
                        Icon(
                            imageVector = if (isRegisterMode) {
                                Icons.Rounded.PersonAdd
                            } else {
                                Icons.AutoMirrored.Rounded.Login
                            },
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isRegisterMode) {
                                if (hasExistingAccount) "Buat Akun" else "Simpan & Masuk"
                            } else {
                                "Masuk"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            if (hasExistingAccount) {
                Spacer(modifier = Modifier.height(10.dp))
                TextButton(
                    onClick = {
                        isRegisterMode = !isRegisterMode
                        onClearError()
                    }
                ) {
                    Text(
                        text = if (isRegisterMode) {
                            "Sudah punya akun? Masuk di sini"
                        } else {
                            "Belum punya akun? Daftar akun baru"
                        },
                        color = GoldAccentLight,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Kata sandi disimpan terenkripsi di perangkat Anda",
                style = MaterialTheme.typography.bodySmall,
                color = DarkTextMuted.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
        }
    }
}
