package com.example.a207373_yangmuhan_cikgulzwan_sdg3_healthapp // ⚠️ 确保这一行和你的项目一致！

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// ================= 1. Data Class (数据类) =================
data class HealthUiState(
    val userName: String = "YANGMUHAN",
    val currentSteps: String = "26",
    val matricNo: String = "A207373"
)

// ================= 2. ViewModel (状态管理) =================
class HealthViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HealthUiState())
    val uiState: StateFlow<HealthUiState> = _uiState.asStateFlow()

    fun updateProfile(newName: String, newSteps: String) {
        _uiState.update { it.copy(userName = newName, currentSteps = newSteps) }
    }
}

// ================= 3. Navigation 路由 =================
enum class HealthScreen {
    Summary,      // 首页
    EditProfile,  // 编辑页
    ArticleDetail,// 文章详情页
    AllHealthData,// 所有健康数据页
    Highlights,   // 亮点统计页
    Sharing,      // 共享页
    Trends        // 👇 新增：趋势页
}

// ================= 4. 主题配置 =================
private val LightColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    primaryContainer = Color(0xFFC8E6C9),
    onPrimary = Color.White,
    background = Color(0xFFFBFDF8),
    surface = Color.White
)

@Composable
fun SDG3Theme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}

// ================= 5. MainActivity =================
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SDG3Theme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    HealthApp()
                }
            }
        }
    }
}

