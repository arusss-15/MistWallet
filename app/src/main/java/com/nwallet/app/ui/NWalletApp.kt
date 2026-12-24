package com.nwallet.app.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

// === UPDATE CONFIG ===
// Replace YOUR_USERNAME and YOUR_REPO with your actual GitHub username and repository name
private const val CURRENT_VERSION_CODE = 5
private const val CURRENT_VERSION_NAME = "1.4"
private const val REPO_URL = "https://github.com/YOUR_USERNAME/YOUR_REPO"
private const val VERSION_CHECK_URL = "https://raw.githubusercontent.com/YOUR_USERNAME/YOUR_REPO/main/version.json"

private const val PREFS_NAME = "nwallet_persistent_store_v1"

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val releaseNotes: String,
    val downloadUrl: String
)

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
        name = "Soft Lavender",
        bgTop = Color(0xFF281C46),
        bgBottom = Color(0xFF140E24),
        surface = Color(0xFF23193B),
        surfaceAlt = Color(0xFF302350),
        accent = Color(0xFFD5C5FF),
        accentMuted = Color(0xFFB5A7DB),
        cardGradients = listOf(
            listOf(Color(0xFF6651A8), Color(0xFF382A61)),
            listOf(Color(0xFF765EC2), Color(0xFF413073)),
            listOf(Color(0xFF876DD6), Color(0xFF4B3782)),
            listOf(Color(0xFF6E58B0), Color(0xFF3B2C66))
        )
    ),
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
        name = "Lilac Dusk",
        bgTop = Color(0xFF332042),
        bgBottom = Color(0xFF160D1E),
        surface = Color(0xFF2B1A38),
        surfaceAlt = Color(0xFF3B254C),
        accent = Color(0xFFE7C2FF),
        accentMuted = Color(0xFFC6A5DB),
        cardGradients = listOf(
            listOf(Color(0xFF794E96), Color(0xFF3E264F)),
            listOf(Color(0xFF8D5CAD), Color(0xFF482D5C)),
            listOf(Color(0xFFA06AC4), Color(0xFF53346A)),
            listOf(Color(0xFF80549E), Color(0xFF422954))
        )
    ),
    WalletTheme(
        name = "Slate Iris",
        bgTop = Color(0xFF1B2740),
        bgBottom = Color(0xFF0B101C),
        surface = Color(0xFF182236),
        surfaceAlt = Color(0xFF22304D),
        accent = Color(0xFFB8D4FF),
        accentMuted = Color(0xFF96ADC9),
        cardGradients = listOf(
            listOf(Color(0xFF3E5A8A), Color(0xFF1E2D47)),
            listOf(Color(0xFF4A6BA3), Color(0xFF253757)),
            listOf(Color(0xFF587EC0), Color(0xFF2B4166)),
            listOf(Color(0xFF456394), Color(0xFF21314C))
        )
    ),
    WalletTheme(
        name = "Mint Quartz",
        bgTop = Color(0xFF172E2A),
        bgBottom = Color(0xFF0A1412),
        surface = Color(0xFF142723),
        surfaceAlt = Color(0xFF1D3832),
        accent = Color(0xFFA8F0D8),
        accentMuted = Color(0xFF8ABFA9),
        cardGradients = listOf(
            listOf(Color(0xFF336E60), Color(0xFF1A3A32)),
            listOf(Color(0xFF3F8574), Color(0xFF1F453B)),
            listOf(Color(0xFF4B9C88), Color(0xFF265448)),
            listOf(Color(0xFF397A6A), Color(0xFF1C3E36))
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
    val iconName: String = "wallet"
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
    val iconName: String = "category"
)

data class SavingGoal(
    val id: String,
    val name: String,
    val current: Double,
    val target: Double,
    val iconName: String = "savings"
)

fun iconForName(name: String): ImageVector = when (name) {
    "savings" -> Icons.Rounded.Savings
    "invested" -> Icons.Rounded.TrendingUp
    "liability" -> Icons.Rounded.CreditCard
    "food" -> Icons.Rounded.Restaurant
    "transport" -> Icons.Rounded.DirectionsSubway
    "shield" -> Icons.Rounded.Shield
    else -> Icons.Rounded.AccountBalanceWallet
}

enum class NavTab(val order: Int) {
    WALLET(0),
    BUDGETS(1),
    SAVINGS(2),
    HISTORY(3),
    SETTINGS(4)
}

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

// === PERSISTENT LOCAL STORAGE (SharedPreferences + JSON) ===
object WalletStorage {
    private fun prefs(context: Context) = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveAll(
        context: Context,
        themeIndex: Int,
        maskBalances: Boolean,
        cards: List<WalletCard>,
        transactions: List<TxItem>,
        budgets: List<BudgetItem>,
        goals: List<SavingGoal>
    ) {
        val cardsArr = JSONArray().apply {
            cards.forEach { c ->
                put(JSONObject().apply {
                    put("id", c.id)
                    put("title", c.title)
                    put("subtitle", c.subtitle)
                    put("last4", c.last4)
                    put("balance", c.balance)
                    put("gradientIndex", c.gradientIndex)
                    put("iconName", c.iconName)
                })
            }
        }
        val txArr = JSONArray().apply {
            transactions.forEach { t ->
                put(JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("category", t.category)
                    put("date", t.date)
                    put("amount", t.amount)
                    put("isIncome", t.isIncome)
                    put("cardId", t.cardId)
                })
            }
        }
        val budgetArr = JSONArray().apply {
            budgets.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("name", b.name)
                    put("spent", b.spent)
                    put("limit", b.limit)
                    put("iconName", b.iconName)
                })
            }
        }
        val goalArr = JSONArray().apply {
            goals.forEach { g ->
                put(JSONObject().apply {
                    put("id", g.id)
                    put("name", g.name)
                    put("current", g.current)
                    put("target", g.target)
                    put("iconName", g.iconName)
                })
            }
        }
        prefs(context).edit()
            .putInt("themeIndex", themeIndex)
            .putBoolean("maskBalances", maskBalances)
            .putString("cards", cardsArr.toString())
            .putString("transactions", txArr.toString())
            .putString("budgets", budgetArr.toString())
            .putString("goals", goalArr.toString())
            .apply()
    }

    fun loadThemeIndex(context: Context): Int = prefs(context).getInt("themeIndex", 0).coerceIn(0, walletThemes.lastIndex)
    fun loadMaskBalances(context: Context): Boolean = prefs(context).getBoolean("maskBalances", false)

    fun loadCards(context: Context): List<WalletCard> {
        val raw = prefs(context).getString("cards", null) ?: return listOf(
            WalletCard("1", "Primary Wallet", "LIQUID", "0001", 0.0, 0, "wallet")
        )
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<WalletCard>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    WalletCard(
                        id = o.getString("id"),
                        title = o.getString("title"),
                        subtitle = o.getString("subtitle"),
                        last4 = o.getString("last4"),
                        balance = o.getDouble("balance"),
                        gradientIndex = o.optInt("gradientIndex", i),
                        iconName = o.optString("iconName", "wallet")
                    )
                )
            }
            if (list.isEmpty()) listOf(WalletCard("1", "Primary Wallet", "LIQUID", "0001", 0.0, 0, "wallet")) else list
        } catch (_: Exception) {
            listOf(WalletCard("1", "Primary Wallet", "LIQUID", "0001", 0.0, 0, "wallet"))
        }
    }

    fun loadTransactions(context: Context): List<TxItem> {
        val raw = prefs(context).getString("transactions", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<TxItem>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    TxItem(
                        id = o.getString("id"),
                        title = o.getString("title"),
                        category = o.getString("category"),
                        date = o.getString("date"),
                        amount = o.getDouble("amount"),
                        isIncome = o.getBoolean("isIncome"),
                        cardId = o.getString("cardId")
                    )
                )
            }
            list
        } catch (_: Exception) { emptyList() }
    }

    fun loadBudgets(context: Context): List<BudgetItem> {
        val raw = prefs(context).getString("budgets", null) ?: return listOf(
            BudgetItem("b1", "Food & Dining", 0.0, 5000.0, "food"),
            BudgetItem("b2", "Transport", 0.0, 2000.0, "transport")
        )
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<BudgetItem>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    BudgetItem(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        spent = o.getDouble("spent"),
                        limit = o.getDouble("limit"),
                        iconName = o.optString("iconName", "category")
                    )
                )
            }
            list
        } catch (_: Exception) { emptyList() }
    }

    fun loadGoals(context: Context): List<SavingGoal> {
        val raw = prefs(context).getString("goals", null) ?: return listOf(
            SavingGoal("g1", "Emergency Fund", 0.0, 50000.0, "shield")
        )
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<SavingGoal>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    SavingGoal(
                        id = o.getString("id"),
                        name = o.getString("name"),
                        current = o.getDouble("current"),
                        target = o.getDouble("target"),
                        iconName = o.optString("iconName", "savings")
                    )
                )
            }
            list
        } catch (_: Exception) { emptyList() }
    }
}

