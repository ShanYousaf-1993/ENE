package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.BrandInfo
import com.example.model.PkrFormatter
import com.example.model.ReceiptData
import com.example.ui.theme.EneTheme
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.ThermalDivider
import com.example.ui.theme.ThermalInk
import com.example.ui.theme.ThermalMuted
import com.example.ui.theme.ThermalPaper
import com.example.ui.theme.WhatsAppGreen

private const val RESTAURANT_WHATSAPP_E164 = "923040231684" // 0304-0231684

@Composable
fun ThermalReceiptModal(
    receipt: ReceiptData,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colors = EneTheme.colors

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF505070B))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { /* Block touches to bottom navigation and underlying screens */ }
                )
                .systemBarsPadding()
                .testTag("receipt_modal_scrim"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            // Top status & close bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (receipt.isSyncedToSheets) colors.emeraldContainer else colors.amberContainer,
                    border = BorderStroke(
                        1.dp,
                        if (receipt.isSyncedToSheets) colors.emerald.copy(alpha = 0.5f) else colors.amber.copy(alpha = 0.6f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (receipt.isSyncedToSheets) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (receipt.isSyncedToSheets) colors.emerald else colors.amberBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (receipt.isSyncedToSheets) "Order Sent to Kitchen" else "Saved Locally • Share via WhatsApp",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (receipt.isSyncedToSheets) colors.emerald else colors.amberSoft
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("close_receipt_modal_button")
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Box(
                            modifier = Modifier.padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close receipt",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Thermal Paper Receipt Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
            ) {
                ZigZagEdge(isTop = true)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ThermalPaper)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    // Official ENE Eat N Earn Logo Stamp
                    Image(
                        painter = painterResource(id = R.drawable.img_ene_official_logo),
                        contentDescription = "ENE Eat N Earn Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .height(64.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "ENE • EAT N EARN",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        ),
                        color = ThermalInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "\"${BrandInfo.TAGLINE}\"",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ThermalInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${BrandInfo.ADDRESS}\nHome Delivery / WhatsApp: ${BrandInfo.PHONE}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMono,
                            fontSize = 10.5.sp
                        ),
                        color = ThermalMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "CUSTOMER ORDER RECEIPT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            letterSpacing = 1.4.sp
                        ),
                        color = ThermalMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    DashedReceiptDivider()

                    ReceiptMetaRow("ORDER ID", formatDisplayId(receipt.orderId))
                    if (receipt.customerId.isNotBlank()) {
                        ReceiptMetaRow("CUSTOMER ID", formatDisplayId(receipt.customerId))
                    }
                    ReceiptMetaRow("DATE/TIME", PkrFormatter.formatDateTime(receipt.timestampMillis))
                    ReceiptMetaRow("ORDER TYPE", receipt.orderType.uppercase())
                    ReceiptMetaRow("CUSTOMER", receipt.customerOrTable)
                    if (receipt.customerPhone.isNotBlank()) {
                        ReceiptMetaRow("PHONE", receipt.customerPhone)
                    }
                    ReceiptMetaRow("PAYMENT", receipt.paymentMethod)

                    DashedReceiptDivider()

                    // Items Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ITEM",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ThermalMuted
                        )
                        Text(
                            text = "AMOUNT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = ThermalMuted
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (receipt.items.isNotEmpty()) {
                        receipt.items.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "${item.quantity}x ${item.name}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = ThermalInk,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = PkrFormatter.formatRs(item.lineTotal),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = ThermalInk
                                )
                            }
                        }
                    } else {
                        Text(
                            text = receipt.itemsSummaryText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = JetBrainsMono
                            ),
                            color = ThermalInk
                        )
                    }

                    DashedReceiptDivider()

                    ReceiptMetaRow("SUBTOTAL", PkrFormatter.formatPkr(receipt.subtotalPkr))
                    if (receipt.discountPkr > 0L) {
                        ReceiptMetaRow("DISCOUNT", "- ${PkrFormatter.formatPkr(receipt.discountPkr)}")
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF3ECDD), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "GRAND TOTAL",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = ThermalInk
                        )
                        Text(
                            text = PkrFormatter.formatPkr(receipt.grandTotalPkr),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = ThermalInk
                        )
                    }

                    DashedReceiptDivider()

                    Text(
                        text = "${BrandInfo.QUALITY_SLOGAN}\n${BrandInfo.FOOTER_SLOGAN}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp
                        ),
                        color = ThermalMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ZigZagEdge(isTop = false)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action 1: Share on WhatsApp directly to restaurant number 0304-0231684
            Button(
                onClick = { shareReceiptOnWhatsApp(context, receipt) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = WhatsAppGreen,
                    contentColor = Color(0xFF042610)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("share_whatsapp_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Share on WhatsApp",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action 2: New Order (closes popup and starts a fresh order)
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.surface,
                    contentColor = colors.textPrimary
                ),
                border = BorderStroke(1.dp, colors.border),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("done_receipt_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddShoppingCart,
                    contentDescription = null,
                    tint = colors.amberBright,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "New Order",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
            }
        }
    }
}