@Composable
fun HealthApp(
    navController: NavHostController = rememberNavController(),
    healthViewModel: HealthViewModel = viewModel()
) {
    val uiState by healthViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = HealthScreen.Summary.name
    ) {
        composable(route = HealthScreen.Summary.name) {
            SummaryScreen(
                uiState = uiState,
                onNavigateToEdit = { navController.navigate(HealthScreen.EditProfile.name) },
                onNavigateToDetail = { navController.navigate(HealthScreen.ArticleDetail.name) },
                onNavigateToAllData = { navController.navigate(HealthScreen.AllHealthData.name) },
                onNavigateToHighlights = { navController.navigate(HealthScreen.Highlights.name) },
                onNavigateToSharing = {
                    navController.navigate(HealthScreen.Sharing.name) {
                        popUpTo(HealthScreen.Summary.name) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onNavigateToTrends = { navController.navigate(HealthScreen.Trends.name) } // 👇 绑定跳转到趋势页
            )
        }

        composable(route = HealthScreen.EditProfile.name) {
            EditProfileScreen(
                currentName = uiState.userName,
                currentSteps = uiState.currentSteps,
                onSave = { name, steps ->
                    healthViewModel.updateProfile(name, steps)
                    navController.popBackStack()
                },
                onCancel = { navController.popBackStack() }
            )
        }

        composable(route = HealthScreen.ArticleDetail.name) {
            ArticleDetailScreen(onBack = { navController.popBackStack() })
        }

        composable(route = HealthScreen.AllHealthData.name) {
            AllHealthDataScreen(uiState = uiState, onBack = { navController.popBackStack() })
        }

        composable(route = HealthScreen.Highlights.name) {
            HighlightsScreen(onBack = { navController.popBackStack() })
        }

        composable(route = HealthScreen.Sharing.name) {
            SharingScreen(
                onNavigateToSummary = {
                    navController.navigate(HealthScreen.Summary.name) {
                        popUpTo(HealthScreen.Summary.name) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        // 👇 配置趋势页面的路由
        composable(route = HealthScreen.Trends.name) {
            TrendsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToSharing = {
                    navController.navigate(HealthScreen.Sharing.name) {
                        popUpTo(HealthScreen.Summary.name) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

// ================= 6. 核心屏幕 UI 实现 =================

@Composable
fun SummaryScreen(
    uiState: HealthUiState,
    onNavigateToEdit: () -> Unit,
    onNavigateToDetail: () -> Unit,
    onNavigateToAllData: () -> Unit,
    onNavigateToHighlights: () -> Unit,
    onNavigateToSharing: () -> Unit,
    onNavigateToTrends: () -> Unit // 👇 新增参数
) {
    val scrollState = rememberScrollState()
    val blueAccent = Color(0xFF1565C0)
    val orangeAccent = Color(0xFFE64A19)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 80.dp, start = 16.dp, end = 16.dp, top = 24.dp)
        ) {
            // 头部
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = uiState.userName, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(text = "ID: ${uiState.matricNo}", fontSize = 12.sp, color = Color.Gray)
                }
                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(blueAccent), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))

            // 【置顶区 Pinned】
            SectionHeader(title = "Pinned", actionText = "Edit", actionColor = blueAccent, onActionClick = onNavigateToEdit)
            HealthDataCard(title = "Steps", value = "${uiState.currentSteps} steps", time = "08:31", icon = Icons.Default.CheckCircle, iconColor = orangeAccent) {
                MiniBarChart(orangeAccent)
            }
            ShowAllButton("Show All Health Data", MaterialTheme.colorScheme.primary, onClick = onNavigateToAllData)
            Spacer(modifier = Modifier.height(24.dp))

            // 【趋势区 Trends】
            SectionHeader("Trends", null, null)
            HealthDataCard(title = "Steps", value = "More steps lately", subtitle = "Over the past 21 days.", icon = Icons.Default.CheckCircle, iconColor = orangeAccent) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("1,132 steps (7-day)", fontSize = 12.sp, color = Color.Gray)
                    Text("5,583 steps (21-day)", fontSize = 12.sp, color = orangeAccent, fontWeight = FontWeight.Bold)
                }
            }
            HealthDataCard(title = "Distance", value = "Walking + Running", subtitle = "Total distance increased.", icon = Icons.Default.PlayArrow, iconColor = orangeAccent)

            // 👇 修改这里：绑定跳转到趋势页
            ShowAllButton("Show All Health Trends", blueAccent, onClick = onNavigateToTrends)

            Spacer(modifier = Modifier.height(24.dp))

            // 【亮点区 Highlights】
            SectionHeader("Highlights", null, null)
            HealthDataCard(title = "Steps Today", value = "Steps are normal.", icon = Icons.Default.Star, iconColor = blueAccent) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text("Today", fontSize = 12.sp); Text(uiState.currentSteps, fontWeight = FontWeight.Bold) }
                    Column { Text("Average", fontSize = 12.sp); Text("2,265", color = Color.Gray) }
                }
            }
            HealthDataCard(title = "Active Energy", value = "163 kcal", subtitle = "Daily average burn.", icon = Icons.Default.Star, iconColor = orangeAccent)
            ShowAllButton("Show All Highlights", blueAccent, onClick = onNavigateToHighlights)
            Spacer(modifier = Modifier.height(24.dp))

            // 【文章区 Articles】
            Text(text = "Health Articles", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            ClickableArticleCard(
                title = "Benefits of Walking",
                summary = "Why ${uiState.currentSteps} steps a day is great.",
                bgColor = Color(0xFF81C784),
                onClick = onNavigateToDetail
            )
            Spacer(modifier = Modifier.height(12.dp))

            InlineExpandableArticleCard(
                title = "Hearing Health",
                summary = "Protect your ears from loud noise.",
                details = "Listening to music too loud can hurt your ears. Always keep volume at a safe level to prevent long-term damage.",
                bgColor = Color(0xFFFFD54F)
            )
        }

        // 底部导航
        Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.White)) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = blueAccent)
                    Text("Summary", color = blueAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onNavigateToSharing() }) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.Gray)
                    Text("Sharing", color = Color.Gray, fontSize = 12.sp)
                }
            }
        }
    }
}

