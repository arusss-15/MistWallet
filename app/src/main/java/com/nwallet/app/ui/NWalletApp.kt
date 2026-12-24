package com.nwallet.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex

data class WalletTheme(
    val name: String,
    val bgTop: Color,
    val bgBottom: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val accent: Color,
    val accentMuted: Color,
    val cardGradients: List<List<Color>>
)

val walletThemes = listOf(
    WalletTheme(
        name = "Lavender Mist",
        bgTop = Color(0xFF1E1533),
        bgBottom = Color(0xFF0C0814),
        surface = Color(0xFF1C152B),
        surfaceAlt = Color(0xFF281E3D),
        accent = Color(0xFFC5B3FF),
        accentMuted = Color(0xFFA99BC9),
        cardGradients = listOf(
            listOf(Color(0xFF4F3E82), Color(0xFF2A1F49)),
            listOf(Color(0xFF5D49A1), Color(0xFF312459)),
            listOf(Color(0xFF6F58BF), Color(0xFF3A2A6A)),
            listOf(Color(0xFF604C96), Color(0xFF2E224F))
        )
    ),
    WalletTheme(
        name = "Midnight Plum",
        bgTop = Color(0xFF27142C),
        bgBottom = Color(0xFF0D0710),
        surface = Color(0xFF211326),
        surfaceAlt = Color(0xFF2F1C36),
        accent = Color(0xFFE5B3FF),
        accentMuted = Color(0xFFBD9CC9),
        cardGradients = listOf(
            listOf(Color(0xFF683B78), Color(0xFF321B3B)),
            listOf(Color(0xFF7B448D), Color(0xFF3A1F44)),
            listOf(Color(0xFF8E50A3), Color(0xFF452452)),
            listOf(Color(0xFF734284), Color(0xFF361E40))
        )
    ),
    WalletTheme(
        name = "Slate Iris",
        bgTop = Color(0xFF141D2E),
        bgBottom = Color(0xFF080C14),
        surface = Color(0xFF141B29),
        surfaceAlt = Color(0xFF1D273B),
        accent = Color(0xFFB3D0FF),
        accentMuted = Color(0xFF93A6C4),
        cardGradients = listOf(
            listOf(Color(0xFF364F7A), Color(0xFF1B283E)),
            listOf(Color(0xFF3F5D91), Color(0xFF20304C)),
            listOf(Color(0xFF4D6FA8), Color(0xFF263858)),
            listOf(Color(0xFF3D5580), Color(0xFF1F2D45))
        )
    )
)

data class WalletCard(
    val id: String,
    val title: String,
    val subtitle: String,
    val last4: String,
    val balance: Double,
    val gradientIndex: Int,
    val icon: ImageVector
)

data class TxItem(
    val id: String,
    val title: String,
    val category: String,
    val date: String,
    val amount: Double,
    val isIncome: Boolean,
    val cardId: String
)

data class BudgetItem(
    val id: String,
    val name: String,
    val spent: Double,
    val limit: Double,
    val icon: ImageVector
)

data class SavingGoal(
    val id: String,
    val name: String,
    val current: Double,
    val target: Double,
    val icon: ImageVector
)

enum class NavTab { WALLET, BUDGETS, SAVINGS, HISTORY, SETTINGS }

fun formatINR(amount: Double, masked: Boolean, showSign: Boolean = false): String {
    if (masked) return "₹ ******"
    val absVal = kotlin.math.abs(amount).toLong()
    val str = absVal.toString()
    val formatted = if (str.length > 3) {
        val last3 = str.takeLast(3)
        val rest = str.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
        "$rest,$last3"
    } else str
    val prefix = when {
        amount < 0 -> "-₹"
        showSign && amount > 0 -> "+₹"
        else -> "₹"
    }
    return "$prefix$formatted"
}

