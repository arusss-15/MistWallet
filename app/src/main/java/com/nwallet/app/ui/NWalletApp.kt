package com.nwallet.app.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

data class WalletCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val last4: String,
    val balance: String,
    val colors: List<Color>,
    val icon: ImageVector
)

data class TxItem(
    val id: String,
    val title: String,
    val meta: String,
    val amount: String,
    val isIncome: Boolean
)

@Composable
fun NWalletApp() {
    var maskBalances by remember { mutableStateOf(false) }
    var selectedCardId by remember { mutableStateOf<String?>(null) }
    var stackExpanded by remember { mutableFloatStateOf(0f) } // 0f collapsed, 1f expanded
    var activeTab by remember { mutableIntStateOf(0) }

    val cards = remember {
        listOf(
            WalletCard("1", "Primary Checking", "LIQUID", "4821", "₹1,42,500",
                listOf(Color(0xFF4A3B7A), Color(0xFF281F45)), Icons.Rounded.AccountBalanceWallet),
            WalletCard("2", "High-Yield Savings", "SAVINGS", "9012", "₹4,80,000",
                listOf(Color(0xFF564396), Color(0xFF2E2252)), Icons.Rounded.Savings),
            WalletCard("3", "Index Portfolio", "INVESTED", "3340", "₹8,15,200",
                listOf(Color(0xFF6B53B8), Color(0xFF352861)), Icons.Rounded.TrendingUp),
            WalletCard("4", "Credit Tracker", "LIABILITY", "2208", "-₹28,400",
                listOf(Color(0xFF5A488C), Color(0xFF2A2046)), Icons.Rounded.CreditCard)
        )
    }

    val transactions = remember {
        listOf(
            TxItem("t1", "Third Wave Coffee", "Food & Dining · Today", "-₹520", false),
            TxItem("t2", "Delhi Metro Pass", "Transport · Today", "-₹1,200", false),
            TxItem("t3", "Monthly Salary", "Income · Yesterday", "+₹85,000", true)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF171126), Color(0xFF0B0812))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Minimal lowercase header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "wallet",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.5).sp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                            .clickable { maskBalances = !maskBalances }
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = if (maskBalances) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle Privacy",
                            tint = Color(0xFFD6C7FF),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = Color(0xFFD6C7FF),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Net Worth summary pill
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1A1429))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                    .padding(18.dp)
            ) {
                Text(
                    text = "TOTAL BALANCE",
                    color = Color(0xFFA89EC4),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (maskBalances) "₹ ******" else "₹14,09,300",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryChip("LIQUID", if (maskBalances) "₹ ****" else "₹1.43L", Modifier.weight(1f))
                    SummaryChip("SAVINGS", if (maskBalances) "₹ ****" else "₹4.80L", Modifier.weight(1f))
                    SummaryChip("INVESTED", if (maskBalances) "₹ ****" else "₹8.15L", Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Wallet Cards", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text("Swipe down to expand or tap a card", color = Color(0xFF9C91B8), fontSize = 12.sp)
                }
                Text(
                    text = "${cards.size} / ${cards.size}",
                    color = Color(0xFFD6C7FF),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive 120Hz Apple Wallet Card Stack
            val stackHeight = if (selectedCardId != null) 316.dp else 280.dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stackHeight)
                    .clip(RoundedCornerShape(24.dp))
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { _, dragAmount ->
                            if (selectedCardId == null) {
                                // Down fans open, Up collapses
                                stackExpanded = (stackExpanded + dragAmount / 180f).coerceIn(0f, 1f)
                            }
                        }
                    }
            ) {
                val ordered = if (selectedCardId != null) {
                    val sel = cards.firstOrNull { it.id == selectedCardId }
                    val rest = cards.filter { it.id != selectedCardId }
                    if (sel != null) listOf(sel) + rest else cards
                } else cards

                ordered.forEachIndexed { index, card ->
                    val targetY = if (selectedCardId != null) {
                        if (index == 0) 0.dp else (196 + (index - 1) * 36).dp
                    } else {
                        val collapsed = (index * 18).dp
                        val expanded = (index * 58).dp
                        collapsed + (expanded - collapsed) * stackExpanded
                    }

                    val animatedY by animateDpAsState(
                        targetValue = targetY,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "cardY"
                    )

                    WalletCardView(
                        card = card,
                        masked = maskBalances,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .offset(y = animatedY)
                            .zIndex(if (selectedCardId == card.id) 10f else index.toFloat())
                            .clickable {
                                selectedCardId = if (selectedCardId == card.id) null else card.id
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Recent Activity static frosted box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1A1429))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("• Recent Activity", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("History →", color = Color(0xFFB8A3FF), fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 86.dp)
                ) {
                    items(transactions) { tx ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(tx.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(tx.meta, color = Color(0xFF9C91B8), fontSize = 11.sp)
                            }
                            Text(
                                text = if (maskBalances) "****" else tx.amount,
                                color = if (tx.isIncome) Color(0xFF7CE7B5) else Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Floating Bottom Dock
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(Color(0xFF1F1830).copy(alpha = 0.96f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                val tabs = listOf(
                    "Wallet" to Icons.Rounded.AccountBalanceWallet,
                    "Budgets" to Icons.Rounded.BarChart,
                    "Savings" to Icons.Rounded.Savings,
                    "History" to Icons.Rounded.History
                )
                tabs.forEachIndexed { idx, (label, icon) ->
                    val selected = activeTab == idx
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) Color(0xFF3E3063) else Color.Transparent)
                            .clickable { activeTab = idx }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(icon, label, tint = if (selected) Color.White else Color(0xFF9C91B8), modifier = Modifier.size(18.dp))
                        Text(label, color = if (selected) Color.White else Color(0xFF9C91B8), fontSize = 10.sp)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFC5B3FF))
                    .clickable { /* Add transaction action */ },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, "Add", tint = Color(0xFF1A1429), modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun SummaryChip(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(label, color = Color(0xFF9C91B8), fontSize = 10.sp, letterSpacing = 0.5.sp)
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun WalletCardView(
    card: WalletCard,
    masked: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(card.colors))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
            .padding(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(card.icon, card.title, tint = Color(0xFFE6DCFF), modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(card.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(card.subtitle, color = Color(0xFFD0C4F0), fontSize = 10.sp, letterSpacing = 0.8.sp)
                    }
                }
                Text(
                    text = "•••• ${card.last4}",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Column {
                Text("TRACKED BALANCE", color = Color(0xFFD0C4F0), fontSize = 10.sp, letterSpacing = 0.8.sp)
                Text(
                    text = if (masked) "₹ ******" else card.balance,
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
