package com.nwallet.app.ui

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.geometry.Offset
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
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

// === UPDATE CONFIG ===
private const val CURRENT_VERSION_CODE = 9
private const val CURRENT_VERSION_NAME = "1.8"
private const val REPO_URL = "https://github.com/arusss-15/MistWallet"
private const val VERSION_CHECK_URL = "https://raw.githubusercontent.com/arusss-15/MistWallet/main/version.json"

private const val PREFS_NAME = "nwallet_persistent_store_v1"

private val DEFAULT_EXPENSE_CATEGORIES = listOf(
    "Transport",
    "Food/Dining",
    "Hangout",
    "Grocery",
    "Shopping",
    "Others"
)

private val DEFAULT_INCOME_CATEGORIES = listOf(
    "Salary",
    "Freelance",
    "Gift",
    "Allowance",
    "Refund",
    "Investment",
    "Others"
)

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val releaseNotes: String,
    val downloadUrl: String,
    val apkUrl: String
)

data class WalletTheme(
    val name: String,
    val bgTop: Color,
    val bgBottom: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val accent: Color,
    val accentMuted: Color,
    val dotColor: Color,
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
        dotColor = Color(0xFFFFFFFF).copy(alpha = 0.055f),
        cardGradients = listOf(
            listOf(Color(0xFF6B56A8), Color(0xFF3E306E)),
            listOf(Color(0xFF815BB5), Color(0xFF4A3173)),
            listOf(Color(0xFF6D74CC), Color(0xFF3A4185)),
            listOf(Color(0xFF9C6BC4), Color(0xFF533470))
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
        dotColor = Color(0xFFFFFFFF).copy(alpha = 0.045f),
        cardGradients = listOf(
            listOf(Color(0xFF5A4594), Color(0xFF2D2152)),
            listOf(Color(0xFF6D4CA8), Color(0xFF37245C)),
            listOf(Color(0xFF5960B0), Color(0xFF2B2F63)),
            listOf(Color(0xFF8258A6), Color(0xFF402857))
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
        dotColor = Color(0xFFFFFFFF).copy(alpha = 0.055f),
        cardGradients = listOf(
            listOf(Color(0xFF7D4EA3), Color(0xFF402657)),
            listOf(Color(0xFF995BB5), Color(0xFF4E2B61)),
            listOf(Color(0xFF7356AD), Color(0xFF39285E)),
            listOf(Color(0xFFB368B8), Color(0xFF5C3161))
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
        dotColor = Color(0xFFFFFFFF).copy(alpha = 0.05f),
        cardGradients = listOf(
            listOf(Color(0xFF3E5A8A), Color(0xFF1E2D47)),
            listOf(Color(0xFF4A6FB0), Color(0xFF253A5E)),
            listOf(Color(0xFF525AA6), Color(0xFF282D5C)),
            listOf(Color(0xFF3E728A), Color(0xFF1D3B4A))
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
        dotColor = Color(0xFFFFFFFF).copy(alpha = 0.05f),
        cardGradients = listOf(
            listOf(Color(0xFF336E60), Color(0xFF1A3A32)),
            listOf(Color(0xFF3D857A), Color(0xFF1E453F)),
            listOf(Color(0xFF397D65), Color(0xFF1C4034)),
            listOf(Color(0xFF366E7A), Color(0xFF1B3A40))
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
        goals: List<SavingGoal>,
        expenseCategories: List<String>,
        incomeCategories: List<String>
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
        val expCatArr = JSONArray().apply { expenseCategories.forEach { put(it) } }
        val incCatArr = JSONArray().apply { incomeCategories.forEach { put(it) } }
        prefs(context).edit()
            .putInt("themeIndex", themeIndex)
            .putBoolean("maskBalances", maskBalances)
            .putString("cards", cardsArr.toString())
            .putString("transactions", txArr.toString())
            .putString("budgets", budgetArr.toString())
            .putString("goals", goalArr.toString())
            .putString("categories", expCatArr.toString())
            .putString("incomeCategories", incCatArr.toString())
            .apply()
    }

    fun loadThemeIndex(context: Context): Int = prefs(context).getInt("themeIndex", 0).coerceIn(0, walletThemes.lastIndex)
    fun loadMaskBalances(context: Context): Boolean = prefs(context).getBoolean("maskBalances", false)

    fun loadExpenseCategories(context: Context): List<String> {
        val raw = prefs(context).getString("categories", null) ?: return DEFAULT_EXPENSE_CATEGORIES
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) list.add(arr.getString(i))
            if (list.none { it.equals("Others", ignoreCase = true) }) list.add("Others")
            if (list.isEmpty()) DEFAULT_EXPENSE_CATEGORIES else list
        } catch (_: Exception) { DEFAULT_EXPENSE_CATEGORIES }
    }

    fun loadIncomeCategories(context: Context): List<String> {
        val raw = prefs(context).getString("incomeCategories", null) ?: return DEFAULT_INCOME_CATEGORIES
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<String>()
            for (i in 0 until arr.length()) list.add(arr.getString(i))
            if (list.none { it.equals("Others", ignoreCase = true) }) list.add("Others")
            if (list.isEmpty()) DEFAULT_INCOME_CATEGORIES else list
        } catch (_: Exception) { DEFAULT_INCOME_CATEGORIES }
    }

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
            BudgetItem("b1", "Food/Dining", 0.0, 5000.0, "food"),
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

// === GITHUB AUTO-UPDATE CHECKER + ONE-TAP DOWNLOADMANAGER INSTALLER ===
suspend fun checkForAppUpdate(): UpdateInfo? = withContext(Dispatchers.IO) {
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
                val dl = json.optString("downloadUrl", REPO_URL)
                val apk = json.optString("apkUrl", "$REPO_URL/releases/latest/download/app-release.apk")
                return@withContext UpdateInfo(
                    versionCode = remoteCode,
                    versionName = json.optString("versionName", "New"),
                    releaseNotes = json.optString("releaseNotes", "A newer version is ready to install."),
                    downloadUrl = dl,
                    apkUrl = apk
                )
            }
        }
        null
    } catch (_: Exception) {
        null
    }
}

