package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LedgerRecord
import com.example.model.OrderStatus
import com.example.model.PkrFormatter
import com.example.ui.theme.EneTheme
import com.example.ui.theme.JetBrainsMono
import java.net.URLEncoder

enum class OrdersSubTab(val label: String) {
    TRACK("Track"),
    HISTORY("History")
}

@Composable
fun OrdersSegmentedTabs(
    selectedTab: OrdersSubTab,
    activeCount: Int,
    historyCount: Int,
    onSelectTab: (OrdersSubTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EneTheme.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OrdersSubTab.entries.forEach { tab ->
                val selected = selectedTab == tab
                val count = if (tab == OrdersSubTab.TRACK) activeCount else historyCount
                val icon = if (tab == OrdersSubTab.TRACK) Icons.Rounded.LocalShipping else Icons.Rounded.History
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.amber else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag(if (tab == OrdersSubTab.TRACK) "orders_tab_track" else "orders_tab_history")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) colors.onAmber else colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                            ),
                            color = if (selected) colors.onAmber else colors.textPrimary,
                            maxLines = 1
                        )
                        if (count > 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) {
                                    colors.onAmber.copy(alpha = 0.18f)
                                } else if (tab == OrdersSubTab.TRACK) {
                                    colors.amberContainer
                                } else {
                                    colors.surfaceElevated
                                }
                            ) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    ),
                                    color = if (selected) {
                                        colors.onAmber
                                    } else if (tab == OrdersSubTab.TRACK) {
                                        colors.amberBright
                                    } else {
                                        colors.textSecondary
                                    },
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveOrderTrackingCard(
    order: LedgerRecord,
    onViewReceipt: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EneTheme.colors
    val context = LocalContext.current
    val status = order.orderStatus
    val isDelivery = order.orderType.equals("Delivery", ignoreCase = true)
    val orderIdLabel = formatOrderIdBadge(order.id)

    val pulseTransition = rememberInfiniteTransition(label = "live_dot_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val statusHint = when (status) {
        OrderStatus.PENDING -> "Order received by Eat & Earn. Waiting for kitchen confirmation."
        OrderStatus.CONFIRMED -> "Order confirmed! Our kitchen is getting your items ready."
        OrderStatus.PREPARING -> "Freshly preparing your order in the Eat & Earn kitchen."
        OrderStatus.OUT_FOR_DELIVERY -> if (isDelivery) {
            "Rider is on the way with your hot order!"
        } else {
            "Your order is hot and ready for pickup at Eat & Earn!"
        }
        OrderStatus.DELIVERED -> "Order completed."
        OrderStatus.CANCELLED -> "Cancelled by Eat & Earn."
    }

    val noteSplit = order.itemsOrDescription.split(" | Note:", ignoreCase = true)
    val itemsText = noteSplit.firstOrNull().orEmpty().trim()
    val kitchenNote = noteSplit.getOrNull(1)?.trim().orEmpty()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.surface,
        border = BorderStroke(1.2.dp, colors.amber.copy(alpha = 0.55f)),
        shadowElevation = if (colors.isDark) 0.dp else 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("track_order_card_${order.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.amber.copy(alpha = if (colors.isDark) 0.12f else 0.08f),
                            colors.surface
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Order ID, Type & Live Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = orderIdLabel,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.amberBright
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.skyContainer
                    ) {
                        Text(
                            text = order.orderType,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.sky,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.amberContainer,
                    border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .alpha(pulseAlpha)
                                .clip(CircleShape)
                                .background(colors.amberBright)
                        )
                        Text(
                            text = status.displayLabel(order.orderType),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            ),
                            color = colors.amberBright
                        )
                    }
                }
            }

            // 4-Step Live Progress Stepper
            OrderProgressStepper(
                currentStep = status.stepIndex.coerceIn(0, 3),
                isDelivery = isDelivery
            )

            // Live Stage Description Banner
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.bg,
                border = BorderStroke(1.dp, colors.border.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = statusHint,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Moves to History automatically once marked Delivered or Cancelled by Eat & Earn.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = colors.textMuted
                    )
                }
            }

            // Items, Note & Total
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = itemsText.ifBlank { order.itemsOrDescription },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (kitchenNote.isNotBlank()) {
                    Text(
                        text = "Note: $kitchenNote",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.amberSoft,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${order.paymentMethod} • ${PkrFormatter.formatDateTime(order.timestampMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = PkrFormatter.formatPkr(order.amount),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.emerald
                    )
                }
            }

            // Bottom Actions: View Receipt & WhatsApp Kitchen Support (NO self-cancel button)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.bg,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onViewReceipt)
                        .testTag("track_receipt_button_${order.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = colors.amberSoft,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "View Receipt",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.emeraldContainer,
                    border = BorderStroke(1.dp, colors.emerald.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { openOrderWhatsAppSupport(context, orderIdLabel) }
                        .testTag("track_whatsapp_button_${order.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                            contentDescription = "Ask Eat & Earn on WhatsApp about $orderIdLabel",
                            tint = colors.emerald,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "WhatsApp Help",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.emerald
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderProgressStepper(
    currentStep: Int,
    isDelivery: Boolean
) {
    val colors = EneTheme.colors
    val stepLabels = if (isDelivery) {
        listOf("Placed", "Preparing", "On the Way", "Delivered")
    } else {
        listOf("Placed", "Preparing", "Ready", "Completed")
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            stepLabels.indices.forEach { idx ->
                val isCompleted = idx < currentStep
                val isActive = idx == currentStep

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCompleted -> colors.emerald
                                isActive -> colors.amber
                                else -> colors.surfaceElevated
                            }
                        )
                        .border(
                            width = if (isActive) 2.dp else 1.dp,
                            color = when {
                                isCompleted -> colors.emerald
                                isActive -> colors.amberBright
                                else -> colors.border
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isCompleted -> Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        isActive -> Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(colors.onAmber)
                        )
                        else -> Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(colors.textMuted.copy(alpha = 0.4f))
                        )
                    }
                }

                if (idx < stepLabels.lastIndex) {
                    val connectorFilled = idx < currentStep
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (connectorFilled) colors.emerald else colors.border.copy(alpha = 0.7f)
                            )
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            stepLabels.forEachIndexed { idx, label ->
                val isReached = idx <= currentStep
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = if (idx == currentStep) FontWeight.ExtraBold else FontWeight.Medium
                    ),
                    color = when {
                        idx == currentStep -> colors.amberBright
                        isReached -> colors.emerald
                        else -> colors.textMuted
                    },
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun OrderHistoryCard(
    order: LedgerRecord,
    onViewReceipt: () -> Unit,
    onReorderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EneTheme.colors
    val status = order.orderStatus
    val isCancelled = status == OrderStatus.CANCELLED
    val orderIdLabel = formatOrderIdBadge(order.id)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isCancelled) colors.coral.copy(alpha = 0.4f) else colors.border
        ),
        shadowElevation = if (colors.isDark) 0.dp else 1.5.dp,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onViewReceipt)
            .testTag("history_order_card_${order.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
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
                    Text(
                        text = orderIdLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = colors.amberSoft
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.skyContainer
                    ) {
                        Text(
                            text = order.orderType,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = colors.sky,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isCancelled) colors.coralContainer else colors.emeraldContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (isCancelled) Icons.Rounded.Cancel else Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (isCancelled) colors.coral else colors.emerald,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = if (isCancelled) "Cancelled" else "Delivered",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isCancelled) colors.coral else colors.emerald
                            )
                        }
                    }
                }

                Text(
                    text = PkrFormatter.formatPkr(order.amount),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = if (isCancelled) colors.textMuted else colors.emerald
                )
            }

            Text(
                text = order.itemsOrDescription,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "${order.paymentMethod} • ${PkrFormatter.formatDateTime(order.timestampMillis)}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.bg,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onViewReceipt)
                        .testTag("view_receipt_button_${order.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = colors.amberSoft,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "View Receipt",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.amber,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onReorderClick)
                        .testTag("reorder_button_${order.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = "Reorder ${order.id}",
                            tint = colors.onAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Order Again",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.onAmber
                        )
                    }
                }
            }
        }
    }
}

private fun formatOrderIdBadge(rawId: String): String {
    return if (rawId.startsWith("ENE-", ignoreCase = true) || rawId.startsWith("#")) {
        rawId
    } else {
        "#$rawId"
    }
}

private fun openOrderWhatsAppSupport(context: Context, orderIdLabel: String) {
    val msg = "Assalam-o-Alaikum Eat & Earn! Please update me on the status of my order $orderIdLabel."
    val encoded = URLEncoder.encode(msg, "UTF-8")
    val waUri = Uri.parse("https://wa.me/923040231684?text=$encoded")
    val intent = Intent(Intent.ACTION_VIEW, waUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Call or WhatsApp Eat & Earn: 0304-0231684", Toast.LENGTH_SHORT).show()
    }
}