@Composable
fun NWalletApp() {
    var maskBalances by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(NavTab.WALLET) }
    var themeIndex by remember { mutableIntStateOf(0) }
    var showAddSheet by remember { mutableStateOf(false) }

    val theme = walletThemes[themeIndex]

    val cards = remember {
        mutableStateListOf(
            WalletCard("1", "Primary Checking", "LIQUID", "4821", 142500.0, 0, Icons.Rounded.AccountBalanceWallet),
            WalletCard("2", "High-Yield Savings", "SAVINGS", "9012", 480000.0, 1, Icons.Rounded.Savings),
            WalletCard("3", "Index Portfolio", "INVESTED", "3340", 815200.0, 2, Icons.Rounded.TrendingUp),
            WalletCard("4", "Credit Tracker", "LIABILITY", "2208", -28400.0, 3, Icons.Rounded.CreditCard)
        )
    }

    val transactions = remember {
        mutableStateListOf(
            TxItem("t1", "Third Wave Coffee", "Food & Dining", "Today", 520.0, false, "1"),
            TxItem("t2", "Delhi Metro Pass", "Transport", "Today", 1200.0, false, "1"),
            TxItem("t3", "Monthly Salary", "Income", "Yesterday", 85000.0, true, "1"),
            TxItem("t4", "SIP Mutual Fund", "Investments", "Dec 20", 15000.0, false, "3")
        )
    }

    val budgets = remember {
        mutableStateListOf(
            BudgetItem("b1", "Food & Dining", 4200.0, 8000.0, Icons.Rounded.Restaurant),
            BudgetItem("b2", "Transport", 2150.0, 4000.0, Icons.Rounded.DirectionsSubway),
            BudgetItem("b3", "Shopping", 6800.0, 10000.0, Icons.Rounded.ShoppingBag),
            BudgetItem("b4", "Subscriptions", 1499.0, 2000.0, Icons.Rounded.Subscriptions)
        )
    }

    val goals = remember {
        mutableStateListOf(
            SavingGoal("g1", "Emergency Fund", 240000.0, 300000.0, Icons.Rounded.Shield),
            SavingGoal("g2", "Japan Trip", 85000.0, 200000.0, Icons.Rounded.Flight),
            SavingGoal("g3", "New Tech Gear", 42000.0, 60000.0, Icons.Rounded.LaptopMac)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(theme.bgTop, theme.bgBottom)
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
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (activeTab) {
                        NavTab.WALLET -> "wallet"
                        NavTab.BUDGETS -> "budgets"
                        NavTab.SAVINGS -> "savings"
                        NavTab.HISTORY -> "history"
                        NavTab.SETTINGS -> "settings"
                    },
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
                            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                            .clickable { maskBalances = !maskBalances }
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = if (maskBalances) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle Privacy",
                            tint = theme.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (activeTab == NavTab.SETTINGS) theme.accent
                                else Color.White.copy(alpha = 0.08f)
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                            .clickable {
                                activeTab = if (activeTab == NavTab.SETTINGS) NavTab.WALLET else NavTab.SETTINGS
                            }
                            .padding(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = if (activeTab == NavTab.SETTINGS) theme.bgBottom else theme.accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Main Animated Tab Content
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(120))
                },
                modifier = Modifier.weight(1f),
                label = "tabTransition"
            ) { tab ->
                when (tab) {
                    NavTab.WALLET -> WalletScreen(
                        theme = theme,
                        cards = cards,
                        transactions = transactions,
                        maskBalances = maskBalances,
                        onOpenHistory = { activeTab = NavTab.HISTORY }
                    )
                    NavTab.BUDGETS -> BudgetsScreen(
                        theme = theme,
                        budgets = budgets,
                        maskBalances = maskBalances
                    )
                    NavTab.SAVINGS -> SavingsScreen(
                        theme = theme,
                        goals = goals,
                        maskBalances = maskBalances
                    )
                    NavTab.HISTORY -> HistoryScreen(
                        theme = theme,
                        transactions = transactions,
                        maskBalances = maskBalances,
                        onDeleteTx = { id -> transactions.removeAll { it.id == id } }
                    )
                    NavTab.SETTINGS -> SettingsScreen(
                        theme = theme,
                        currentThemeIndex = themeIndex,
                        maskBalances = maskBalances,
                        onSelectTheme = { themeIndex = it },
                        onToggleMask = { maskBalances = it }
                    )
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
                    .shadow(16.dp, CircleShape)
                    .clip(CircleShape)
                    .background(theme.surfaceAlt.copy(alpha = 0.96f))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .padding(6.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                val navItems = listOf(
                    Triple(NavTab.WALLET, "Wallet", Icons.Rounded.AccountBalanceWallet),
                    Triple(NavTab.BUDGETS, "Budgets", Icons.Rounded.BarChart),
                    Triple(NavTab.SAVINGS, "Savings", Icons.Rounded.Savings),
                    Triple(NavTab.HISTORY, "History", Icons.Rounded.History)
                )
                navItems.forEach { (tab, label, icon) ->
                    val selected = activeTab == tab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) theme.accent.copy(alpha = 0.22f) else Color.Transparent)
                            .clickable { activeTab = tab }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            icon,
                            label,
                            tint = if (selected) Color.White else theme.accentMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            label,
                            color = if (selected) Color.White else theme.accentMuted,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(12.dp, CircleShape)
                    .clip(CircleShape)
                    .background(theme.accent)
                    .clickable { showAddSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, "Add Entry", tint = theme.bgBottom, modifier = Modifier.size(26.dp))
            }
        }

        // Add Transaction Modal Overlay
        if (showAddSheet) {
            AddTransactionDialog(
                theme = theme,
                cards = cards,
                onDismiss = { showAddSheet = false },
                onSave = { title, amount, isIncome, category, cardId ->
                    val newId = "t${System.currentTimeMillis()}"
                    transactions.add(0, TxItem(newId, title, category, "Just now", amount, isIncome, cardId))
                    val idx = cards.indexOfFirst { it.id == cardId }
                    if (idx >= 0) {
                        val c = cards[idx]
                        cards[idx] = c.copy(balance = if (isIncome) c.balance + amount else c.balance - amount)
                    }
                    showAddSheet = false
                }
            )
        }
    }
}