fun startOneTapApkUpdate(
    context: Context,
    info: UpdateInfo,
    onStatus: (String) -> Unit,
    onFinished: () -> Unit
) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            onStatus("Allow 'Install unknown apps' once, then tap Update again.")
            val permIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(permIntent)
            onFinished()
            return
        }

        val fileName = "mist-wallet-v${info.versionName}.apk"
        val destFile = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName)
        if (destFile.exists()) destFile.delete()

        val request = DownloadManager.Request(Uri.parse(info.apkUrl))
            .setTitle("MistWallet v${info.versionName}")
            .setDescription("Downloading update...")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(true)

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val downloadId = dm.enqueue(request)
        onStatus("Downloading v${info.versionName}...")

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                val id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
                if (id == downloadId) {
                    try { ctx.unregisterReceiver(this) } catch (_: Exception) {}
                    try {
                        val apkUri = FileProvider.getUriForFile(
                            ctx,
                            "${ctx.packageName}.fileprovider",
                            destFile
                        )
                        val installIntent = Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(apkUri, "application/vnd.android.package-archive")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        ctx.startActivity(installIntent)
                        onStatus("Ready — confirm install prompt.")
                    } catch (_: Exception) {
                        onStatus("Opening release page...")
                        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(info.downloadUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                    onFinished()
                }
            }
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED
        )
    } catch (_: Exception) {
        onStatus("Opening GitHub Releases...")
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(info.downloadUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        onFinished()
    }
}