// ================= 新增：Trends 趋势页面 (高度还原截图) =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrendsScreen(onBack: () -> Unit, onNavigateToSharing: () -> Unit) {
    val scrollState = rememberScrollState()
    val bgColor = Color(0xFFF2F2F7)
    val blueAccent = Color(0xFF007AFF)
    val orangeAccent = Color(0xFFFF4500)

    Box(modifier = Modifier.fillMaxSize().background(bgColor)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 80.dp) // 给底部导航留出空间
        ) {
            // 顶部导航栏
            CenterAlignedTopAppBar(
                title = { Text("Trends", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFE5E5EA)), contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp), tint = Color.Black)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = bgColor)
            )

            // 头部说明区域
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(80.dp).clip(CircleShape).background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Timeline, contentDescription = null, tint = blueAccent, modifier = Modifier.size(40.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Health Trends", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Health looks for trends in certain topics and can notify you when there's a change.",
                    fontSize = 15.sp,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
            }

            // Trending 区块
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Trending", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 12.dp))
                Box(modifier = Modifier.fillMaxWidth().height(60.dp).background(Color(0xFFE5E5EA), RoundedCornerShape(16.dp)), contentAlignment = Alignment.CenterStart) {
                    Text("None", color = Color.Gray, fontSize = 16.sp, modifier = Modifier.padding(start = 16.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Not Trending 区块
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Not Trending", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 12.dp))

                // 卡片 1: Active Energy
                TrendsCard(
                    title = "Active Energy",
                    iconColor = orangeAccent,
                    desc = "You burned an average of 109 kcal per day over the last 25 weeks."
                ) {
                    // 模拟长期的复杂条形图 + 基准线
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                            val heights = listOf(30, 40, 35, 45, 50, 40, 70, 45, 40, 50, 45, 90, 80, 60, 40, 45, 50, 40, 80)
                            heights.forEach { h ->
                                Box(modifier = Modifier.width(6.dp).height(h.dp).background(Color(0xFFE5E5EA), RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)))
                            }
                        }
                        // 橙色基准线和文字
                        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(orangeAccent).align(Alignment.BottomCenter).padding(bottom = 30.dp))
                        Text("109 kcal", color = orangeAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 34.dp))
                        Text("25 weeks", color = orangeAccent, fontSize = 12.sp, modifier = Modifier.align(Alignment.BottomStart))
                    }
                }

                // 卡片 2: Flights Climbed
                TrendsCard(
                    title = "Flights Climbed",
                    iconColor = orangeAccent,
                    desc = "You averaged 2 sets of stairs per day over the last 25 weeks."
                ) {
                    // 简单的模拟条形图
                    Box(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                            val heights = listOf(20, 25, 20, 30, 25, 20, 40, 30, 20, 25, 30, 50, 45, 35, 20, 25, 30, 20, 45)
                            heights.forEach { h ->
                                Box(modifier = Modifier.width(6.dp).height(h.dp).background(Color(0xFFE5E5EA), RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)))
                            }
                        }
                        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(orangeAccent).align(Alignment.BottomCenter).padding(bottom = 30.dp))
                        Text("2 floors", color = orangeAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 34.dp))
                        Text("25 weeks", color = orangeAccent, fontSize = 12.sp, modifier = Modifier.align(Alignment.BottomStart))
                    }
                }
            }
        }

        // 底部导航栏
        Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.White)) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onBack() }) {
                    Icon(Icons.Default.Favorite, contentDescription = null, tint = blueAccent)
                    Text("Summary", color = blueAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onNavigateToSharing() }) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.Gray)
                    Text("Sharing", color = Color.Gray, fontSize = 12.sp)
                }
            }
        }
    }
}

// 封装的 Trends 专用卡片
@Composable
fun TrendsCard(title: String, iconColor: Color, desc: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Whatshot, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(title, color = iconColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(desc, fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
            Spacer(modifier = Modifier.height(24.dp))
            content()
        }
    }
}

