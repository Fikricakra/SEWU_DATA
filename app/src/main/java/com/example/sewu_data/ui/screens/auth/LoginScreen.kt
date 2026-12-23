
package com.example.sewu_data.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sewu_data.R
import com.example.sewu_data.ui.theme.*

@Composable
fun LoginScreen(
    isLoading: Boolean = false,
    onLoginClick: (String, String) -> Unit = { _, _ -> }
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Parchment)
            .imePadding()
    ) {
        val isLandscape = maxWidth > maxHeight
        val isTablet = maxWidth >= 600.dp
        val isShortScreen = maxHeight < 650.dp

        val horizontalPadding = when {
            isTablet -> 32.dp
            isLandscape -> 16.dp
            else -> 20.dp
        }

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BrandingPanel(
                    modifier = Modifier
                        .weight(0.8f)
                        .fillMaxHeight(),
                    logoHeight = if (isShortScreen) 76.dp else 100.dp,
                    compact = true
                )

                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LoginCard(
                        username = username,
                        onUsernameChange = { username = it },
                        password = password,
                        onPasswordChange = { password = it },
                        passwordVisible = passwordVisible,
                        onPasswordVisibilityChange = {
                            passwordVisible = !passwordVisible
                        },
                        onLoginClick = onLoginClick,
                        isLoading = isLoading,
                        compact = true
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = horizontalPadding,
                        vertical = if (isShortScreen) 8.dp else 16.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                BrandingPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(
                            when {
                                isTablet -> 140.dp
                                isShortScreen -> 88.dp
                                else -> 112.dp
                            }
                        ),
                    logoHeight = when {
                        isTablet -> 105.dp
                        isShortScreen -> 68.dp
                        else -> 82.dp
                    },
                    compact = true
                )

                Spacer(
                    modifier = Modifier.height(
                        if (isShortScreen) 6.dp else 10.dp
                    )
                )

                LoginCard(
                    username = username,
                    onUsernameChange = { username = it },
                    password = password,
                    onPasswordChange = { password = it },
                    passwordVisible = passwordVisible,
                    onPasswordVisibilityChange = {
                        passwordVisible = !passwordVisible
                    },
                    onLoginClick = onLoginClick,
                    isLoading = isLoading,
                    compact = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                FooterBrand()
            }
        }
    }
}

@Composable
private fun BrandingPanel(
    modifier: Modifier = Modifier,
    logoHeight: androidx.compose.ui.unit.Dp = 100.dp,
    compact: Boolean = false
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (compact) 4.dp else 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(
                    id = R.drawable.sewu_brand_lockup
                ),
                contentDescription = "Logo SEWU DATA",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(logoHeight),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = "Sistem Informasi Pasar",
                fontSize = if (compact) 11.sp else 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Espresso
            )

            Text(
                text = "Pengelolaan Data Pasar Pring Sewu",
                fontSize = 9.sp,
                color = MutedBrown
            )
        }
    }
}

@Composable
private fun LoginCard(
    username: String,
    onUsernameChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onPasswordVisibilityChange: () -> Unit,
    onLoginClick: (String, String) -> Unit,
    isLoading: Boolean = false,
    compact: Boolean = false
) {
    val cardPadding = if (compact) 16.dp else 22.dp
    val titleSize = if (compact) 21.sp else 25.sp
    val sectionSpacing = if (compact) 10.dp else 18.dp

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp),
        color = White,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = cardPadding,
                vertical = cardPadding
            )
        ) {
            Text(
                text = "Selamat Datang",
                fontSize = titleSize,
                fontWeight = FontWeight.Bold,
                color = Espresso
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Silakan masuk ke akun SEWU DATA Anda",
                fontSize = 11.sp,
                color = MutedBrown
            )

            Spacer(modifier = Modifier.height(sectionSpacing))

            Text(
                text = "Username",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Espresso
            )

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = username,
                onValueChange = onUsernameChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Masukkan username")
                },
                singleLine = true,
                shape = RoundedCornerShape(11.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Terracotta,
                    unfocusedBorderColor = MutedBrown.copy(alpha = 0.4f),
                    cursorColor = Terracotta
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Password",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Espresso
            )

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text("Masukkan password")
                },
                singleLine = true,
                shape = RoundedCornerShape(11.dp),
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(
                        onClick = onPasswordVisibilityChange,
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(
                            text = if (passwordVisible) "Sembunyikan" else "Lihat",
                            fontSize = 11.sp,
                            color = Terracotta
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Terracotta,
                    unfocusedBorderColor = MutedBrown.copy(alpha = 0.4f),
                    cursorColor = Terracotta
                )
            )

            Spacer(modifier = Modifier.height(sectionSpacing))

            Button(
                onClick = {
                    onLoginClick(username.trim(), password)
                },
                enabled = username.isNotBlank() &&
                        password.isNotBlank() &&
                        !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Terracotta,
                    contentColor = White,
                    disabledContainerColor = MutedBrown.copy(alpha = 0.25f),
                    disabledContentColor = MutedBrown
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = if (isLoading) "Memeriksa..." else "Masuk",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Masuk menggunakan akun yang telah terdaftar.",
                fontSize = 10.sp,
                color = MutedBrown,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun FooterBrand() {
    Text(
        text = "SEWU DATA • PASAR PRING SEWU",
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = MutedBrown
    )
}