@Composable
fun NWalletApp() {
    val context = LocalContext.current

    var maskBalances by remember { mutableStateOf(WalletStorage.loadMaskBalances(context)) }
    var activeTab by remember { mutableStateOf(NavTab.WALLET) }
    var themeIndex by remember { mutableIntStateOf(WalletStorage.loadThemeIndex(context)) }

    var availableUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var updateStatusText by remember { mutableStateOf("") }

    var showAddTxSheet by remember { mutableStateOf(false) }
    var showAddCardSheet by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<WalletCard?>(null) }
    var editingBudget by remember { mutableStateOf<BudgetItem?>(null) }
    var showAddBudgetSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<SavingGoal?>(null) }
    var showAddGoalSheet by remember { mutableStateOf(false) }

    val theme = walletThemes[themeIndex]

    val cards = remember { mutableStateListOf<WalletCard>().apply { addAll(WalletStorage.loadCards(context)) } }
    val transactions = remember { mutableStateListOf<TxItem>().apply { addAll(WalletStorage.loadTransactions(context)) } }
    val budgets = remember { mutableStateListOf<BudgetItem>().apply { addAll(WalletStorage.loadBudgets(context)) } }
    val goals = remember { mutableStateListOf<SavingGoal>().apply { addAll(WalletStorage.loadGoals(context)) } }
    val expenseCategories = remember { mutableStateListOf<String>().apply { addAll(WalletStorage.loadExpenseCategories(context)) } }
    val incomeCategories = remember { mutableStateListOf<String>().apply { addAll(WalletStorage.loadIncomeCategories(context)) } }

    fun persist() {
        WalletStorage.saveAll(context, themeIndex, maskBalances, cards, transactions, budgets, goals, expenseCategories, incomeCategories)
    }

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
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spacing = 22.dp.toPx()
            val radius = 1.2.dp.toPx()
            var y = 0f
            while (y < size.height) {
                var x = 0f
                while (x < size.width) {
                    drawCircle(color = theme.dotColor, radius = radius, center = Offset(x, y))
                    x += spacing
                }
                y += spacing
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppLogoMark(theme = theme, size = 32)
                    Text(
                        text = when (activeTab) {
                            NavTab.WALLET -> "wallet"
                            NavTab.BUDGETS -> "budgets"
                            NavTab.SAVINGS -> "savings"
                            NavTab.HISTORY -> "history"
                            NavTab.SETTINGS -> "settings"
                        },
                        color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (availableUpdate != null) {
                        Box(
                            modifier = Modifier.clip(CircleShape).background(Color(0xFF7CE7B5).copy(alpha = 0.22f)).border(1.dp, Color(0xFF7CE7B5), CircleShape).clickable { showUpdateDialog = true }.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Update", color = Color(0xFF7CE7B5), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Box(
                        modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.08f)).border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape).clickable { maskBalances = !maskBalances; persist() }.padding(10.dp)
                    ) {
                        Icon(if (maskBalances) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, "Toggle Privacy", tint = theme.accent, modifier = Modifier.size(18.dp))
                    }
                    Box(
                        modifier = Modifier.clip(CircleShape).background(if (activeTab == NavTab.SETTINGS) theme.accent else Color.White.copy(alpha = 0.08f)).border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape).clickable { activeTab = if (activeTab == NavTab.SETTINGS) NavTab.WALLET else NavTab.SETTINGS }.padding(10.dp)
                    ) {
                        Icon(Icons.Rounded.Settings, "Settings", tint = if (activeTab == NavTab.SETTINGS) theme.bgBottom else theme.accent, modifier = Modifier.size(18.dp))
                    }
                }
            }

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    val forward = targetState.order >= initialState.order
                    (slideInHorizontally(animationSpec = tween(260), initialOffsetX = { if (forward) it / 4 else -it / 4 }) + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(animationSpec = tween(200), targetOffsetX = { if (forward) -it / 6 else it / 6 }) + fadeOut(tween(160)))
                },
                modifier = Modifier.weight(1f),
                label = "tabTransition"
            ) { tab ->
                when (tab) {
                    NavTab.WALLET -> WalletScreen(theme, cards, transactions, maskBalances, { activeTab = NavTab.HISTORY }, { showAddCardSheet = true })
                    NavTab.BUDGETS -> BudgetsScreen(theme, budgets, maskBalances, { editingBudget = it }, { showAddBudgetSheet = true })
                    NavTab.SAVINGS -> SavingsScreen(
                        theme = theme,
                        goals = goals,
                        cards = cards,
                        maskBalances = maskBalances,
                        onEditGoal = { editingGoal = it },
                        onAddGoalClick = { showAddGoalSheet = true },
                        onEditCard = { editingCard = it }
                    )
                    NavTab.HISTORY -> HistoryScreen(theme, transactions, cards, maskBalances) { id ->
                        val tx = transactions.firstOrNull { it.id == id }
                        if (tx != null) {
                            val idx = cards.indexOfFirst { it.id == tx.cardId }
                            if (idx >= 0) {
                                val c = cards[idx]
                                cards[idx] = c.copy(balance = if (tx.isIncome) c.balance - tx.amount else c.balance + tx.amount)
                            }
                            if (!tx.isIncome) {
                                val bIdx = budgets.indexOfFirst { it.name.equals(tx.category, ignoreCase = true) }
                                if (bIdx >= 0) {
                                    val b = budgets[bIdx]
                                    budgets[bIdx] = b.copy(spent = (b.spent - tx.amount).coerceAtLeast(0.0))
                                }
                            }
                            transactions.remove(tx)
                            persist()
                        }
                    }
                    NavTab.SETTINGS -> SettingsScreen(theme, themeIndex, maskBalances, availableUpdate, { themeIndex = it; persist() }, { maskBalances = it; persist() }, { showUpdateDialog = true })
                }
            }
        }

        // Floating Bottom Dock
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 14.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).shadow(16.dp, CircleShape).clip(CircleShape).background(theme.surfaceAlt.copy(alpha = 0.94f)).border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape).padding(6.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf(
                    Triple(NavTab.WALLET, "Wallet", Icons.Rounded.AccountBalanceWallet),
                    Triple(NavTab.BUDGETS, "Budgets", Icons.Rounded.BarChart),
                    Triple(NavTab.SAVINGS, "Savings", Icons.Rounded.Savings),
                    Triple(NavTab.HISTORY, "History", Icons.Rounded.History)
                ).forEach { (tab, label, icon) ->
                    val selected = activeTab == tab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clip(CircleShape).background(if (selected) theme.accent.copy(alpha = 0.24f) else Color.Transparent).clickable { activeTab = tab }.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(icon, label, tint = if (selected) Color.White else theme.accentMuted, modifier = Modifier.size(18.dp))
                        Text(label, color = if (selected) Color.White else theme.accentMuted, fontSize = 10.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }
            Box(
                modifier = Modifier.size(56.dp).shadow(12.dp, CircleShape).clip(CircleShape).background(theme.accent).clickable { showAddTxSheet = true },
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
                expenseCategories = expenseCategories,
                incomeCategories = incomeCategories,
                onDismiss = { showAddTxSheet = false },
                onSave = { title, amount, isIncome, category, cardId ->
                    if (isIncome) {
                        if (incomeCategories.none { it.equals(category, ignoreCase = true) }) {
                            val othersIdx = incomeCategories.indexOfFirst { it.equals("Others", ignoreCase = true) }
                            if (othersIdx >= 0) incomeCategories.add(othersIdx, category) else incomeCategories.add(category)
                        }
                    } else {
                        if (expenseCategories.none { it.equals(category, ignoreCase = true) }) {
                            val othersIdx = expenseCategories.indexOfFirst { it.equals("Others", ignoreCase = true) }
                            if (othersIdx >= 0) expenseCategories.add(othersIdx, category) else expenseCategories.add(category)
                        }
                    }
                    transactions.add(0, TxItem("t${System.currentTimeMillis()}", title, category, "Just now", amount, isIncome, cardId))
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
            AddCardDialogContent(theme, { showAddCardSheet = false }) { name, type, last4, balance ->
                cards.add(
                    WalletCard(
                        id = "c${System.currentTimeMillis()}", title = name, subtitle = type,
                        last4 = last4.ifBlank { "000${cards.size + 1}".takeLast(4) },
                        balance = balance, gradientIndex = cards.size % theme.cardGradients.size,
                        iconName = when (type) { "SAVINGS" -> "savings"; "INVESTED" -> "invested"; "LIABILITY" -> "liability"; else -> "wallet" }
                    )
                )
                persist()
                showAddCardSheet = false
            }
        }

        // Edit Card Balance Sheet (+/- adjustment)
        SmoothSheetContainer(visible = editingCard != null, onDismiss = { editingCard = null }) {
            val targetCard = editingCard
            if (targetCard != null) {
                AdjustCardBalanceDialogContent(
                    theme = theme,
                    card = targetCard,
                    onDismiss = { editingCard = null },
                    onSave = { delta, isAdd ->
                        val idx = cards.indexOfFirst { it.id == targetCard.id }
                        if (idx >= 0) {
                            val c = cards[idx]
                            val updatedBalance = if (isAdd) c.balance + delta else c.balance - delta
                            cards[idx] = c.copy(balance = updatedBalance)
                            persist()
                        }
                        editingCard = null
                    }
                )
            }
        }

        SmoothSheetContainer(visible = editingBudget != null || showAddBudgetSheet, onDismiss = { editingBudget = null; showAddBudgetSheet = false }) {
            EditBudgetDialogContent(theme, editingBudget, { editingBudget = null; showAddBudgetSheet = false }) { name, spent, limit ->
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
        }

        SmoothSheetContainer(visible = editingGoal != null || showAddGoalSheet, onDismiss = { editingGoal = null; showAddGoalSheet = false }) {
            EditGoalDialogContent(theme, editingGoal, { editingGoal = null; showAddGoalSheet = false }) { name, currentAmt, targetAmt ->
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
        }

        // One-Tap In-App Update Modal
        SmoothSheetContainer(visible = showUpdateDialog && availableUpdate != null, onDismiss = { if (!isDownloadingUpdate) showUpdateDialog = false }) {
            val info = availableUpdate
            if (info != null) {
                SheetCard(theme, "Update Available · v${info.versionName}", { if (!isDownloadingUpdate) showUpdateDialog = false }) {
                    Text(info.releaseNotes, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
                    if (updateStatusText.isNotBlank()) {
                        Text(updateStatusText, color = Color(0xFF7CE7B5), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showUpdateDialog = false },
                            enabled = !isDownloadingUpdate,
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("Later", color = theme.accentMuted) }
                        Button(
                            onClick = {
                                if (!isDownloadingUpdate) {
                                    isDownloadingUpdate = true
                                    startOneTapApkUpdate(
                                        context = context,
                                        info = info,
                                        onStatus = { updateStatusText = it },
                                        onFinished = { isDownloadingUpdate = false }
                                    )
                                }
                            },
                            modifier = Modifier.weight(1.4f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)
                        ) {
                            Text(if (isDownloadingUpdate) "Downloading..." else "Install Update", fontWeight = FontWeight.SemiBold)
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
        modifier = Modifier.size(size.dp).clip(RoundedCornerShape((size * 0.3f).dp)).background(Brush.linearGradient(listOf(theme.accent, Color(0xFF8B6FE3)))),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.AccountBalanceWallet, "Wallet Logo", tint = theme.bgBottom, modifier = Modifier.size((size * 0.58f).dp))
    }
}

@Composable
private fun SmoothSheetContainer(visible: Boolean, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(visible = visible, enter = fadeIn(tween(220)), exit = fadeOut(tween(180))) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.62f)).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDismiss() })
        }
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow), initialOffsetY = { it }) + fadeIn(tween(180)),
            exit = slideOutVertically(animationSpec = tween(220), targetOffsetY = { it }) + fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) { content() }
    }
}

