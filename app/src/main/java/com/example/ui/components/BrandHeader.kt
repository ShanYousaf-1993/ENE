package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BrandInfo
import com.example.ui.theme.EneTheme

private const val ENE_WHATSAPP_E164 = "923040231684"
private const val ENE_PHONE_DIAL = "03040231684"

/**
 * Opens ENE - Eat & Earn contact cleanly via WhatsApp if installed,
 * falling back to Android's Phone Dialer (no CALL_PHONE permission required).
 */
fun openRestaurantContact(context: Context) {
    val waUri = Uri.parse("https://wa.me/$ENE_WHATSAPP_E164")
    val waAttempts = listOf(
        Intent(Intent.ACTION_VIEW, waUri).apply { setPackage("com.whatsapp") },
        Intent(Intent.ACTION_VIEW, waUri).apply { setPackage("com.whatsapp.w4b") }
    )
    for (intent in waAttempts) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return
        } catch (_: ActivityNotFoundException) {
            // Try next option
        } catch (_: Exception) {
            // Try next option
        }
    }

    try {
        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$ENE_PHONE_DIAL")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(dialIntent)
    } catch (_: Exception) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, waUri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        } catch (_: Exception) {
            // Ignore if no handler exists
        }
    }
}

/**
 * Opens Eat N Earn location (Main Samundri Road, Hari Singh Pul, Faisalabad) in Google Maps
 * or browser fallback — requires zero location permissions.
 */
fun openRestaurantDirections(context: Context) {
    val encodedQuery = Uri.encode("${BrandInfo.NAME}, ${BrandInfo.ADDRESS}")
    val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encodedQuery")).apply {
        setPackage("com.google.android.apps.maps")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(geoIntent)
        return
    } catch (_: Exception) {
        // Fallback to any map/browser handler
    }

    val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$encodedQuery")
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    } catch (_: Exception) {
        // Ignore if no handler exists
    }
}

@Composable
fun CustomerHeader(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = EneTheme.colors
    val context = LocalContext.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.bgDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_ene_feast_hero_1796989896270),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = if (colors.isDark) 0.22f else 0.08f,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            colors.bgDeep.copy(alpha = 0.96f),
                            colors.bg.copy(alpha = 0.84f),
                            colors.bgDeep.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EneLogoBadge()
            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = BrandInfo.NAME,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = (-0.3).sp
                            ),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = BrandInfo.TAGLINE,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.amberSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.emeraldContainer,
                            border = BorderStroke(1.dp, colors.emerald.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(colors.emerald)
                                )
                                Text(
                                    text = "Open",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.emerald
                                )
                            }
                        }

                        // Dual Light / Dark Mode Switch Button
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surface,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("theme_toggle_button")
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
                }

                // Full address cleanly shown without truncation + 1-tap Google Maps directions
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { openRestaurantDirections(context) }
                        .padding(vertical = 2.dp)
                        .testTag("header_location_address")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = "Open Eat & Earn in Google Maps",
                        tint = colors.amberSoft,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Samundri Road, Hari Singh Pul",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = colors.textSecondary,
                        maxLines = 2
                    )
                    Icon(
                        imageVector = Icons.Rounded.Directions,
                        contentDescription = "Get Directions",
                        tint = colors.amberBright,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EneLogoBadge() {
    val colors = EneTheme.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0A0B0E),
        border = BorderStroke(1.2.dp, colors.amber.copy(alpha = 0.85f)),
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