// === GITHUB AUTO-UPDATE CHECKER ===
suspend fun checkForAppUpdate(): UpdateInfo? = withContext(Dispatchers.IO) {
    if (VERSION_CHECK_URL.contains("YOUR_USERNAME")) return@withContext null
    try {
        val conn = (URL(VERSION_CHECK_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 5000
            requestMethod = "GET"
        }
        if (conn.responseCode == 200) {
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val remoteCode = json.optInt("versionCode", CURRENT_VERSION_CODE)
            if (remoteCode > CURRENT_VERSION_CODE) {
                return@withContext UpdateInfo(
                    versionCode = remoteCode,
                    versionName = json.optString("versionName", "New"),
                    releaseNotes = json.optString("releaseNotes", "A newer version is ready to download."),
                    downloadUrl = json.optString("downloadUrl", REPO_URL)
                )
            }
        }
        null
    } catch (_: Exception) {
        null
    }
}

@Composable
fun NWalletApp() {
    val context = LocalContext.current

    var maskBalances by remember { mutableStateOf(WalletStorage.loadMaskBalances(context)) }
    var activeTab by remember { mutableStateOf(NavTab.WALLET) }
    var themeIndex by remember { mutableIntStateOf(WalletStorage.loadThemeIndex(context)) }

    // Update checker state
    var availableUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }

    // Dialog states
    var showAddTxSheet by remember { mutableStateOf(false) }
    var showAddCardSheet by remember { mutableStateOf(false) }
    var showEditNetWorthSheet by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetItem?>(null) }
    var showAddBudgetSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingGoal?>(null) }
    var showAddGoalSheet by remember { mutableStateOf(false) }

    val theme = walletThemes[themeIndex]

    val cards = remember { mutableStateListOf<WalletCard>().apply { addAll(WalletStorage.loadCards(context)) } }
    val transactions = remember { mutableStateListOf<TxItem>().apply { addAll(WalletStorage.loadTransactions(context)) } }
    val budgets = remember { mutableStateListOf<BudgetItem>().apply { addAll(WalletStorage.loadBudgets(context)) } }
    val goals = remember { mutableStateListOf<SavingGoal>().apply { addAll(WalletStorage.loadGoals(context)) } }

    // Helper to save immediately whenever anything changes
    fun persist() {
        WalletStorage.saveAll(context, themeIndex, maskBalances, cards, transactions, budgets, goals)
    }

    // Check GitHub for updates once on app launch
    LaunchedEffect(Unit) {
        val update = checkForAppUpdate()
        if (update != null) {
            availableUpdate = update
            showUpdateDialog = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)))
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppLogoMark(theme = theme, size = 32)
                    Text(
                        text = when (activeTab) {
                            NavTab.WALLET -> "wallet"
                            NavTab.BUDGETS -> "budgets"
                            NavTab.SAVINGS -> "savings"
                            NavTab.HISTORY -> "history"
                            NavTab.SETTINGS -> "settings"
                        },
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.5).sp
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (availableUpdate != null) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF7CE7B5).copy(alpha = 0.22f))
                                .border(1.dp, Color(0xFF7CE7B5), CircleShape)
                                .clickable { showUpdateDialog = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Update", color = Color(0xFF7CE7B5), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                            .clickable {
                                maskBalances = !maskBalances
                                persist()
                            }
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

            // Smooth Directional Slide + Fade Tab Transitions
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    val forward = targetState.order >= initialState.order
                    (slideInHorizontally(
                        animationSpec = tween(260),
                        initialOffsetX = { if (forward) it / 4 else -it / 4 }
                    ) + fadeIn(animationSpec = tween(220))) togetherWith
                    (slideOutHorizontally(
                        animationSpec = tween(200),
                        targetOffsetX = { if (forward) -it / 6 else it / 6 }
                    ) + fadeOut(animationSpec = tween(160)))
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
                        onOpenHistory = { activeTab = NavTab.HISTORY },
                        onAddCardClick = { showAddCardSheet = true },
                        onEditNetWorthClick = { showEditNetWorthSheet = true }
                    )
                    NavTab.BUDGETS -> BudgetsScreen(
                        theme = theme,
                        budgets = budgets,
                        maskBalances = maskBalances,
                        onEditBudget = { editingBudget = it },
                        onAddBudgetClick = { showAddBudgetSheet = true }
                    )
                    NavTab.SAVINGS -> SavingsScreen(
                        theme = theme,
                        goals = goals,
                        cards = cards,
                        maskBalances = maskBalances,
                        onEditGoal = { editingGoal = it },
                        onAddGoalClick = { showAddGoalSheet = true },
                        onEditNetWorthClick = { showEditNetWorthSheet = true }
                    )
                    NavTab.HISTORY -> HistoryScreen(
                        theme = theme,
                        transactions = transactions,
                        maskBalances = maskBalances,
                        onDeleteTx = { id ->
                            val tx = transactions.firstOrNull { it.id == id }
                            if (tx != null) {
                                val idx = cards.indexOfFirst { it.id == tx.cardId }
                                if (idx >= 0) {
                                    val c = cards[idx]
                                    cards[idx] = c.copy(balance = if (tx.isIncome) c.balance - tx.amount else c.balance + tx.amount)
                                }
                                transactions.remove(tx)
                                persist()
                            }
                        }
                    )
                    NavTab.SETTINGS -> SettingsScreen(
                        theme = theme,
                        currentThemeIndex = themeIndex,
                        maskBalances = maskBalances,
                        availableUpdate = availableUpdate,
                        onSelectTheme = {
                            themeIndex = it
                            persist()
                        },
                        onToggleMask = {
                            maskBalances = it
                            persist()
                        },
                        onOpenUpdate = { showUpdateDialog = true }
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
                            .background(if (selected) theme.accent.copy(alpha = 0.24f) else Color.Transparent)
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
                    .clickable { showAddTxSheet = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, "Add Entry", tint = theme.bgBottom, modifier = Modifier.size(26.dp))
            }
        }

        // Smooth Modal Sheets
        SmoothSheetContainer(visible = showAddTxSheet, onDismiss = { showAddTxSheet = false }) {
            AddTransactionDialogContent(
                theme = theme,
                cards = cards,
                onDismiss = { showAddTxSheet = false },
                onSave = { title, amount, isIncome, category, cardId ->
                    val newId = "t${System.currentTimeMillis()}"
                    transactions.add(0, TxItem(newId, title, category, "Just now", amount, isIncome, cardId))
                    val idx = cards.indexOfFirst { it.id == cardId }
                    if (idx >= 0) {
                        val c = cards[idx]
                        cards[idx] = c.copy(balance = if (isIncome) c.balance + amount else c.balance - amount)
                    }
                    if (!isIncome) {
                        val bIdx = budgets.indexOfFirst { it.name.equals(category, ignoreCase = true) }
                        if (bIdx >= 0) {
                            val b = budgets[bIdx]
                            budgets[bIdx] = b.copy(spent = b.spent + amount)
                        }
                    }
                    persist()
                    showAddTxSheet = false
                }
            )
        }

        SmoothSheetContainer(visible = showAddCardSheet, onDismiss = { showAddCardSheet = false }) {
            AddCardDialogContent(
                theme = theme,
                onDismiss = { showAddCardSheet = false },
                onSave = { name, type, last4, balance ->
                    cards.add(
                        WalletCard(
                            id = "c${System.currentTimeMillis()}",
                            title = name,
                            subtitle = type,
                            last4 = last4.ifBlank { "000${cards.size + 1}".takeLast(4) },
                            balance = balance,
                            gradientIndex = cards.size % theme.cardGradients.size,
                            iconName = when (type) {
                                "SAVINGS" -> "savings"
                                "INVESTED" -> "invested"
                                "LIABILITY" -> "liability"
                                else -> "wallet"
                            }
                        )
                    )
                    persist()
                    showAddCardSheet = false
                }
            )
        }

        SmoothSheetContainer(visible = showEditNetWorthSheet, onDismiss = { showEditNetWorthSheet = false }) {
            EditNetWorthDialogContent(
                theme = theme,
                primaryCard = cards.firstOrNull(),
                onDismiss = { showEditNetWorthSheet = false },
                onSave = { newBalance ->
                    if (cards.isNotEmpty()) {
                        cards[0] = cards[0].copy(balance = newBalance)
                        persist()
                    }
                    showEditNetWorthSheet = false
                }
            )
        }

        SmoothSheetContainer(
            visible = editingBudget != null || showAddBudgetSheet,
            onDismiss = { editingBudget = null; showAddBudgetSheet = false }
        ) {
            EditBudgetDialogContent(
                theme = theme,
                existing = editingBudget,
                onDismiss = { editingBudget = null; showAddBudgetSheet = false },
                onSave = { name, spent, limit ->
                    val current = editingBudget
                    if (current != null) {
                        val idx = budgets.indexOfFirst { it.id == current.id }
                        if (idx >= 0) budgets[idx] = current.copy(name = name, spent = spent, limit = limit)
                    } else {
                        budgets.add(BudgetItem("b${System.currentTimeMillis()}", name, spent, limit, "category"))
                    }
                    persist()
                    editingBudget = null
                    showAddBudgetSheet = false
                }
            )
        }

        SmoothSheetContainer(
            visible = editingGoal != null || showAddGoalSheet,
            onDismiss = { editingGoal = null; showAddGoalSheet = false }
        ) {
            EditGoalDialogContent(
                theme = theme,
                existing = editingGoal,
                onDismiss = { editingGoal = null; showAddGoalSheet = false },
                onSave = { name, currentAmt, targetAmt ->
                    val current = editingGoal
                    if (current != null) {
                        val idx = goals.indexOfFirst { it.id == current.id }
                        if (idx >= 0) goals[idx] = current.copy(name = name, current = currentAmt, target = targetAmt)
                    } else {
                        goals.add(SavingGoal("g${System.currentTimeMillis()}", name, currentAmt, targetAmt, "savings"))
                    }
                    persist()
                    editingGoal = null
                    showAddGoalSheet = false
                }
            )
        }

        // Update Available Modal
        SmoothSheetContainer(
            visible = showUpdateDialog && availableUpdate != null,
            onDismiss = { showUpdateDialog = false }
        ) {
            val info = availableUpdate
            if (info != null) {
                SheetCard(theme, "Update Available · v${info.versionName}", { showUpdateDialog = false }) {
                    Text(info.releaseNotes, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showUpdateDialog = false },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Later", color = theme.accentMuted)
                        }
                        Button(
                            onClick = {
                                showUpdateDialog = false
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.downloadUrl))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1.3f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)
                        ) {
                            Text("Update Now", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppLogoMark(theme: WalletTheme, size: Int = 32) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size * 0.3f).dp))
            .background(Brush.linearGradient(listOf(theme.accent, Color(0xFF8B6FE3)))),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.AccountBalanceWallet,
            contentDescription = "Wallet Logo",
            tint = theme.bgBottom,
            modifier = Modifier.size((size * 0.58f).dp)
        )
    }
}

