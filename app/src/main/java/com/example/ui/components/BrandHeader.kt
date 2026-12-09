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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sync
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.API_URL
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
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun EatAndEarnHeader(
    isApiConfigured: Boolean,
    pendingSyncCount: Int,
    isSyncing: Boolean,
    onOpenSettings: () -> Unit,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkSlateDeep)
    ) {
        // Subtle atmospheric culinary banner art behind the top header
        Image(
            painter = painterResource(id = R.drawable.img_ene_kitchen_banner_1796811960037),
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand Logo Badge (ENE) + Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(BrandAmberBright, BrandAmber)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ENE",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color(0xFF1A1002)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Eat & Earn",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.3).sp
                        ),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = BrandAmberSoft,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Faisalabad, Pakistan",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Right Controls: Sheets Connection Status Pill + Sync Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isApiConfigured) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                            contentDescription = "Google Sheets Connection Status",
                            tint = if (isApiConfigured) EmeraldSale else BrandAmberSoft,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = when {
                                isApiConfigured && pendingSyncCount > 0 -> "Sync ($pendingSyncCount)"
                                isApiConfigured -> "Sheets Live"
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
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SheetsSettingsDialog(
    currentUrl: String,
    isConfigured: Boolean,
    onDismiss: () -> Unit,
    onSaveUrl: (String) -> Unit,
    onResetDefault: () -> Unit
) {
    var urlInput by remember(currentUrl) {
        mutableStateOf(if (currentUrl == API_URL && !isConfigured) "" else currentUrl)
    }
    val clipboard = LocalClipboardManager.current
    var copiedPayload by remember { mutableStateOf(false) }

    val sampleJson = """{ "type": "Sale", "orderType": "Dine-In", "customerOrCategory": "Table 4", "itemsOrDescription": "2x Zinger Burger", "paymentMethod": "Cash", "amount": 1100 }"""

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
                            text = "Google Sheets API Setup",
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

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkSlateBg,
                    border = BorderStroke(1.dp, DarkBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "POST Payload Format (text/plain;charset=utf-8)",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandAmberSoft
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DarkSurfaceElevated,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        clipboard.setText(AnnotatedString(sampleJson))
                                        copiedPayload = true
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (copiedPayload) Icons.Rounded.CheckCircle else Icons.Rounded.ContentCopy,
                                        contentDescription = "Copy JSON format",
                                        tint = if (copiedPayload) EmeraldSale else TextSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (copiedPayload) "Copied" else "Copy",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (copiedPayload) EmeraldSale else TextSecondary
                                    )
                                }
                            }
                        }
                        Text(
                            text = sampleJson,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMono,
                                fontSize = 11.sp
                            ),
                            color = TextSecondary
                        )
                    }
                }

                Text(
                    text = "Tip: Deploy your Google Apps Script as Web App with 'Who has access: Anyone'. You can also paste the URL directly into API_URL in GoogleSheetsApi.kt.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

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
                        Text("Cancel", color = TextSecondary)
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

                if (isConfigured) {
                    TextButton(
                        onClick = onResetDefault,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = "Reset to code constant API_URL",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
