package com.example.pubmanager.ui.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pubmanager.R
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    onEventsClick: () -> Unit = {},
    onFamiliesClick: () -> Unit = {},
    onProductsClick: () -> Unit = {},
    onEmailsClick: () -> Unit = {},
    onUpdateClick: () -> Unit = {},
    updateEnabled: Boolean = false,
    updateBusy: Boolean = false,
    isOnline: Boolean = true
) {
    val snackbarHostState = remember { SnackbarHostState() }

    val showUpdate = isOnline && updateEnabled
    val cardWidth = 360.dp

    val updateClickable = showUpdate && !updateBusy

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.pub_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 22.dp)
        ) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            Column(modifier = Modifier.fillMaxSize()) {

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(18.dp),
                    tonalElevation = 2.dp,
                    shadowElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.main_title),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        MagicSubtitleOnce(
                            fullText = "המקום בו הקסם מתחיל",
                            style = MaterialTheme.typography.bodyLarge.merge(
                                TextStyle(
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 1.2.sp,
                                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.95f),
                                    shadow = Shadow(
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                        offset = androidx.compose.ui.geometry.Offset(0f, 2f),
                                        blurRadius = 6f
                                    )
                                )
                            )
                        )
                    }
                }

                Spacer(Modifier.height(22.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentWidth(Alignment.Start),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    HomeActionCard(
                        title = stringResource(R.string.events),
                        subtitle = "Manage nights & dates",
                        icon = Icons.Default.Event,
                        onClick = onEventsClick,
                        modifier = Modifier.width(cardWidth),
                        enabled = true
                    )

                    HomeActionCard(
                        title = stringResource(R.string.families),
                        subtitle = "People & groups",
                        icon = Icons.Default.Groups,
                        onClick = onFamiliesClick,
                        modifier = Modifier.width(cardWidth),
                        enabled = true
                    )

                    HomeActionCard(
                        title = stringResource(R.string.products),
                        subtitle = "Drinks & prices",
                        icon = Icons.Default.LocalBar,
                        onClick = onProductsClick,
                        modifier = Modifier.width(cardWidth),
                        enabled = true
                    )

                    HomeActionCard(
                        title = stringResource(R.string.emails),
                        subtitle = "Receipts & exports",
                        icon = Icons.Default.Email,
                        onClick = onEmailsClick,
                        modifier = Modifier.width(cardWidth),
                        enabled = true
                    )

                    HomeActionCard(
                        title = stringResource(R.string.update),
                        subtitle = when {
                            !isOnline -> "Offline – connect to check updates"
                            showUpdate && updateBusy -> "Updating…"
                            showUpdate -> "New version available"
                            else -> "Up to date ✅"
                        },
                        icon = when {
                            !isOnline -> Icons.Default.WifiOff
                            showUpdate -> Icons.Default.SystemUpdate
                            else -> Icons.Default.CheckCircle
                        },
                        onClick = { onUpdateClick() },
                        modifier = Modifier.width(cardWidth),
                        enabled = updateClickable,
                        dimWhenDisabled = true
                    )
                }
            }
        }
    }
}

@Composable
private fun MagicSubtitleOnce(
    fullText: String,
    style: TextStyle
) {
    var text by remember { mutableStateOf("") }
    var done by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (done) return@LaunchedEffect

        for (i in 1..fullText.length) {
            text = fullText.substring(0, i)
            delay(80)
        }

        delay(1400)

        for (i in 0..fullText.length) {
            text = fullText.substring(i, fullText.length)
            delay(70)
        }

        done = true
    }

    Text(
        text = text,
        style = style,
        maxLines = 1
    )
}

@Composable
private fun HomeActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    dimWhenDisabled: Boolean = false
) {
    val contentAlpha = if (!enabled && dimWhenDisabled) 0.45f else 1f
    val elevation = if (enabled) 6.dp else 2.dp

    Surface(
        modifier = modifier
            .height(110.dp)
            .alpha(contentAlpha)
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        tonalElevation = 3.dp,
        shadowElevation = elevation,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
            )
        }
    }
}
