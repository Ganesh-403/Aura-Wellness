package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.FocusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArenaScreen(
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val intensity by viewModel.doomscrollIntensity.collectAsState()
    val trackedMsg by viewModel.trackedStatusMsg.collectAsState()
    val listState = rememberLazyListState()

    var activePlatform by remember { mutableStateOf("Instagram") } // Instagram, Twitter/X

    // Intercept scroll event offsets to feed our real-time scroll velocity engine
    LaunchedEffect(listState.firstVisibleItemScrollOffset) {
        if (listState.isScrollInProgress) {
            viewModel.onUserScrollPerformed(velocity = 38f)
        }
    }

    // Typical social slop generated to mimic feed scrolling exhaustion
    val slopFeed = remember(activePlatform) {
        when (activePlatform) {
            "Instagram" -> listOf(
                SlopPost("flex_vacation", "@travel_lux", "Blessed to spend my 4th detox vacation this month in Switzerland! Work-life balances are so key 🏔️✨", "📍 Interlaken, Switzerland", "4.1K", "320"),
                SlopPost("aesthetic_coffee", "@espresso_minimalist", "A 10-second reel of espresso liquid dripping into a ceramic cup in slow motion. Focus on the art of nothingness.", "📍 Kyoto, Japan", "18.2K", "980"),
                SlopPost("influencer_skincare", "@glow_guru", "Get ready with me to go to sleep! Showing 45 separate active beauty serums in real sequence.", "📍 Beverly Hills", "33K", "2K"),
                SlopPost("sponsored_bag", "@street_wear", "The only bag you need this summer. Use promo code SLOP to get 2% off.", "📍 London, UK", "1.5K", "45")
            )
            else -> listOf(
                SlopPost("twitter_argument", "@tech_opinion", "Unpopular opinion: If you are not writing your mobile apps in native assembly language, you are not a real engineer. Debating all comers in comments.", "🧵 1/45 Thread of wisdom", "45", "300"),
                SlopPost("crypt_shill", "@moon_investor", "This coin is up 4000% today. If you missed out, you hate financial freedom. Join private telegram.", "❌ Non-affiliated text", "120", "440"),
                SlopPost("rant_politics", "@angry_citizen", "Why does everything cost money now? In this essay I will explain basic supply chains in an angry tone...", "📎 Medium article link", "89", "500")
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Upper Live scroll monitoring dashboard
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(
                                    if (intensity > 70f) ErrorCrimson else if (intensity > 35f) EnergyAmber else MintLight,
                                    CircleShape
                                )
                        )
                        Text(
                            text = "LIVE SCROLL PARSER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Direct Save Me trigger!
                    IconButton(
                        onClick = { viewModel.loadChallenge("Breathing") },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("manual_intervention_trigger")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = "Save me",
                            tint = MintLight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Scroll Intensity ProgressBar
                LinearProgressIndicator(
                    progress = intensity / 100f,
                    color = if (intensity > 70f) ErrorCrimson else if (intensity > 35f) EnergyAmber else MintLight,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                        .testTag("scrolling_intensity_bar")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = trackedMsg,
                    fontSize = 12.sp,
                    color = if (intensity > 70f) ErrorCrimson else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Drawn velocity: ${(intensity * 12.5).toInt()} dps. Continuous scroll limit triggers at 70%.",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Segment Tabs to select social apps to "simulate"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Instagram", "Twitter/X").forEach { platform ->
                val active = activePlatform == platform
                val activeColor by animateColorAsState(
                    targetValue = if (active) MintPrimary else MaterialTheme.colorScheme.surfaceVariant
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(activeColor)
                        .clickable { activePlatform = platform }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = platform,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Simulated feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("slop_feed_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ArenaTipBanner()
            }

            itemsIndexed(slopFeed) { idx, post ->
                SlopPostCard(
                    post = post,
                    onClickSlop = {
                        viewModel.simulateActiveSocialUsage(activePlatform)
                    }
                )
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MintLight)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Generating more addictive social slop...",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ArenaTipBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(0.2f))
            .border(0.5.dp, MaterialTheme.colorScheme.onSurfaceVariant.copy(0.15f), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Tips",
                tint = MintLight,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = "THE DOOMSCROLL ARENA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MintLight
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Scroll down continuously to simulate doomscrolling in typical feeds. Notice how our live parser increases in intensity on scroll and triggers an AI wellness reset overlay when you lose control!",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

data class SlopPost(
    val id: String,
    val author: String,
    val text: String,
    val meta: String,
    val likes: String,
    val comments: String
)

@Composable
fun SlopPostCard(
    post: SlopPost,
    onClickSlop: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClickSlop() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.White.copy(0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = post.author.drop(1).take(2).uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column {
                        Text(
                            text = post.author,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Sponsored • 3 mins ago",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = post.text,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = post.meta,
                fontSize = 11.sp,
                color = MintLight,
                fontWeight = FontWeight.Medium
            )

            Divider(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PostStat(Icons.Default.FavoriteBorder, post.likes)
                    PostStat(Icons.Default.ChatBubbleOutline, post.comments)
                }

                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun PostStat(icon: ImageVector, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
    }
}