@Composable
private fun SmoothSheetContainer(
    visible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(visible = visible, enter = fadeIn(tween(220)), exit = fadeOut(tween(180))) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDismiss() }
            )
        }
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                initialOffsetY = { it }
            ) + fadeIn(tween(180)),
            exit = slideOutVertically(animationSpec = tween(220), targetOffsetY = { it }) + fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            content()
        }
    }
}

@Composable
private fun WalletScreen(
    theme: WalletTheme,
    cards: List<WalletCard>,
    transactions: List<TxItem>,
    maskBalances: Boolean,
    onOpenHistory: () -> Unit,
    onAddCardClick: () -> Unit,
    onEditNetWorthClick: () -> Unit
) {
    var selectedCardId by remember { mutableStateOf<String?>(null) }
    var stackExpanded by remember { mutableFloatStateOf(0f) }

    val totalNetWorth = cards.sumOf { it.balance }
    val liquid = cards.filter { it.subtitle == "LIQUID" }.sumOf { it.balance }
    val savings = cards.filter { it.subtitle == "SAVINGS" }.sumOf { it.balance }
    val invested = cards.filter { it.subtitle == "INVESTED" }.sumOf { it.balance }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(theme.surface)
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TOTAL BALANCE", color = theme.accentMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable { onEditNetWorthClick() }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.Edit, "Edit Net Worth", tint = theme.accent, modifier = Modifier.size(12.dp))
                    Text("Edit", color = theme.accent, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(formatINR(totalNetWorth, maskBalances), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryChip("LIQUID", if (maskBalances) "₹ ****" else formatINR(liquid, false), theme, Modifier.weight(1f))
                SummaryChip("SAVINGS", if (maskBalances) "₹ ****" else formatINR(savings, false), theme, Modifier.weight(1f))
                SummaryChip("INVESTED", if (maskBalances) "₹ ****" else formatINR(invested, false), theme, Modifier.weight(1f))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Wallet Cards", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = if (cards.size <= 1) "Tap + Card to add more cards"
                    else if (selectedCardId != null) "Tap card again to collapse"
                    else "Swipe down to expand or tap a card",
                    color = theme.accentMuted,
                    fontSize = 12.sp
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(theme.accent.copy(alpha = 0.2f))
                    .border(1.dp, theme.accent.copy(alpha = 0.4f), CircleShape)
                    .clickable { onAddCardClick() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.Add, "Add Card", tint = Color.White, modifier = Modifier.size(14.dp))
                Text("Card", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val targetStackHeight = when {
            cards.size <= 1 -> 192.dp
            selectedCardId != null -> (200 + (cards.size - 1) * 38).dp.coerceAtMost(320.dp)
            else -> (210 + (stackExpanded * 64)).dp
        }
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
                .pointerInput(selectedCardId, cards.size) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (selectedCardId == null && cards.size > 1) {
                            stackExpanded = (stackExpanded + dragAmount / 160f).coerceIn(0f, 1f)
                        }
                    }
                }
        ) {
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
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                    label = "cardY_${card.id}"
                )
                val animatedScale by animateFloatAsState(
                    targetValue = targetScale,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
                    label = "cardScale_${card.id}"
                )
                WalletCardView(
                    card = card,
                    gradientColors = theme.cardGradients[card.gradientIndex % theme.cardGradients.size],
                    masked = maskBalances,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .offset(y = animatedY)
                        .zIndex(if (isSelected) 20f else originalIdx.toFloat())
                        .graphicsLayer { scaleX = animatedScale; scaleY = animatedScale }
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                            if (cards.size > 1) selectedCardId = if (selectedCardId == card.id) null else card.id
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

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
                Text("History →", color = theme.accent, fontSize = 12.sp, modifier = Modifier.clickable { onOpenHistory() })
            }
            Spacer(modifier = Modifier.height(10.dp))
            if (transactions.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f).padding(bottom = 64.dp), contentAlignment = Alignment.Center) {
                    Text("No entries yet · Tap + to add", color = theme.accentMuted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 86.dp)) {
                    items(transactions.take(5), key = { it.id }) { tx ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(tx.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("${tx.category} · ${tx.date}", color = theme.accentMuted, fontSize = 11.sp)
                            }
                            Text(
                                text = if (maskBalances) "****" else formatINR(if (tx.isIncome) tx.amount else -tx.amount, false, tx.isIncome),
                                color = if (tx.isIncome) Color(0xFF7CE7B5) else Color.White,
                                fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                            )
                        }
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
    maskBalances: Boolean,
    onEditBudget: (BudgetItem) -> Unit,
    onAddBudgetClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Monthly Limits", color = theme.accentMuted, fontSize = 13.sp)
            Row(
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.clip(CircleShape).background(theme.accent.copy(alpha = 0.2f)).clickable { onAddBudgetClick() }.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.Add, "Add Budget", tint = Color.White, modifier = Modifier.size(14.dp))
                Text("Add Budget", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 96.dp)) {
            items(budgets, key = { it.id }) { b ->
                val ratio = if (b.limit > 0) (b.spent / b.limit).toFloat().coerceIn(0f, 1f) else 0f
                Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(theme.surface).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp)).padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(theme.accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                                Icon(iconForName(b.iconName), b.name, tint = theme.accent, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text(b.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text("${(ratio * 100).toInt()}% used", color = theme.accentMuted, fontSize = 11.sp)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (maskBalances) "₹ ****" else "${formatINR(b.spent, false)} / ${formatINR(b.limit, false)}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Icon(Icons.Rounded.Edit, "Edit Budget", tint = theme.accent, modifier = Modifier.size(18.dp).clickable { onEditBudget(b) })
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f))) {
                        Box(modifier = Modifier.fillMaxWidth(ratio).fillMaxHeight().clip(CircleShape).background(if (ratio > 0.85f) Color(0xFFFF8F9B) else theme.accent))
                    }
                }
            }
        }
    }
}