// ================= AllHealthData 页面 =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllHealthDataScreen(uiState: HealthUiState, onBack: () -> Unit) {
    val scrollState = rememberScrollState()
    val orangeAccent = Color(0xFFFF5722)
    val purpleAccent = Color(0xFF7E57C2)
    val bgColor = Color(0xFFF2F2F7)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("All Health Data", fontWeight = FontWeight.Bold, fontSize = 28.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bgColor)
            )
        },
        containerColor = bgColor
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(scrollState).padding(horizontal = 16.dp)
        ) {
            Text("Today", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 12.dp))

            DetailHealthCard("Steps", uiState.currentSteps, "steps", "08:31 >", Icons.Default.Whatshot, orangeAccent, true)
            DetailHealthCard("Resting Energy", "679", "kcal", "08:31 >", Icons.Default.Whatshot, orangeAccent, true)
            DetailHealthCard("Sleep Score", "No Data", "", "Today >", Icons.Default.Info, purpleAccent, false)

            Spacer(modifier = Modifier.height(16.dp))
            Text("Past 7 Days", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 12.dp))

            DetailHealthCard("Active Energy", "141", "kcal", "Yesterday >", Icons.Default.Whatshot, orangeAccent, true)
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// ================= Highlights 页面 =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HighlightsScreen(onBack: () -> Unit) {
    val scrollState = rememberScrollState()
    val orangeAccent = Color(0xFFFF4500)
    val bgColor = Color(0xFFF2F2F7)
    val blueText = Color(0xFF007AFF)
    val barGray = Color(0xFFD1D1D6)

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Active Energy", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFE5E5EA)), contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp), tint = Color.Black)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFE5E5EA)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(20.dp), tint = Color.Black)
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = bgColor)
            )
        },
        containerColor = bgColor
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(scrollState).padding(horizontal = 16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("Highlights", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Show All", fontSize = 16.sp, color = blueText, modifier = Modifier.clickable { })
            }

            HighlightsCard(iconColor = orangeAccent, title = "The last 7 days, you burned an average of 189 kilocalories a day.") {
                Box(modifier = Modifier.fillMaxWidth().height(140.dp).padding(top = 16.dp)) {
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                        Column(modifier = Modifier.weight(1f).padding(bottom = 24.dp)) {
                            Text("Average", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Text("Kilocalories", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("189", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                                Text(" kcal", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
                            }
                        }
                        Row(modifier = Modifier.weight(1.2f).fillMaxHeight(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                            val heights = listOf(0.dp, 80.dp, 0.dp, 100.dp, 40.dp, 50.dp, 35.dp)
                            val days = listOf("S", "M", "T", "W", "T", "F", "S")
                            days.forEachIndexed { index, day ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                    Box(modifier = Modifier.width(12.dp).height(heights[index]).background(barGray, RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(day, fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                    Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(orangeAccent).align(Alignment.Center))
                }
            }

            HighlightsCard(iconColor = orangeAccent, title = "You're averaging more kilocalories a day this year than last year.") {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("120", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text(" kcal/day", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(24.dp).background(orangeAccent, RoundedCornerShape(4.dp)), contentAlignment = Alignment.CenterStart) {
                        Text("2026", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("91.1", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text(" kcal/day", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth(0.75f).height(24.dp).background(Color(0xFFE5E5EA), RoundedCornerShape(4.dp)), contentAlignment = Alignment.CenterStart) {
                        Text("2025", color = Color.DarkGray, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// ================= Sharing 页面 =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharingScreen(onNavigateToSummary: () -> Unit) {
    val scrollState = rememberScrollState()
    val bgColor = Color(0xFFF2F2F7)
    val blueAccent = Color(0xFF007AFF)
    val lightGrayBtn = Color(0xFFE5E5EA)

    Box(modifier = Modifier.fillMaxSize().background(bgColor)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState).padding(bottom = 80.dp)
        ) {
            CenterAlignedTopAppBar(
                title = { Text("Sharing", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = bgColor)
            )

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Group, contentDescription = "Sharing", tint = blueAccent, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Health Sharing", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(24.dp))

                    SharingFeatureItem(Icons.Default.Tune, "You're in Control", "Keep friends and family up to date on how you're doing by securely sharing your Health data.")
                    SharingFeatureItem(Icons.Default.Notifications, "Dashboard and Notifications", "Data you share will appear in their Health app. They can also get notifications if there's an update.")
                    SharingFeatureItem(Icons.Default.Lock, "Private and Secure", "Only a summary of each topic is shared, not the details. The information is encrypted and you can stop sharing at any time.")
                    Spacer(modifier = Modifier.height(24.dp))

                    Button(onClick = { }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = blueAccent)) {
                        Text("Share with Someone", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = { }, modifier = Modifier.fillMaxWidth().height(50.dp).background(lightGrayBtn, RoundedCornerShape(50))) {
                        Text("Ask Someone to Share", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = blueAccent)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp).clip(RoundedCornerShape(12.dp)).background(Color.White)) {
                SharingListItem("Apps")
                HorizontalDivider(color = Color(0xFFE5E5EA), thickness = 1.dp, modifier = Modifier.padding(start = 16.dp))
                SharingListItem("Research Studies")
            }

            Spacer(modifier = Modifier.height(32.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text("Sharing With You", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("No one is sharing data with you.", fontSize = 14.sp, color = Color.Gray)
            }
        }

        Box(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.White)) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onNavigateToSummary() }) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = Color.Gray)
                    Text("Summary", color = Color.Gray, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = blueAccent)
                    Text("Sharing", color = blueAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ================= 编辑页 & 静态详情页 =================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(currentName: String, currentSteps: String, onSave: (String, String) -> Unit, onCancel: () -> Unit) {
    var name by remember { mutableStateOf(currentName) }
    var steps by remember { mutableStateOf(currentSteps) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Edit Profile") }, navigationIcon = { IconButton(onClick = onCancel) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = steps, onValueChange = { steps = it }, label = { Text("Steps") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = { onSave(name, steps) }, modifier = Modifier.fillMaxWidth()) { Text("Save Changes") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Article Detail") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text(text = "SDG 3: Good Health and Well-being", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Ensuring healthy lives and promoting well-being at all ages is essential to sustainable development...", fontSize = 16.sp, lineHeight = 24.sp)
        }
    }
}

// ================= 7. 共用基础组件 =================
@Composable
fun SectionHeader(title: String, actionText: String?, actionColor: Color?, onActionClick: () -> Unit = {}) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(text = title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        if (actionText != null) { Text(text = actionText, color = actionColor ?: Color.Gray, fontWeight = FontWeight.Medium, modifier = Modifier.clickable { onActionClick() }) }
    }
    Spacer(modifier = Modifier.height(12.dp))
}

@Composable
fun HealthDataCard(title: String, value: String, subtitle: String? = null, time: String? = null, icon: ImageVector, iconColor: Color, content: @Composable (() -> Unit)? = null) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = title, color = iconColor, fontWeight = FontWeight.Bold)
                }
                Text(text = if (time != null) "$time >" else ">", color = Color.Gray, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (subtitle != null) Text(text = subtitle, fontSize = 14.sp, color = Color.Gray)
            if (content != null) { Spacer(modifier = Modifier.height(12.dp)); content() }
        }
    }
}

@Composable
fun ClickableArticleCard(title: String, summary: String, bgColor: Color, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(100.dp).background(bgColor))
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = summary, fontSize = 14.sp, color = Color.Gray)
                Text(text = "Tap to read in new screen", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
fun InlineExpandableArticleCard(title: String, summary: String, details: String, bgColor: Color) {
    var expanded by remember { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }.animateContentSize(spring(stiffness = Spring.StiffnessLow)), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column {
            Box(modifier = Modifier.fillMaxWidth().height(100.dp).background(bgColor))
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = summary, fontSize = 14.sp, color = Color.Gray)
                if (expanded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = details, fontSize = 14.sp, color = Color.DarkGray, lineHeight = 20.sp)
                } else {
                    Text(text = "Tap to expand here", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}

@Composable
fun ShowAllButton(text: String, color: Color, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onClick() }, shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text, color = color, fontWeight = FontWeight.Medium)
            Text(">", color = Color.Gray)
        }
    }
}

@Composable
fun MiniBarChart(color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom) {
        val heights = listOf(20.dp, 35.dp, 25.dp, 45.dp, 15.dp)
        heights.forEachIndexed { index, h -> Box(modifier = Modifier.width(8.dp).height(h).background(if(index == 4) color else Color(0xFFE0E0E0))) }
    }
}

@Composable
fun DetailHealthCard(title: String, value: String, unit: String, time: String, icon: ImageVector, iconColor: Color, showChart: Boolean) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = title, color = iconColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Text(text = time, color = Color.Gray, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(text = value, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    if (unit.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = unit, fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 4.dp))
                    }
                }
                if (showChart) { MiniBarChart(iconColor) }
            }
        }
    }
}

@Composable
fun HighlightsCard(iconColor: Color, title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Whatshot, contentDescription = null, tint = iconColor, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Active Energy", color = iconColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
            content()
        }
    }
}

@Composable
fun SharingFeatureItem(icon: ImageVector, title: String, desc: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = Color(0xFF007AFF), modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(desc, color = Color.Gray, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
fun SharingListItem(title: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
    }
}