@Composable
private fun ReceiptMetaRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = JetBrainsMono,
                fontSize = 11.sp
            ),
            color = ThermalMuted
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = ThermalInk,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun DashedReceiptDivider() {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .height(1.dp)
    ) {
        drawLine(
            color = ThermalDivider,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
    }
}

@Composable
private fun ZigZagEdge(isTop: Boolean) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val teethCount = 26
        val toothWidth = size.width / teethCount
        val path = Path()
        if (isTop) {
            path.moveTo(0f, size.height)
            for (i in 0 until teethCount) {
                val xMid = (i + 0.5f) * toothWidth
                val xEnd = (i + 1) * toothWidth
                path.lineTo(xMid, 0f)
                path.lineTo(xEnd, size.height)
            }
            path.close()
        } else {
            path.moveTo(0f, 0f)
            for (i in 0 until teethCount) {
                val xMid = (i + 0.5f) * toothWidth
                val xEnd = (i + 1) * toothWidth
                path.lineTo(xMid, size.height)
                path.lineTo(xEnd, 0f)
            }
            path.close()
        }
        drawPath(path = path, color = ThermalPaper)
    }
}

private fun formatReceiptPlainText(receipt: ReceiptData): String {
    return buildString {
        appendLine("*ENE • EAT N EARN*")
        appendLine("_${BrandInfo.TAGLINE}_")
        appendLine(BrandInfo.ADDRESS)
        appendLine("Order WhatsApp: ${BrandInfo.PHONE}")
        appendLine("------------------------------")
        appendLine("Order ID: ${formatDisplayId(receipt.orderId)}")
        if (receipt.customerId.isNotBlank()) {
            appendLine("Customer ID: ${formatDisplayId(receipt.customerId)}")
        }
        appendLine("Date: ${PkrFormatter.formatDateTime(receipt.timestampMillis)}")
        appendLine("Type: ${receipt.orderType}")
        appendLine("Customer: ${receipt.customerOrTable}")
        if (receipt.customerPhone.isNotBlank()) {
            appendLine("Phone: ${receipt.customerPhone}")
        }
        appendLine("Payment: ${receipt.paymentMethod}")
        appendLine("------------------------------")
        if (receipt.items.isNotEmpty()) {
            receipt.items.forEach { item ->
                appendLine("${item.quantity}x ${item.name} - ${PkrFormatter.formatRs(item.lineTotal)}")
            }
        } else {
            appendLine(receipt.itemsSummaryText)
        }
        appendLine("------------------------------")
        appendLine("Subtotal: ${PkrFormatter.formatPkr(receipt.subtotalPkr)}")
        if (receipt.discountPkr > 0L) {
            appendLine("Discount: -${PkrFormatter.formatPkr(receipt.discountPkr)}")
        }
        appendLine("*Grand Total: ${PkrFormatter.formatPkr(receipt.grandTotalPkr)}*")
        appendLine("------------------------------")
        append("${BrandInfo.QUALITY_SLOGAN} — ${BrandInfo.FOOTER_SLOGAN}")
    }
}

private fun shareReceiptOnWhatsApp(context: Context, receipt: ReceiptData) {
    val message = formatReceiptPlainText(receipt)
    val waUri = Uri.parse(
        "https://wa.me/$RESTAURANT_WHATSAPP_E164?text=${Uri.encode(message)}"
    )

    val directAttempts = listOf(
        Intent(Intent.ACTION_VIEW, waUri).apply { setPackage("com.whatsapp") },
        Intent(Intent.ACTION_VIEW, waUri).apply { setPackage("com.whatsapp.w4b") },
        Intent(Intent.ACTION_VIEW, waUri)
    )

    for (intent in directAttempts) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return
        } catch (_: ActivityNotFoundException) {
            // Try next handler
        } catch (_: Exception) {
            // Try next handler
        }
    }

    val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "ENE - Eat & Earn Order ${formatDisplayId(receipt.orderId)}")
        putExtra(Intent.EXTRA_TEXT, message)
    }
    try {
        context.startActivity(Intent.createChooser(fallbackIntent, "Share Order Receipt"))
    } catch (_: Exception) {
        // Ignore if no share target exists
    }
}

private fun formatDisplayId(rawId: String): String {
    val clean = rawId.trim()
    return if (clean.startsWith("ENE-", ignoreCase = true) || clean.startsWith("#")) clean else "#$clean"
}