@Composable
private fun SavingsScreen(
    theme: WalletTheme,
    goals: List<SavingGoal>,
    cards: List<WalletCard>,
    maskBalances: Boolean,
    onEditGoal: (SavingGoal) -> Unit,
    onAddGoalClick: () -> Unit,
    onEditNetWorthClick: () -> Unit
) {
    val totalNetWorth = cards.sumOf { it.balance }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(22.dp)).background(theme.surface).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp)).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("NET WORTH", color = theme.accentMuted, fontSize = 10.sp, letterSpacing = 0.8.sp)
                Text(formatINR(totalNetWorth, maskBalances), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.08f)).clickable { onEditNetWorthClick() }.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.Edit, "Edit Net Worth", tint = theme.accent, modifier = Modifier.size(14.dp))
                Text("Edit Net Worth", color = theme.accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Savings Goals", color = theme.accentMuted, fontSize = 13.sp)
            Row(
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.clip(CircleShape).background(theme.accent.copy(alpha = 0.2f)).clickable { onAddGoalClick() }.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.Add, "Add Goal", tint = Color.White, modifier = Modifier.size(14.dp))
                Text("Add Goal", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 96.dp)) {
            items(goals, key = { it.id }) { g ->
                val ratio = if (g.target > 0) (g.current / g.target).toFloat().coerceIn(0f, 1f) else 0f
                Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(theme.surface).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp)).padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(modifier = Modifier.size(38.dp).clip(CircleShape).background(theme.accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                                Icon(iconForName(g.iconName), g.name, tint = theme.accent, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text(g.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text("${(ratio * 100).toInt()}% reached", color = theme.accentMuted, fontSize = 11.sp)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(formatINR(g.current, maskBalances), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Rounded.Edit, "Edit Goal", tint = theme.accent, modifier = Modifier.size(18.dp).clickable { onEditGoal(g) })
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f))) {
                        Box(modifier = Modifier.fillMaxWidth(ratio).fillMaxHeight().clip(CircleShape).background(Color(0xFF7CE7B5)))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Target: ${formatINR(g.target, maskBalances)}", color = theme.accentMuted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun HistoryScreen(theme: WalletTheme, transactions: List<TxItem>, maskBalances: Boolean, onDeleteTx: (String) -> Unit) {
    if (transactions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(bottom = 80.dp), contentAlignment = Alignment.Center) {
            Text("No transactions logged yet", color = theme.accentMuted, fontSize = 14.sp)
        }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 96.dp)) {
            items(transactions, key = { it.id }) { tx ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(theme.surface).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp)).padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tx.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text("${tx.category} · ${tx.date}", color = theme.accentMuted, fontSize = 12.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (maskBalances) "****" else formatINR(if (tx.isIncome) tx.amount else -tx.amount, false, tx.isIncome),
                            color = if (tx.isIncome) Color(0xFF7CE7B5) else Color.White,
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                        )
                        Icon(Icons.Rounded.DeleteOutline, "Delete", tint = theme.accentMuted, modifier = Modifier.size(18.dp).clickable { onDeleteTx(tx.id) })
                    }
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
    availableUpdate: UpdateInfo?,
    onSelectTheme: (Int) -> Unit,
    onToggleMask: (Boolean) -> Unit,
    onOpenUpdate: () -> Unit
) {
    val context = LocalContext.current
    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(bottom = 96.dp)) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(theme.surface).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Theme Palette", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                walletThemes.forEachIndexed { idx, t ->
                    val selected = idx == currentThemeIndex
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (selected) t.accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f)).border(1.dp, if (selected) t.accent else Color.Transparent, RoundedCornerShape(14.dp)).clickable { onSelectTheme(idx) }.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(modifier = Modifier.size(20.dp).clip(CircleShape).background(Brush.linearGradient(t.cardGradients[0])))
                            Text(t.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                        if (selected) Icon(Icons.Rounded.Check, "Selected", tint = t.accent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(theme.surface).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp)).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Mask Balances", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text("Show ₹ ****** across cards & lists", color = theme.accentMuted, fontSize = 12.sp)
                }
                Switch(
                    checked = maskBalances, onCheckedChange = onToggleMask,
                    colors = SwitchDefaults.colors(checkedThumbColor = theme.bgBottom, checkedTrackColor = theme.accent)
                )
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(theme.surface).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppLogoMark(theme = theme, size = 34)
                    Column {
                        Text("wallet · v$CURRENT_VERSION_NAME", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Thank you for trusting this little app with your peace of mind.", color = theme.accentMuted, fontSize = 12.sp)
                    }
                }
                if (availableUpdate != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF7CE7B5).copy(alpha = 0.16f)).clickable { onOpenUpdate() }.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("New update v${availableUpdate.versionName} available!", color = Color(0xFF7CE7B5), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Rounded.Download, "Download Update", tint = Color(0xFF7CE7B5), modifier = Modifier.size(18.dp))
                    }
                }
                Text(
                    text = "⚠️ Note: Your data is saved safely on your device across updates—only clearing app storage or uninstalling will reset it.",
                    color = Color(0xFFFFD699), fontSize = 12.sp, lineHeight = 17.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(theme.accent.copy(alpha = 0.16f)).clickable {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL)))
                    }.padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Star, "Star on GitHub", tint = theme.accent, modifier = Modifier.size(18.dp))
                        Text("Star this repo on GitHub", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Icon(Icons.Rounded.OpenInNew, "Open", tint = theme.accent, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SheetCard(theme: WalletTheme, title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().imePadding().padding(12.dp).clip(RoundedCornerShape(28.dp)).background(theme.surfaceAlt).border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp)).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.align(Alignment.CenterHorizontally).width(38.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Icon(Icons.Rounded.Close, "Close", tint = theme.accentMuted, modifier = Modifier.clickable { onDismiss() })
        }
        content()
    }
}

