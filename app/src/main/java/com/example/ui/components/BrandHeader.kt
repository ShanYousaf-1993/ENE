package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.API_URL
import com.example.data.APPS_SCRIPT_TEMPLATE
import com.example.model.BrandInfo
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandAmberBright
import com.example.ui.theme.BrandAmberContainer
import com.example.ui.theme.BrandAmberSoft
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSlateBg
import com.example.ui.theme.DarkSlateDeep
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.EmeraldSale
import com.example.ui.theme.EmeraldSaleContainer
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CustomerHeader(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkSlateDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_ene_official_quality),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.28f,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            DarkSlateDeep.copy(alpha = 0.94f),
                            DarkSlateBg.copy(alpha = 0.78f),
                            DarkSlateDeep.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                EneLogoBadge()
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = BrandInfo.NAME,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.3).sp
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = BrandInfo.TAGLINE,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = BrandAmberSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = BrandAmberSoft,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "Hari Singh Pul • ${BrandInfo.PHONE}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = EmeraldSaleContainer,
                border = BorderStroke(1.dp, EmeraldSale.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(EmeraldSale)
                    )
                    Text(
                        text = "Open Now",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSale
                    )
                }
            }
        }
    }
}

@Composable
fun EatAndEarnHeader(
    isApiConfigured: Boolean,
    pendingSyncCount: Int,
    isSyncing: Boolean,
    onOpenSettings: () -> Unit,
    onRefreshClick: () -> Unit,
    onSwitchToCustomer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkSlateDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_ene_official_quality),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.25f,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            DarkSlateDeep.copy(alpha = 0.94f),
                            DarkSlateBg.copy(alpha = 0.78f),
                            DarkSlateDeep.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                EneLogoBadge()
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = BrandInfo.NAME,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            letterSpacing = (-0.3).sp
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Admin POS • ${BrandInfo.TAGLINE}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandAmberSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isApiConfigured) EmeraldSaleContainer else BrandAmberContainer,
                    border = BorderStroke(
                        1.dp,
                        if (isApiConfigured) EmeraldSale.copy(alpha = 0.5f) else BrandAmber.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier
                        .testTag("sheets_status_button")
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onOpenSettings)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isApiConfigured) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                            contentDescription = "Google Sheets Connection Status",
                            tint = if (isApiConfigured) EmeraldSale else BrandAmberSoft,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = when {
                                isApiConfigured && pendingSyncCount > 0 -> "Sync ($pendingSyncCount)"
                                isApiConfigured -> "Sheets"
                                else -> "Set API"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isApiConfigured) EmeraldSale else BrandAmberSoft
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("header_refresh_button")
                        .clip(CircleShape)
                        .clickable(enabled = !isSyncing, onClick = onRefreshClick)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = BrandAmberBright
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh Google Sheets",
                                tint = TextPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = DarkSurfaceElevated,
                    border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("switch_to_customer_button")
                        .clip(CircleShape)
                        .clickable(onClick = onSwitchToCustomer)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = "Switch to Customer View",
                            tint = BrandAmberSoft,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EneLogoBadge() {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0A0B0E),
        border = BorderStroke(1.2.dp, BrandAmber.copy(alpha = 0.85f)),
        modifier = Modifier.size(46.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_ene_launcher_mark),
            contentDescription = "ENE Eat N Earn Official Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun SheetsSettingsDialog(
    currentUrl: String,
    isConfigured: Boolean,
    onDismiss: () -> Unit,
    onSaveUrl: (String) -> Unit,
    onResetDefault: () -> Unit,
    onUpdateAdminPin: (String) -> Unit
) {
    var urlInput by remember(currentUrl) {
        mutableStateOf(if (currentUrl == API_URL && !isConfigured) "" else currentUrl)
    }
    var newPinInput by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current
    var copiedScript by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = DarkSurface,
            border = BorderStroke(1.dp, DarkBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BrandAmberContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = BrandAmberSoft
                        )
                    }
                    Column {
                        Text(
                            text = "Admin & Google Sheets Setup",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = if (isConfigured) "Connected to Apps Script Web App" else "Paste your Apps Script /exec URL",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isConfigured) EmeraldSale else BrandAmberSoft
                        )
                    }
                }

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Apps Script Web App URL") },
                    placeholder = {
                        Text(
                            "https://script.google.com/macros/s/.../exec",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    singleLine = false,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandAmberBright,
                        unfocusedBorderColor = DarkBorder,
                        focusedLabelColor = BrandAmberSoft,
                        unfocusedLabelColor = TextSecondary,
                        cursorColor = BrandAmberBright,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sheets_url_input")
                )

                // Copyable Apps Script Code.gs for both "Users" and "Transactions" sheets
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkSlateBg,
                    border = BorderStroke(1.dp, DarkBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Code,
                                    contentDescription = null,
                                    tint = BrandAmberSoft,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Apps Script (Orders + Users + Menu)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrandAmberSoft
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DarkSurfaceElevated,
                                modifier = Modifier
                                    .testTag("copy_apps_script_button")
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        clipboard.setText(AnnotatedString(APPS_SCRIPT_TEMPLATE))
                                        copiedScript = true
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (copiedScript) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy Apps Script Code",
                                        tint = if (copiedScript) EmeraldSale else TextSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (copiedScript) "Copied!" else "Copy Code.gs",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (copiedScript) EmeraldSale else TextSecondary
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Paste into Google Apps Script → Deploy as Web App (Execute as: Me, Access: Anyone). Syncs 3 tabs automatically: Transactions (Orders & Expenses), Users (Customer sign-ups), and Menu (2-way editable items & prices).",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Close", color = TextSecondary)
                    }
                    Button(
                        onClick = { onSaveUrl(urlInput) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandAmber,
                            contentColor = Color(0xFF1F1202)
                        ),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("save_sheets_url_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save & Sync", fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = DarkBorder.copy(alpha = 0.6f))

                // Update Admin PIN Section
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CHANGE ADMIN PIN",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newPinInput,
                            onValueChange = { newPinInput = it.filter { ch -> ch.isDigit() }.take(8) },
                            placeholder = { Text("New PIN (4+ digits)", color = TextMuted) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = BrandAmberSoft,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandAmberBright,
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                onUpdateAdminPin(newPinInput)
                                newPinInput = ""
                            },
                            enabled = newPinInput.length >= 4,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DarkSurfaceElevated,
                                contentColor = BrandAmberSoft
                            ),
                            border = BorderStroke(1.dp, BrandAmber.copy(alpha = 0.6f)),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Update", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (isConfigured) {
                    TextButton(
                        onClick = onResetDefault,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = "Reset to built-in API_URL",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