@Composable
private fun WalletScreen(
    theme: WalletTheme, cards: List<WalletCard>, transactions: List<TxItem>, maskBalances: Boolean,
    onOpenHistory: () -> Unit, onAddCardClick: () -> Unit
) {
    var selectedCardId by remember { mutableStateOf<String?>(null) }
    var stackExpanded by remember { mutableFloatStateOf(0f) }

    val totalNetWorth = cards.sumOf { it.balance }
    val liquid = cards.filter { it.subtitle == "LIQUID" }.sumOf { it.balance }
    val savings = cards.filter { it.subtitle == "SAVINGS" }.sumOf { it.balance }
    val invested = cards.filter { it.subtitle == "INVESTED" }.sumOf { it.balance }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(theme.surface.copy(alpha = 0.9f)).border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp)).padding(18.dp)) {
            Text("TOTAL BALANCE", color = theme.accentMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp)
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
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Wallet Cards", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(if (cards.size <= 1) "Tap + Card to add more cards" else if (selectedCardId != null) "Tap card again to collapse" else "Swipe down to expand or tap a card", color = theme.accentMuted, fontSize = 12.sp)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.clip(CircleShape).background(theme.accent.copy(alpha = 0.2f)).border(1.dp, theme.accent.copy(alpha = 0.4f), CircleShape).clickable { onAddCardClick() }.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.Add, "Add Card", tint = Color.White, modifier = Modifier.size(14.dp))
                Text("Card", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        val targetStackHeight = when { cards.size <= 1 -> 192.dp; selectedCardId != null -> (200 + (cards.size - 1) * 38).dp.coerceAtMost(320.dp); else -> (210 + (stackExpanded * 64)).dp }
        val stackHeight by animateDpAsState(targetValue = targetStackHeight, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow), label = "stackHeight")
        Box(
            modifier = Modifier.fillMaxWidth().height(stackHeight).clip(RoundedCornerShape(24.dp)).pointerInput(selectedCardId, cards.size) {
                detectVerticalDragGestures { _, dragAmount -> if (selectedCardId == null && cards.size > 1) stackExpanded = (stackExpanded + dragAmount / 160f).coerceIn(0f, 1f) }
            }
        ) {
            var tuckedCounter = 0
            cards.forEachIndexed { originalIdx, card ->
                val isSelected = card.id == selectedCardId
                val targetY = when {
                    selectedCardId != null && isSelected -> 0.dp
                    selectedCardId != null -> { val pos = 196 + (tuckedCounter * 36); tuckedCounter++; pos.dp }
                    else -> { val collapsed = originalIdx * 18f; val expanded = originalIdx * 58f; (collapsed + (expanded - collapsed) * stackExpanded).dp }
                }
                val targetScale = if (selectedCardId != null && !isSelected) 0.96f else 1f
                val animatedY by animateDpAsState(targetValue = targetY, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow), label = "cardY_${card.id}")
                val animatedScale by animateFloatAsState(targetValue = targetScale, animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium), label = "cardScale_${card.id}")
                WalletCardView(
                    card, theme.cardGradients[card.gradientIndex % theme.cardGradients.size], maskBalances,
                    Modifier.fillMaxWidth().height(180.dp).offset(y = animatedY).zIndex(if (isSelected) 20f else originalIdx.toFloat()).graphicsLayer { scaleX = animatedScale; scaleY = animatedScale }
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { if (cards.size > 1) selectedCardId = if (selectedCardId == card.id) null else card.id }
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Column(modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(24.dp)).background(theme.surface.copy(alpha = 0.9f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp)).padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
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
                        val cardName = cards.firstOrNull { it.id == tx.cardId }?.title ?: "Wallet"
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(tx.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("${tx.category} · $cardName · ${tx.date}", color = theme.accentMuted, fontSize = 11.sp)
                            }
                            Text(if (maskBalances) "****" else formatINR(if (tx.isIncome) tx.amount else -tx.amount, false, tx.isIncome), color = if (tx.isIncome) Color(0xFF7CE7B5) else Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetsScreen(theme: WalletTheme, budgets: List<BudgetItem>, maskBalances: Boolean, onEditBudget: (BudgetItem) -> Unit, onAddBudgetClick: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Monthly Limits", color = theme.accentMuted, fontSize = 13.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.clip(CircleShape).background(theme.accent.copy(alpha = 0.2f)).clickable { onAddBudgetClick() }.padding(horizontal = 12.dp, vertical = 6.dp)) {
                Icon(Icons.Rounded.Add, "Add Budget", tint = Color.White, modifier = Modifier.size(14.dp))
                Text("Add Budget", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 96.dp)) {
            items(budgets, key = { it.id }) { b ->
                val ratio = if (b.limit > 0) (b.spent / b.limit).toFloat().coerceIn(0f, 1f) else 0f
                Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(theme.surface.copy(alpha = 0.9f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(22.dp)).padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(theme.accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) { Icon(iconForName(b.iconName), b.name, tint = theme.accent, modifier = Modifier.size(18.dp)) }
                            Column { Text(b.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold); Text("${(ratio * 100).toInt()}% used", color = theme.accentMuted, fontSize = 11.sp) }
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
    onEditCard: (WalletCard) -> Unit
) {
    val totalNetWorth = cards.sumOf { it.balance }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Net Worth Summary (auto-calculated, no manual Edit button)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(theme.surface.copy(alpha = 0.9f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(22.dp))
                    .padding(16.dp)
            ) {
                Text("NET WORTH (AUTO-CALCULATED)", color = theme.accentMuted, fontSize = 10.sp, letterSpacing = 0.8.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(formatINR(totalNetWorth, maskBalances), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Goals header
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Savings Goals", color = theme.accentMuted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clip(CircleShape).background(theme.accent.copy(alpha = 0.2f)).clickable { onAddGoalClick() }.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Add, "Add Goal", tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("Add Goal", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        items(goals, key = { it.id }) { g ->
            val ratio = if (g.target > 0) (g.current / g.target).toFloat().coerceIn(0f, 1f) else 0f
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(theme.surface.copy(alpha = 0.9f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(22.dp)).padding(16.dp)
            ) {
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

        // Edit Cards section below goals
        item {
            Text(
                "Edit Cards Balance",
                color = theme.accentMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(cards, key = { "edit_card_${it.id}" }) { card ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(theme.surface.copy(alpha = 0.9f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(theme.cardGradients[card.gradientIndex % theme.cardGradients.size])),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(iconForName(card.iconName), card.title, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(card.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("${card.subtitle} · •••• ${card.last4}", color = theme.accentMuted, fontSize = 11.sp)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(formatINR(card.balance, maskBalances), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(theme.accent.copy(alpha = 0.2f))
                            .border(1.dp, theme.accent.copy(alpha = 0.4f), CircleShape)
                            .clickable { onEditCard(card) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Rounded.Edit, "Adjust Balance", tint = Color.White, modifier = Modifier.size(13.dp))
                        Text("Edit", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryScreen(theme: WalletTheme, transactions: List<TxItem>, cards: List<WalletCard>, maskBalances: Boolean, onDeleteTx: (String) -> Unit) {
    if (transactions.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(bottom = 80.dp), contentAlignment = Alignment.Center) { Text("No transactions logged yet", color = theme.accentMuted, fontSize = 14.sp) }
    } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 96.dp)) {
            items(transactions, key = { it.id }) { tx ->
                val cardName = cards.firstOrNull { it.id == tx.cardId }?.title ?: "Wallet"
                Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(theme.surface.copy(alpha = 0.9f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(18.dp)).padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) { Text(tx.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium); Text("${tx.category} · $cardName · ${tx.date}", color = theme.accentMuted, fontSize = 12.sp) }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (maskBalances) "****" else formatINR(if (tx.isIncome) tx.amount else -tx.amount, false, tx.isIncome), color = if (tx.isIncome) Color(0xFF7CE7B5) else Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Rounded.DeleteOutline, "Delete", tint = theme.accentMuted, modifier = Modifier.size(18.dp).clickable { onDeleteTx(tx.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    theme: WalletTheme, currentThemeIndex: Int, maskBalances: Boolean, availableUpdate: UpdateInfo?,
    onSelectTheme: (Int) -> Unit, onToggleMask: (Boolean) -> Unit, onOpenUpdate: () -> Unit
) {
    val context = LocalContext.current
    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(bottom = 96.dp)) {
        item {
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(theme.surface.copy(alpha = 0.9f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(22.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Theme Palette", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                walletThemes.forEachIndexed { idx, t ->
                    val selected = idx == currentThemeIndex
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (selected) t.accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f)).border(1.dp, if (selected) t.accent else Color.Transparent, RoundedCornerShape(14.dp)).clickable { onSelectTheme(idx) }.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                t.cardGradients.take(3).forEach { grad -> Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(Brush.linearGradient(grad)).border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)) }
                            }
                            Text(t.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                        if (selected) Icon(Icons.Rounded.Check, "Selected", tint = t.accent, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(theme.surface.copy(alpha = 0.9f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(22.dp)).padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column { Text("Mask Balances", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium); Text("Show ₹ ****** across cards & lists", color = theme.accentMuted, fontSize = 12.sp) }
                Switch(checked = maskBalances, onCheckedChange = onToggleMask, colors = SwitchDefaults.colors(checkedThumbColor = theme.bgBottom, checkedTrackColor = theme.accent))
            }
        }
        item {
            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(theme.surface.copy(alpha = 0.9f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(22.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppLogoMark(theme = theme, size = 34)
                    Column {
                        Text("wallet · v$CURRENT_VERSION_NAME", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text("Thank you for trusting this little app with your peace of mind.", color = theme.accentMuted, fontSize = 12.sp)
                    }
                }
                if (availableUpdate != null) {
                    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF7CE7B5).copy(alpha = 0.16f)).clickable { onOpenUpdate() }.padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("New update v${availableUpdate.versionName} available!", color = Color(0xFF7CE7B5), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Rounded.Download, "Download Update", tint = Color(0xFF7CE7B5), modifier = Modifier.size(18.dp))
                    }
                }
                Text("⚠️ Note: Your data is saved safely on your device across updates—only clearing app storage or uninstalling will reset it.", color = Color(0xFFFFD699), fontSize = 12.sp, lineHeight = 17.sp)
                Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(theme.accent.copy(alpha = 0.16f)).clickable { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(REPO_URL))) }.padding(horizontal = 14.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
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
    Column(modifier = Modifier.fillMaxWidth().imePadding().padding(12.dp).clip(RoundedCornerShape(28.dp)).background(theme.surfaceAlt).border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
    focusedContainerColor = Color(0xFF140F20), unfocusedContainerColor = Color(0xFF140F20),
    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
    focusedBorderColor = theme.accent, unfocusedBorderColor = Color.White.copy(alpha = 0.14f)
)

@Composable
private fun AddTransactionDialogContent(
    theme: WalletTheme,
    cards: List<WalletCard>,
    expenseCategories: List<String>,
    incomeCategories: List<String>,
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, isIncome: Boolean, category: String, cardId: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var isIncome by remember { mutableStateOf(false) }

    val activeCategories = if (isIncome) incomeCategories else expenseCategories
    var selectedCategory by remember(isIncome) { mutableStateOf(activeCategories.firstOrNull() ?: "Others") }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var showCustomCategory by remember { mutableStateOf(false) }
    var customCategoryText by remember { mutableStateOf("") }
    var selectedCardId by remember { mutableStateOf(cards.firstOrNull()?.id ?: "1") }

    SheetCard(theme, "Log Transaction", onDismiss) {
        // Expense / Income Switcher
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(false to "Expense", true to "Income").forEach { (inc, label) ->
                val sel = isIncome == inc
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (sel) theme.accent.copy(alpha = 0.25f) else Color(0xFF151021))
                        .border(1.dp, if (sel) theme.accent else Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                        .clickable {
                            isIncome = inc
                            showCustomCategory = false
                            customCategoryText = ""
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        // Account Selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                if (isIncome) "Add to Account" else "Deduct from Account",
                color = theme.accentMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium
            )
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cards.forEach { card ->
                    val sel = selectedCardId == card.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (sel) theme.accent.copy(alpha = 0.26f) else Color(0xFF140F20))
                            .border(1.dp, if (sel) theme.accent else Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                            .clickable { selectedCardId = card.id }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("${card.title} (•••• ${card.last4})", color = Color.White, fontSize = 12.sp, fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }
        }

        // Title field: shown for Expense only (for Income, Category serves as the label)
        if (!isIncome) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Title (e.g. Coffee)", color = theme.accentMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = darkFieldColors(theme)
            )
        }

        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            placeholder = { Text("Amount (₹)", color = theme.accentMuted) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = darkFieldColors(theme)
        )

        // Category Dropdown Menu
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                if (isIncome) "Income Category" else "Expense Category",
                color = theme.accentMuted, fontSize = 12.sp, fontWeight = FontWeight.Medium
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF140F20))
                        .border(1.dp, if (categoryDropdownExpanded) theme.accent else Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                        .clickable { categoryDropdownExpanded = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (showCustomCategory) "+ Add New Category" else selectedCategory,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    Icon(
                        imageVector = if (categoryDropdownExpanded) Icons.Rounded.ArrowDropUp else Icons.Rounded.ArrowDropDown,
                        contentDescription = "Select Category",
                        tint = theme.accent
                    )
                }

                DropdownMenu(
                    expanded = categoryDropdownExpanded,
                    onDismissRequest = { categoryDropdownExpanded = false },
                    modifier = Modifier
                        .background(theme.surfaceAlt)
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                ) {
                    activeCategories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat, color = Color.White, fontSize = 14.sp) },
                            onClick = {
                                showCustomCategory = false
                                selectedCategory = cat
                                categoryDropdownExpanded = false
                            }
                        )
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    DropdownMenuItem(
                        text = { Text("+ Add New Category", color = theme.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) },
                        onClick = {
                            showCustomCategory = true
                            categoryDropdownExpanded = false
                        }
                    )
                }
            }

            if (showCustomCategory) {
                OutlinedTextField(
                    value = customCategoryText,
                    onValueChange = { customCategoryText = it },
                    placeholder = { Text("Type custom category name", color = theme.accentMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = darkFieldColors(theme)
                )
            }
        }

        Button(
            onClick = {
                val amt = amountText.toDoubleOrNull() ?: 0.0
                val finalCategory = if (showCustomCategory) {
                    customCategoryText.trim().ifBlank { "Others" }
                } else {
                    selectedCategory
                }
                val finalTitle = if (isIncome) {
                    finalCategory
                } else {
                    title.trim()
                }
                if (finalTitle.isNotBlank() && amt > 0) {
                    onSave(finalTitle, amt, isIncome, finalCategory, selectedCardId)
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)
        ) {
            Text("Save Entry", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AdjustCardBalanceDialogContent(
    theme: WalletTheme,
    card: WalletCard,
    onDismiss: () -> Unit,
    onSave: (amount: Double, isAdd: Boolean) -> Unit
) {
    var isAdd by remember { mutableStateOf(true) }
    var amountText by remember { mutableStateOf("") }

    SheetCard(theme, "Adjust · ${card.title}", onDismiss) {
        Text(
            "Current Balance: ${formatINR(card.balance, false)}",
            color = theme.accentMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(true to "+ Add", false to "− Subtract").forEach { (addFlag, label) ->
                val sel = isAdd == addFlag
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (sel) theme.accent.copy(alpha = 0.25f) else Color(0xFF151021))
                        .border(1.dp, if (sel) theme.accent else Color.White.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                        .clickable { isAdd = addFlag }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            placeholder = { Text("Enter amount to ${if (isAdd) "add" else "subtract"} (₹)", color = theme.accentMuted) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = darkFieldColors(theme)
        )
        val previewDelta = amountText.toDoubleOrNull() ?: 0.0
        val newBalancePreview = if (isAdd) card.balance + previewDelta else card.balance - previewDelta
        Text(
            "New Balance: ${formatINR(newBalancePreview, false)}",
            color = if (isAdd) Color(0xFF7CE7B5) else Color(0xFFFFD699),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        Button(
            onClick = {
                val delta = amountText.toDoubleOrNull() ?: 0.0
                if (delta > 0) onSave(delta, isAdd)
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)
        ) {
            Text("Apply Adjustment", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AddCardDialogContent(theme: WalletTheme, onDismiss: () -> Unit, onSave: (name: String, type: String, last4: String, balance: Double) -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("LIQUID") }
    var last4 by remember { mutableStateOf("") }
    var balanceText by remember { mutableStateOf("") }
    SheetCard(theme, "Add Wallet Card", onDismiss) {
        OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Card Name (e.g. HDFC Savings)", color = theme.accentMuted) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("LIQUID", "SAVINGS", "INVESTED", "LIABILITY").forEach { t ->
                val sel = type == t
                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (sel) theme.accent.copy(alpha = 0.25f) else Color(0xFF151021)).border(1.dp, if (sel) theme.accent else Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp)).clickable { type = t }.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                    Text(t, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = last4, onValueChange = { last4 = it.take(4) }, placeholder = { Text("Last 4 digits", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
            OutlinedTextField(value = balanceText, onValueChange = { balanceText = it }, placeholder = { Text("Opening Balance (₹)", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1.5f), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        }
        Button(onClick = { if (name.isNotBlank()) onSave(name.trim(), type, last4.trim(), balanceText.toDoubleOrNull() ?: 0.0) }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)) { Text("Add Card", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun EditBudgetDialogContent(theme: WalletTheme, existing: BudgetItem?, onDismiss: () -> Unit, onSave: (String, Double, Double) -> Unit) {
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var spent by remember(existing) { mutableStateOf(if (existing != null && existing.spent != 0.0) existing.spent.toLong().toString() else "") }
    var limit by remember(existing) { mutableStateOf(if (existing != null && existing.limit != 0.0) existing.limit.toLong().toString() else "") }
    SheetCard(theme, if (existing != null) "Edit Budget" else "New Budget", onDismiss) {
        OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Category Name (e.g. Food)", color = theme.accentMuted) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = spent, onValueChange = { spent = it }, placeholder = { Text("Spent so far (₹)", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
            OutlinedTextField(value = limit, onValueChange = { limit = it }, placeholder = { Text("Monthly Limit (₹)", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        }
        Button(onClick = { if (name.isNotBlank()) onSave(name.trim(), spent.toDoubleOrNull() ?: 0.0, limit.toDoubleOrNull() ?: 0.0) }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)) { Text("Save Budget", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun EditGoalDialogContent(theme: WalletTheme, existing: SavingGoal?, onDismiss: () -> Unit, onSave: (String, Double, Double) -> Unit) {
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var current by remember(existing) { mutableStateOf(if (existing != null && existing.current != 0.0) existing.current.toLong().toString() else "") }
    var target by remember(existing) { mutableStateOf(if (existing != null && existing.target != 0.0) existing.target.toLong().toString() else "") }
    SheetCard(theme, if (existing != null) "Edit Goal" else "New Savings Goal", onDismiss) {
        OutlinedTextField(value = name, onValueChange = { name = it }, placeholder = { Text("Goal Name (e.g. New Phone)", color = theme.accentMuted) }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = current, onValueChange = { current = it }, placeholder = { Text("Already Saved (₹)", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
            OutlinedTextField(value = target, onValueChange = { target = it }, placeholder = { Text("Target Amount (₹)", color = theme.accentMuted) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp), colors = darkFieldColors(theme))
        }
        Button(onClick = { if (name.isNotBlank()) onSave(name.trim(), current.toDoubleOrNull() ?: 0.0, target.toDoubleOrNull() ?: 0.0) }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = theme.accent, contentColor = theme.bgBottom)) { Text("Save Goal", fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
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
    Box(modifier = modifier.shadow(14.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(gradientColors)).border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp)).padding(18.dp)) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) { Icon(iconForName(card.iconName), card.title, tint = Color(0xFFF3EEFF), modifier = Modifier.size(18.dp)) }
                    Column { Text(card.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold); Text(card.subtitle, color = Color(0xFFE0D6F8), fontSize = 10.sp, letterSpacing = 0.8.sp) }
                }
                Text(text = "•••• ${card.last4}", color = Color.White.copy(alpha = 0.9f), fontSize = 12.sp, modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.22f)).padding(horizontal = 10.dp, vertical = 4.dp))
            }
            Column { Text("TRACKED BALANCE", color = Color(0xFFE0D6F8), fontSize = 10.sp, letterSpacing = 0.8.sp); Text(formatINR(card.balance, masked), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold) }
        }
    }
}
