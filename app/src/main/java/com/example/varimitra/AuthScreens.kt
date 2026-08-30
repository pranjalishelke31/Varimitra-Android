package com.example.varimitra

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.varimitra.ui.components.MicrophoneIcon

@Composable
fun AuthScreen(
    role: UserRole,
    onBack: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var extraField by remember { mutableStateOf("") } // Emergency contact for family, Badge ID for volunteer
    var passwordVisible by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val title = when {
        isRegisterMode -> if (role == UserRole.VOLUNTEER) stringResource(R.string.volunteer_register_title) else stringResource(R.string.family_register_title)
        else -> if (role == UserRole.VOLUNTEER) stringResource(R.string.volunteer_login_title) else stringResource(R.string.family_login_title)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {

        // Top Navigation Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Text(text = "←", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Role Header Icon & Title
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (role == UserRole.VOLUNTEER) "🤝" else "👨‍👩‍👧",
                fontSize = 48.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF0F172A),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Registration Extra Fields
        if (isRegisterMode) {
            Text(
                text = stringResource(R.string.full_name),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF334155)
            )

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                placeholder = { Text(stringResource(R.string.enter_full_name)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (role == UserRole.VOLUNTEER) stringResource(R.string.badge_id) else stringResource(R.string.emergency_contact),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF334155)
            )

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = extraField,
                onValueChange = { extraField = it },
                placeholder = {
                    Text(if (role == UserRole.VOLUNTEER) stringResource(R.string.enter_badge_id) else stringResource(R.string.enter_emergency_contact))
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = if (role == UserRole.VOLUNTEER) KeyboardType.Text else KeyboardType.Phone)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Phone Field
        Text(
            text = stringResource(R.string.phone_number),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155)
        )

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            placeholder = { Text(stringResource(R.string.enter_phone)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Password Field
        Text(
            text = stringResource(R.string.password),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF334155)
        )

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = { Text(stringResource(R.string.enter_password)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Text(text = if (passwordVisible) "👁️" else "🙈", fontSize = 18.sp)
                }
            }
        )

        if (!isRegisterMode) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.forgot_password),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0056C6),
                modifier = Modifier
                    .align(Alignment.End)
                    .clickable {
                        Toast.makeText(context, "Password reset instructions sent", Toast.LENGTH_SHORT).show()
                    }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Submit Button
        Button(
            onClick = {
                if (phone.isBlank()) {
                    Toast.makeText(context, "Please enter your phone number", Toast.LENGTH_SHORT).show()
                } else {
                    onLoginSuccess()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (role == UserRole.VOLUNTEER) Color(0xFF0056C6) else Color(0xFF059669)
            )
        ) {
            Text(
                text = if (isRegisterMode) stringResource(R.string.register_button) else stringResource(R.string.login_button),
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mode Switch Link
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (isRegisterMode) stringResource(R.string.already_have_account) + " " else stringResource(R.string.dont_have_account) + " ",
                fontSize = 14.sp,
                color = Color(0xFF64748B)
            )

            Text(
                text = if (isRegisterMode) stringResource(R.string.login_button) else stringResource(R.string.register_button),
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF0056C6),
                modifier = Modifier.clickable { isRegisterMode = !isRegisterMode }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // OR Voice Login Option
        if (!isRegisterMode) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f).height(1.dp).background(Color(0xFFCBD5E1)))
                Text(
                    text = "  OR  ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8)
                )
                Box(modifier = Modifier.weight(1f).height(1.dp).background(Color(0xFFCBD5E1)))
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedButton(
                onClick = {
                    Toast.makeText(context, "Speak your registered phone number or passphrase", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MicrophoneIcon(modifier = Modifier.size(24.dp), color = Color(0xFF0056C6))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.login_with_voice),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "Tap and speak",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }
    }
}