@Composable
private fun darkFieldColors(theme: WalletTheme) = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = Color(0xFF140F20),
    unfocusedContainerColor = Color(0xFF140F20),
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = theme.accent,
    unfocusedBorderColor = Color.White.copy(alpha = 0.14f)
)

@Composable
private fun AddTransactionDialogContent(
    theme: WalletTheme, cards: List<WalletCard>, onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, isIncome: Boolean, category: String, cardId: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf("Food & Dining") }
    var selectedCardId by remember { mutableStateOf(cards.firstOrNull()?.id ?: "1") }

    SheetCard(theme, "Log Transaction", onDismiss) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(false to "Expense", true to "Income").forEach { (inc, label) ->
                val sel = isIncome == inc
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(if (sel) theme.accent.copy(alpha = 0.25f) else Color(0xFF151021)).border(1.dp, if (sel) theme.accent else Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp)).clickable { isIncome = inc }.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) { Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium) }
            }
        }
        OutlinedTextField(value = title, onValueChange = { title = it }, placeholder = { Text("Title (e.g. Coffee)", color = theme.accentMuted) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        OutlinedTextField(value = amountText, onValueChange = { amountText = it }, placeholder = { Text("Amount (₹)", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        OutlinedTextField(value = category, onValueChange = { category = it }, placeholder = { Text("Category", color = theme.accentMuted) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        Button(
            onClick = {
                val amt = amountText.toDoubleOrNull() ?: 0.0
                if (title.isNotBlank() && amt > 0) onSave(title.trim(), amt, isIncome, category.ifBlank { "General" }, selectedCardId)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)
        ) { Text("Save Entry", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun AddCardDialogContent(theme: WalletTheme, onDismiss: () -> Unit, onSave: (name: String, type: String, last4: String, balance: Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("LIQUID") }
    var last4 by remember { mutableStateOf("") }
    var balanceText by remember { mutableStateOf("0") }

    SheetCard(theme, "Add Wallet Card", onDismiss) {
        OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Card Name (e.g. HDFC Savings)", color = theme.accentMuted) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("LIQUID", "SAVINGS", "INVESTED", "LIABILITY").forEach { t ->
                val sel = type == t
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (sel) theme.accent.copy(alpha = 0.25f) else Color(0xFF151021)).border(1.dp, if (sel) theme.accent else Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp)).clickable { type = t }.padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) { Text(t, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = last4, onValueChange = { last4 = it.take(4) }, placeholder = { Text("Last 4", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
            OutlinedTextField(value = balanceText, onValueChange = { balanceText = it }, placeholder = { Text("Balance (₹)", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1.5f), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        }
        Button(
            onClick = { if (name.isNotBlank()) onSave(name.trim(), type, last4.trim(), balanceText.toDoubleOrNull() ?: 0.0) },
            modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)
        ) { Text("Add Card", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun EditNetWorthDialogContent(theme: WalletTheme, primaryCard: WalletCard?, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var balanceText by remember(primaryCard) { mutableStateOf(primaryCard?.balance?.toLong()?.toString() ?: "0") }
    SheetCard(theme, "Edit Primary Balance", onDismiss) {
        OutlinedTextField(value = balanceText, onValueChange = { balanceText = it }, placeholder = { Text("Balance (₹)", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        Button(
            onClick = { onSave(balanceText.toDoubleOrNull() ?: 0.0) },
            modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)
        ) { Text("Update Balance", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun EditBudgetDialogContent(theme: WalletTheme, existing: BudgetItem?, onDismiss: () -> Unit, onSave: (String, Double, Double) -> Unit) {
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var spent by remember(existing) { mutableStateOf(existing?.spent?.toLong()?.toString() ?: "0") }
    var limit by remember(existing) { mutableStateOf(existing?.limit?.toLong()?.toString() ?: "5000") }

    SheetCard(theme, if (existing != null) "Edit Budget" else "New Budget", onDismiss) {
        OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Category Name", color = theme.accentMuted) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = spent, onValueChange = { spent = it }, placeholder = { Text("Spent (₹)", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
            OutlinedTextField(value = limit, onValueChange = { limit = it }, placeholder = { Text("Limit (₹)", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        }
        Button(
            onClick = { if (name.isNotBlank()) onSave(name.trim(), spent.toDoubleOrNull() ?: 0.0, limit.toDoubleOrNull() ?: 5000.0) },
            modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)
        ) { Text("Save Budget", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun EditGoalDialogContent(theme: WalletTheme, existing: SavingGoal?, onDismiss: () -> Unit, onSave: (String, Double, Double) -> Unit) {
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var current by remember(existing) { mutableStateOf(existing?.current?.toLong()?.toString() ?: "0") }
    var target by remember(existing) { mutableStateOf(existing?.target?.toLong()?.toString() ?: "50000") }

    SheetCard(theme, if (existing != null) "Edit Goal" else "New Savings Goal", onDismiss) {
        OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Goal Name", color = theme.accentMuted) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = current, onValueChange = { current = it }, placeholder = { Text("Saved (₹)", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
            OutlinedTextField(value = target, onValueChange = { target = it }, placeholder = { Text("Target (₹)", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        }
        Button(
            onClick = { if (name.isNotBlank()) onSave(name.trim(), current.toDoubleOrNull() ?: 0.0, target.toDoubleOrNull() ?: 50000.0) },
            modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)
        ) { Text("Save Goal", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun SummaryChip(label: String, value: String, theme: WalletTheme, modifier: Modifier = Modifier) {
    Column(modifier = modifier.clip(RoundedCornerShape(14.dp)).background(Color.White.copy(alpha = 0.06f)).padding(horizontal = 10.dp, vertical = 8.dp)) {
        Text(label, color = theme.accentMuted, fontSize = 10.sp, letterSpacing = 0.5.sp)
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun WalletCardView(card: WalletCard, gradientColors: List<Color>, masked: Boolean, modifier: Modifier = Modifier) {
    Box(modifier = modifier.shadow(14.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(gradientColors)).border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(24.dp)).padding(18.dp)) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                        Icon(iconForName(card.iconName), card.title, tint = Color(0xFFF3EEFF), modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(card.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(card.subtitle, color = Color(0xFFE0D6F8), fontSize = 10.sp, letterSpacing = 0.8.sp)
                    }
                }
                Text(
                    text = "•••• ${card.last4}", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp,
                    modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.22f)).padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Column {
                Text("TRACKED BALANCE", color = Color(0xFFE0D6F8), fontSize = 10.sp, letterSpacing = 0.8.sp)
                Text(formatINR(card.balance, masked), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
