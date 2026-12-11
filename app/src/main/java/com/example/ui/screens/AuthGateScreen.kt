package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BrandInfo
import com.example.ui.components.openRestaurantContact
import com.example.ui.theme.EneTheme
import com.example.ui.theme.JetBrainsMono
import com.example.viewmodel.AuthMode
import com.example.viewmodel.AuthUiState

@Composable
fun AuthGateScreen(
    state: AuthUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSelectMode: (AuthMode) -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onSubmitAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EneTheme.colors
    val context = LocalContext.current
    val isLoginMode = state.mode == AuthMode.LOGIN
    val canContinue = state.fullName.trim().isNotEmpty() &&
        state.phone.trim().isNotEmpty()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgDeep),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Official ENE Eat N Earn Hero Brand Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF08090C))
                    .statusBarsPadding()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_ene_official_banner),
                        contentDescription = "ENE Eat N Earn - Where Cravings Come True",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surface.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 12.dp, end = 14.dp)
                            .size(48.dp)
                            .testTag("auth_theme_toggle_button")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleTheme)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                                tint = colors.amberBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF08090C),
                                    colors.bgDeep
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.amberContainer,
                            border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.75f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = colors.amberBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = BrandInfo.QUALITY_SLOGAN,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.amberSoft
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .testTag("auth_phone_contact_button")
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { openRestaurantContact(context) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Phone,
                                    contentDescription = null,
                                    tint = colors.amberSoft,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = BrandInfo.PHONE,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                    color = colors.textPrimary
                                )
                            }
                        }
                    }

                    Text(
                        text = BrandInfo.FOOTER_SLOGAN,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = colors.amberSoft,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = BrandInfo.ADDRESS,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Strictly Customer-Only Login (Default) & Sign Up Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
                shadowElevation = if (colors.isDark) 0.dp else 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Mode Switcher: Login (Default) | Sign Up
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.bg,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AuthModeSegment(
                                label = "Login",
                                selected = isLoginMode,
                                onClick = { onSelectMode(AuthMode.LOGIN) },
                                tag = "auth_mode_login_tab",
                                modifier = Modifier.weight(1f)
                            )
                            AuthModeSegment(
                                label = "Sign Up",
                                selected = !isLoginMode,
                                onClick = { onSelectMode(AuthMode.SIGN_UP) },
                                tag = "auth_mode_signup_tab",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isLoginMode) "Customer Login" else "Create Customer Account",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (isLoginMode) {
                                "Sign in with your registered name and mobile number to order."
                            } else {
                                "Register once to order fresh food, deals & receive your Customer ID."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }

                    OutlinedTextField(
                        value = state.fullName,
                        onValueChange = onNameChange,
                        label = { Text("Full Name *") },
                        placeholder = { Text("e.g., Bilal Ahmed", color = colors.textMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = colors.amberSoft
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = authFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_name_input")
                    )

                    OutlinedTextField(
                        value = state.phone,
                        onValueChange = onPhoneChange,
                        label = { Text("Mobile / WhatsApp Number *") },
                        placeholder = { Text("e.g., 0304-0231684", color = colors.textMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Phone,
                                contentDescription = null,
                                tint = colors.amberSoft
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        colors = authFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_phone_input")
                    )

                    if (!isLoginMode) {
                        OutlinedTextField(
                            value = state.email,
                            onValueChange = onEmailChange,
                            label = { Text("Email (Optional)") },
                            placeholder = { Text("name@example.com", color = colors.textMuted) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = null,
                                    tint = colors.amberSoft
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            colors = authFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_input")
                        )
                    }

                    Text(
                        text = if (isLoginMode) {
                            "Full Name and Mobile / WhatsApp Number are required."
                        } else {
                            "Full Name and Mobile / WhatsApp Number are required. Email is optional."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )

                    if (state.validationError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.coralContainer,
                            border = BorderStroke(1.dp, colors.coral.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = state.validationError,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.coralText,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (state.showSwitchToLoginAction) {
                                    OutlinedButton(
                                        onClick = { onSelectMode(AuthMode.LOGIN) },
                                        border = BorderStroke(1.dp, colors.amberBright),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("switch_to_login_from_error_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Login,
                                            contentDescription = null,
                                            tint = colors.amberBright,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Switch to Login",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = colors.amberBright
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onSubmitAuth,
                        enabled = !state.isSubmitting && canContinue,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.amber,
                            contentColor = colors.onAmber,
                            disabledContainerColor = colors.amber.copy(alpha = 0.35f),
                            disabledContentColor = colors.textSecondary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag(
                                if (isLoginMode) "customer_login_submit_button"
                                else "customer_register_submit_button"
                            )
                    ) {
                        if (state.isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = colors.onAmber
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isLoginMode) "Logging in..." else "Registering...",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        } else {
                            Icon(
                                imageVector = if (isLoginMode) Icons.AutoMirrored.Rounded.Login else Icons.Rounded.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isLoginMode) "Login to Menu & Deals" else "Sign Up & Continue",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            )
                        }
                    }

                    // Helper footer switcher
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isLoginMode) "New to Eat & Earn?" else "Already have an account?",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                        TextButton(
                            onClick = {
                                onSelectMode(if (isLoginMode) AuthMode.SIGN_UP else AuthMode.LOGIN)
                            },
                            modifier = Modifier.testTag("auth_footer_switch_button")
                        ) {
                            Text(
                                text = if (isLoginMode) "Sign Up" else "Login",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.amberBright
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun AuthModeSegment(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val colors = EneTheme.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) colors.amber else Color.Transparent,
        modifier = modifier
            .height(48.dp)
            .testTag(tag)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                ),
                color = if (selected) colors.onAmber else colors.textSecondary
            )
        }
    }
}

@Composable
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = EneTheme.colors.amberBright,
    unfocusedBorderColor = EneTheme.colors.border,
    focusedLabelColor = EneTheme.colors.amberSoft,
    unfocusedLabelColor = EneTheme.colors.textSecondary,
    focusedContainerColor = EneTheme.colors.bg,
    unfocusedContainerColor = EneTheme.colors.bg,
    cursorColor = EneTheme.colors.amberBright,
    focusedTextColor = EneTheme.colors.textPrimary,
    unfocusedTextColor = EneTheme.colors.textPrimary
)