@Composable
private fun WalletScreen(
    theme: WalletTheme,
    cards: List<WalletCard>,
    transactions: List<TxItem>,
    maskBalances: Boolean,
    onOpenHistory: () -> Unit
) {
    var selectedCardId by remember { mutableStateOf<String?>(null) }
    var stackExpanded by remember { mutableFloatStateOf(0f) }

    val totalNetWorth = cards.sumOf { it.balance }
    val liquid = cards.filter { it.subtitle == "LIQUID" }.sumOf { it.balance }
    val savings = cards.filter { it.subtitle == "SAVINGS" }.sumOf { it.balance }
    val invested = cards.filter { it.subtitle == "INVESTED" }.sumOf { it.balance }

    Column(modifier = Modifier.fillMaxSize()) {
        // Net Worth Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(theme.surface)
                .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(24.dp))
                .padding(18.dp)
        ) {
            Text(
                text = "TOTAL BALANCE",
                color = theme.accentMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatINR(totalNetWorth, maskBalances),
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryChip("LIQUID", if (maskBalances) "₹ ****" else formatINR(liquid, false), theme, Modifier.weight(1f))
                SummaryChip("SAVINGS", if (maskBalances) "₹ ****" else formatINR(savings, false), theme, Modifier.weight(1f))
                SummaryChip("INVESTED", if (maskBalances) "₹ ****" else formatINR(invested, false), theme, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Wallet Cards", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (selectedCardId != null) "Tap card again to collapse" else "Swipe down to expand or tap a card",
                    color = theme.accentMuted,
                    fontSize = 12.sp
                )
            }
            Text(
                text = if (selectedCardId != null) "1 / ${cards.size}" else "${cards.size} / ${cards.size}",
                color = theme.accent,
                fontSize = 12.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Animated Apple Wallet Card Stack
        val targetStackHeight = if (selectedCardId != null) 316.dp else (240 + (stackExpanded * 64)).dp
        val stackHeight by animateDpAsState(
            targetValue = targetStackHeight,
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
            label = "stackHeight"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(stackHeight)
                .clip(RoundedCornerShape(24.dp))
                .pointerInput(selectedCardId) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (selectedCardId == null) {
                            stackExpanded = (stackExpanded + dragAmount / 160f).coerceIn(0f, 1f)
                        }
                    }
                }
        ) {
            // Stable order for z-index & spring translation
            val selectedIndex = cards.indexOfFirst { it.id == selectedCardId }
            var tuckedCounter = 0

            cards.forEachIndexed { originalIdx, card ->
                val isSelected = card.id == selectedCardId
                val targetY = when {
                    selectedCardId != null && isSelected -> 0.dp
                    selectedCardId != null -> {
                        val pos = 196 + (tuckedCounter * 36)
                        tuckedCounter++
                        pos.dp
                    }
                    else -> {
                        val collapsed = originalIdx * 18f
                        val expanded = originalIdx * 58f
                        (collapsed + (expanded - collapsed) * stackExpanded).dp
                    }
                }

                val targetScale = when {
                    selectedCardId != null && isSelected -> 1f
                    selectedCardId != null -> 0.96f
                    else -> 1f
                }

                val animatedY by animateDpAsState(
                    targetValue = targetY,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "cardY_${card.id}"
                )

                val animatedScale by animateFloatAsState(
                    targetValue = targetScale,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "cardScale_${card.id}"
                )

                val zOrder = when {
                    isSelected -> 20f
                    selectedIndex != -1 -> originalIdx.toFloat()
                    else -> originalIdx.toFloat()
                }

                WalletCardView(
                    card = card,
                    gradientColors = theme.cardGradients[card.gradientIndex % theme.cardGradients.size],
                    masked = maskBalances,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .offset(y = animatedY)
                        .zIndex(zOrder)
                        .graphicsLayer {
                            scaleX = animatedScale
                            scaleY = animatedScale
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            selectedCardId = if (selectedCardId == card.id) null else card.id
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Static Recent Activity Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(theme.surface)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("• Recent Activity", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    "History →",
                    color = theme.accent,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { onOpenHistory() }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 86.dp)
            ) {
                items(transactions.take(5), key = { it.id }) { tx ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(tx.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("${tx.category} · ${tx.date}", color = theme.accentMuted, fontSize = 11.sp)
                        }
                        Text(
                            text = if (maskBalances) "****" else formatINR(if (tx.isIncome) tx.amount else -tx.amount, false, tx.isIncome),
                            color = if (tx.isIncome) Color(0xFF7CE7B5) else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetsScreen(
    theme: WalletTheme,
    budgets: List<BudgetItem>,
    maskBalances: Boolean
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        items(budgets, key = { it.id }) { b ->
            val ratio = (b.spent / b.limit).toFloat().coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(theme.surface)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(theme.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(b.icon, b.name, tint = theme.accent, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text(b.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("${(ratio * 100).toInt()}% used", color = theme.accentMuted, fontSize = 11.sp)
                        }
                    }
                    Text(
                        text = if (maskBalances) "₹ ****" else "${formatINR(b.spent, false)} / ${formatINR(b.limit, false)}",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (ratio > 0.85f) Color(0xFFFF8F9B) else theme.accent)
                    )
                }
            }
        }
    }
}

@Composable
private fun SavingsScreen(
    theme: WalletTheme,
    goals: List<SavingGoal>,
    maskBalances: Boolean
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        items(goals, key = { it.id }) { g ->
            val ratio = (g.current / g.target).toFloat().coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(theme.surface)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(theme.accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(g.icon, g.name, tint = theme.accent, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text(g.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text("${(ratio * 100).toInt()}% reached", color = theme.accentMuted, fontSize = 11.sp)
                        }
                    }
                    Text(
                        text = formatINR(g.current, maskBalances),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(Color(0xFF7CE7B5))
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Target: ${formatINR(g.target, maskBalances)}",
                    color = theme.accentMuted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun HistoryScreen(
    theme: WalletTheme,
    transactions: List<TxItem>,
    maskBalances: Boolean,
    onDeleteTx: (String) -> Unit
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        items(transactions, key = { it.id }) { tx ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(theme.surface)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(tx.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text("${tx.category} · ${tx.date}", color = theme.accentMuted, fontSize = 12.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (maskBalances) "****" else formatINR(if (tx.isIncome) tx.amount else -tx.amount, false, tx.isIncome),
                        color = if (tx.isIncome) Color(0xFF7CE7B5) else Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete",
                        tint = theme.accentMuted,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onDeleteTx(tx.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    theme: WalletTheme,
    currentThemeIndex: Int,
    maskBalances: Boolean,
    onSelectTheme: (Int) -> Unit,
    onToggleMask: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Theme Picker
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(theme.surface)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Theme Palette", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            walletThemes.forEachIndexed { idx, t ->
                val selected = idx == currentThemeIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) t.accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f))
                        .border(1.dp, if (selected) t.accent else Color.Transparent, RoundedCornerShape(14.dp))
                        .clickable { onSelectTheme(idx) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(t.cardGradients[0]))
                        )
                        Text(t.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                    if (selected) Icon(Icons.Rounded.Check, "Selected", tint = t.accent, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Privacy Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(theme.surface)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Mask Balances", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text("Show ₹ ****** across cards & lists", color = theme.accentMuted, fontSize = 12.sp)
            }
            Switch(
                checked = maskBalances,
                onCheckedChange = onToggleMask,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = theme.bgBottom,
                    checkedTrackColor = theme.accent
                )
            )
        }
    }
}

@Composable
private fun AddTransactionDialog(
    theme: WalletTheme,
    cards: List<WalletCard>,
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, isIncome: Boolean, category: String, cardId: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(false) }
    var selectedCardId by remember { mutableStateOf(cards.firstOrNull()?.id ?: "1") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(theme.surfaceAlt)
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp))
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Log Transaction", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Icon(Icons.Rounded.Close, "Close", tint = theme.accentMuted, modifier = Modifier.clickable { onDismiss() })
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(false to "Expense", true to "Income").forEach { (inc, label) ->
                    val sel = isIncome == inc
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (sel) theme.accent.copy(alpha = 0.25f) else Color(0xFF151021))
                            .border(1.dp, if (sel) theme.accent else Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                            .clickable { isIncome = inc }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Title (e.g. Coffee)", color = theme.accentMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF140F20),
                    unfocusedContainerColor = Color(0xFF140F20),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = theme.accent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.14f)
                )
            )

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                placeholder = { Text("Amount (₹)", color = theme.accentMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF140F20),
                    unfocusedContainerColor = Color(0xFF140F20),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = theme.accent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.14f)
                )
            )

            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && amt > 0) {
                        onSave(title.trim(), amt, isIncome, if (isIncome) "Income" else "General", selectedCardId)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)
            ) {
                Text("Save Entry", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SummaryChip(label: String, value: String, theme: WalletTheme, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(label, color = theme.accentMuted, fontSize = 10.sp, letterSpacing = 0.5.sp)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun WalletCardView(
    card: WalletCard,
    gradientColors: List<Color>,
    masked: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .shadow(14.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(gradientColors))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(24.dp))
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
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(card.icon, card.title, tint = Color(0xFFEDE6FF), modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(card.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(card.subtitle, color = Color(0xFFD6CBF2), fontSize = 10.sp, letterSpacing = 0.8.sp)
                    }
                }
                Text(
                    text = "•••• ${card.last4}",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.22f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Column {
                Text("TRACKED BALANCE", color = Color(0xFFD6CBF2), fontSize = 10.sp, letterSpacing = 0.8.sp)
                Text(
                    text = formatINR(card.balance, masked),
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
