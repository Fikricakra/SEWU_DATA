package com.example.sewu_data.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sewu_data.ui.theme.*

@Composable
fun InitialPasswordSetupScreen(
    saving: Boolean,
    errorMessage: String?,
    onSave: (String, String) -> Unit
) {
    var adminPassword by remember { mutableStateOf("") }
    var adminConfirm by remember { mutableStateOf("") }
    var managerPassword by remember { mutableStateOf("") }
    var managerConfirm by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }

    val valid =
        adminPassword.length >= 8 &&
        managerPassword.length >= 8 &&
        adminPassword == adminConfirm &&
        managerPassword == managerConfirm &&
        adminPassword != managerPassword

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Parchment)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .align(androidx.compose.ui.Alignment.CenterHorizontally),
            color = White,
            shape = RoundedCornerShape(22.dp),
            shadowElevation = 4.dp
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    "Pengaturan Password Awal",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Espresso
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Buat password untuk kedua akun pengelola. Password minimal 8 karakter.",
                    fontSize = 12.sp,
                    color = MutedBrown
                )

                Spacer(Modifier.height(18.dp))
                PasswordField("Password Admin", adminPassword, { adminPassword = it }, visible)
                Spacer(Modifier.height(8.dp))
                PasswordField("Konfirmasi Password Admin", adminConfirm, { adminConfirm = it }, visible)

                Spacer(Modifier.height(16.dp))
                PasswordField("Password Manajer", managerPassword, { managerPassword = it }, visible)
                Spacer(Modifier.height(8.dp))
                PasswordField("Konfirmasi Password Manajer", managerConfirm, { managerConfirm = it }, visible)

                TextButton(onClick = { visible = !visible }) {
                    Text(if (visible) "Sembunyikan password" else "Lihat password")
                }

                if (adminPassword.isNotEmpty() && adminPassword.length < 8 ||
                    managerPassword.isNotEmpty() && managerPassword.length < 8
                ) {
                    Text("Setiap password minimal 8 karakter.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
                if (adminConfirm.isNotEmpty() && adminPassword != adminConfirm ||
                    managerConfirm.isNotEmpty() && managerPassword != managerConfirm
                ) {
                    Text("Konfirmasi password belum cocok.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
                if (adminPassword.isNotEmpty() && managerPassword.isNotEmpty() &&
                    adminPassword == managerPassword
                ) {
                    Text("Gunakan password berbeda untuk Admin dan Manajer.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = { onSave(adminPassword, managerPassword) },
                    enabled = valid && !saving,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Terracotta,
                        contentColor = White
                    )
                ) {
                    if (saving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Simpan Password")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Username tetap: admin dan manajer. Simpan password di tempat aman.",
                    fontSize = 10.sp,
                    color = MutedBrown
                )
            }
        }
    }
}

@Composable
private fun PasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        shape = RoundedCornerShape(11.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Terracotta,
            unfocusedBorderColor = MutedBrown.copy(alpha = 0.4f),
            cursorColor = Terracotta
        )
    )
}
