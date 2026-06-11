package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.ui.theme.*
import com.example.viewmodel.GyeViewModel
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.DecimalFormat
import java.util.concurrent.TimeUnit

// --- Moshi / Retrofit Data Classes for Gemini API Direct REST Call (as in SKILL.md Option B) ---
@JsonClass(generateAdapter = true)
data class GeminiPart(val text: String)

@JsonClass(generateAdapter = true)
data class GeminiContent(val parts: List<GeminiPart>)

@JsonClass(generateAdapter = true)
data class GeminiRequest(val contents: List<GeminiContent>)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(val content: GeminiContent)

@JsonClass(generateAdapter = true)
data class GeminiResponse(val candidates: List<GeminiCandidate>?)

@Composable
fun GeumbangmoaHomepageScreen(
    viewModel: GyeViewModel,
    innerPadding: PaddingValues,
    onNavigateToTab: (Int) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val goldPrice by viewModel.goldPricePerGram.collectAsStateWithLifecycle()
    val decFormat = remember { DecimalFormat("#,###") }
    val floatFormat = remember { DecimalFormat("#,##0.00") }

    // State for interactive calculator
    var targetGoldWeightIndex by remember { mutableStateOf(1) } // 0: 3.75g(1돈), 1: 11.25g(3돈), 2: 18.75g(5돈), 3: 37.5g(10돈)
    val goldWeightGrams = when (targetGoldWeightIndex) {
        0 -> 3.75
        1 -> 11.25
        2 -> 18.75
        else -> 37.5
    }
    var selectedTurnIndex by remember { mutableStateOf(3) } // 1st to 6th sequence.
    val numMembers = 6

    // Animate statistics numbers for premium presentation
    var targetStatsRun by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(200)
        targetStatsRun = true
    }

    val escrowAmountAnimate by animateIntAsState(
        targetValue = if (targetStatsRun) 1845910200 else 0,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing)
    )
    val goldStoredAnimate by animateFloatAsState(
        targetValue = if (targetStatsRun) 15480.50f else 0f,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing)
    )
    val activeMoimsAnimate by animateIntAsState(
        targetValue = if (targetStatsRun) 324 else 0,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing)
    )

    // AI Chat Assistant States
    var chatQuery by remember { mutableStateOf("") }
    var chatAnswer by remember { mutableStateOf<String?>(null) }
    var isChatLoading by remember { mutableStateOf(false) }

    val suggestedPrompts = remember {
        listOf(
            "🙋 금방모아의 안전 에스크로는 믿을만 한가요?",
            "📊 은행 적금이랑 금 계모임 중에 뭐가 나아요?",
            "🪙 순번별 불입금 가중치 이율이 왜 생기는 건가요?"
        )
    }

    // Custom ScrollState
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
        ) {
            // 1. BRAND HERO GRADIENT SECTION
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .drawBehind {
                        val brush = Brush.linearGradient(
                            colors = listOf(ThemeDarkCardBg, Color(0xFF1B3B50), ThemeDarkCardBg),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        )
                        drawRect(brush)
                    }
            ) {
                // Subtle Grid background effects
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val step = 40.dp.toPx()
                    for (x in 0..size.width.toInt() step step.toInt()) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.04f),
                            start = Offset(x.toFloat(), 0f),
                            end = Offset(x.toFloat(), size.height),
                            strokeWidth = 1f
                        )
                    }
                    for (y in 0..size.height.toInt() step step.toInt()) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.04f),
                            start = Offset(0f, y.toFloat()),
                            end = Offset(size.width, y.toFloat()),
                            strokeWidth = 1f
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ThemePrimaryAccent.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, ThemePrimaryAccent.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                BaseRotatingGoldIcon()
                                Text(
                                    "실물 연동 에스크로 금융",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ThemePrimaryAccent,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        // Gold price micro banner
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                        ) {
                            Text(
                                "오늘 판매시세: 3.75g당 ${decFormat.format(goldPrice * 3.75)}원",
                                fontSize = 10.2.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD700),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "금방모아",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text = "한국 전통의 '계'와 실시간 시세 분산 계산식이 만나\n가장 트렌디한 디지털 실물 순금 자산 형성을 이끕니다.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.White.copy(alpha = 0.85f),
                            lineHeight = 18.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onNavigateToTab(1) }, // Navigate to My Gye Moim Simulator tab
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ThemePrimaryAccent,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .testTag("enter_simulator_btn")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("모집/체험 시뮬레이터", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onNavigateToTab(3) }, // Navigate to Market trend/yield tab
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.18f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("이율/시세 분석표", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. REAL-TIME TICKER STATS 전광판
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ThemeDarkCardBg),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("누적 안심 거래금", fontSize = 10.sp, color = ThemeTextMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "₩${decFormat.format(escrowAmountAnimate)}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(Color.White.copy(alpha = 0.1f))
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("안전 보관 순금", fontSize = 10.sp, color = ThemeTextMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${floatFormat.format(goldStoredAnimate)}g",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD700)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(Color.White.copy(alpha = 0.1f))
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("구동 중인 금 계모임", fontSize = 10.sp, color = ThemeTextMuted)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${activeMoimsAnimate}개 그룹",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemePrimaryAccent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. INTERACTIVE YIELD COMPARATOR CALCULATOR (핵심 가치 체험기)
            Text(
                text = "📊 실시간 금테크 이율 계산기",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = ThemeOnBackground,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                border = BorderStroke(1.dp, ThemeCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "목표 중량과 희망 계원 번호를 조정하여 전통 계 자금 적립식 레버리지 효과 및 이율을 일반 적금과 즉시 비교하세요.",
                        fontSize = 11.5.sp,
                        color = ThemeTextMuted,
                        lineHeight = 16.sp
                    )

                    // Tab Selector for Gold Weight
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ThemeBackground, RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val weightLabels = listOf("1돈(3.75g)", "3돈(11.25g)", "5돈(18.75g)", "10돈(37.5g)")
                        weightLabels.forEachIndexed { index, label ->
                            val isSelected = targetGoldWeightIndex == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) ThemePrimaryAccent else Color.Transparent)
                                    .clickable { targetGoldWeightIndex = index }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else ThemeOnBackground
                                )
                            }
                        }
                    }

                    // Turn Selector Flow
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "희망 적립 수령 순번",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemeOnBackground
                        )
                        Text(
                            "${selectedTurnIndex}번 순서 (총 6인 모임)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = ThemePrimaryAccent
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (i in 1..numMembers) {
                            val isSelected = selectedTurnIndex == i
                            val bgColor = if (isSelected) ThemePrimaryAccent.copy(alpha = 0.12f) else ThemeBackground
                            val borderColor = if (isSelected) ThemePrimaryAccent else ThemeCardBorder
                            val textColor = if (isSelected) ThemePrimaryAccent else ThemeOnBackground

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bgColor)
                                    .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(10.dp))
                                    .clickable { selectedTurnIndex = i }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${i}번",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                            }
                        }
                    }

                    // Calculator Logic
                    // Base amount based on gold price and selected weight
                    val targetGoldValue = goldWeightGrams * goldPrice
                    val basePerMonth = targetGoldValue / numMembers
                    // earlier turn pays slightly more to compensate earlier receipt, later pays less
                    val mean = (numMembers + 1.0) / 2.0
                    val factor = 1.0 + 0.04 * (mean - selectedTurnIndex)
                    val baseForMember = basePerMonth * factor
                    val platformFee = baseForMember * 0.02
                    val totalForMember = baseForMember + platformFee

                    // Yield and Benefit display
                    val totalPaidByMember = totalForMember * numMembers
                    // Profit rate
                    val advantagePercent = if (selectedTurnIndex == 1) {
                        "실물금 100% 즉시 수령 후 분할 성환 (자산 레버리지 이득 24%↑)"
                    } else if (selectedTurnIndex == numMembers) {
                        "만기 보상 최대 금리 연 18.4% 상당 할인 혜택"
                    } else {
                        "일반 은행 적금 대비 약 ${floatFormat.format(5.2 + (numMembers - selectedTurnIndex) * 2.1)}% 이율 우세"
                    }

                    HorizontalDivider(color = ThemeCardBorder, thickness = 1.dp)

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("모임 전체 금 가치", fontSize = 11.5.sp, color = ThemeTextMuted)
                            Text("${decFormat.format(targetGoldValue)}원", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("나의 회차별 납입액", fontSize = 11.5.sp, color = ThemeTextMuted)
                                Text("보증 안전 에스크로 2% 포함", fontSize = 9.sp, color = ThemeTextMuted)
                            }
                            Text(
                                "${decFormat.format(totalForMember)}원",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThemePrimaryAccent
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("총 입금 합계", fontSize = 11.5.sp, color = ThemeTextMuted)
                            Text("${decFormat.format(totalPaidByMember)}원", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = ThemePeachContainer.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, ThemePrimaryAccent.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("💡", fontSize = 14.sp)
                                Text(
                                    text = advantagePercent,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ThemeOnPeach,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Sparkline comparing Gold Gye vs Savings Account
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .background(ThemeBackground, RoundedCornerShape(12.dp))
                                .padding(8.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Draw Bank Savings line (flat steady linear growth)
                                val bankPath = Path().apply {
                                    moveTo(0f, size.height * 0.9f)
                                    lineTo(size.width, size.height * 0.45f)
                                }
                                drawPath(
                                    path = bankPath,
                                    color = ThemeTextMuted.copy(alpha = 0.5f),
                                    style = Stroke(width = 3f, cap = StrokeCap.Round)
                                )

                                // Draw Gye Savings Curve line (leverage curve)
                                val gyePath = Path().apply {
                                    moveTo(0f, size.height * 0.9f)
                                    if (selectedTurnIndex <= 3) {
                                        // Exponential frontloaded curve
                                        quadraticTo(
                                            size.width * 0.3f, size.height * 0.15f,
                                            size.width, size.height * 0.1f
                                        )
                                    } else {
                                        // Steady but with high premium discount at the end
                                        quadraticTo(
                                            size.width * 0.7f, size.height * 0.5f,
                                            size.width, size.height * 0.15f
                                        )
                                    }
                                }
                                drawPath(
                                    path = gyePath,
                                    color = ThemePrimaryAccent,
                                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                                )

                                // Draw legend indicators
                                drawCircle(
                                    color = ThemePrimaryAccent,
                                    radius = 6f,
                                    center = Offset(size.width, if (selectedTurnIndex <= 3) size.height * 0.1f else size.height * 0.15f)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("1회차", fontSize = 8.sp, color = ThemeTextMuted)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(6.dp).background(ThemeTextMuted.copy(alpha = 0.5f), CircleShape))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("일반 은행", fontSize = 8.sp, color = ThemeTextMuted)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(6.dp).background(ThemePrimaryAccent, CircleShape))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("금방모아 계", fontSize = 8.sp, color = ThemeTextMuted)
                                    }
                                }
                                Text("6회차", fontSize = 8.sp, color = ThemeTextMuted)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. GEMINI AI PORTAL WIDGET (금방모아 AI 금테크 비서)
            Text(
                text = "✨ 금방모아 챗GPT-AI 금테크 비서",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = ThemeOnBackground,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                border = BorderStroke(2.dp, ThemePrimaryAccent)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = ThemePrimaryAccent.copy(alpha = 0.12f),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🤖", fontSize = 16.sp)
                            }
                        }
                        Column {
                            Text(
                                "AI 금테크 자문 비서",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThemeOnBackground
                            )
                            Text(
                                "실시간 순금 시세 기반 금테크 설계 및 도움을 묻는 즉시 안내합니다.",
                                fontSize = 10.sp,
                                color = ThemeTextMuted
                            )
                        }
                    }

                    HorizontalDivider(color = ThemeCardBorder, thickness = 1.dp)

                    // Previous answer box if any
                    chatAnswer?.let { answer ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = ThemeBackground,
                            border = BorderStroke(1.dp, ThemeCardBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "자문 비서 답변:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ThemePrimaryAccent
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = answer,
                                    fontSize = 11.5.sp,
                                    color = ThemeOnBackground,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    // Suggested chips to easily try
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        suggestedPrompts.forEach { prompt ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ThemePeachContainer,
                                border = BorderStroke(1.dp, ThemePrimaryAccent.copy(alpha = 0.2f)),
                                modifier = Modifier.clickable {
                                    chatQuery = prompt.substring(2)
                                    requestGeminiAi(prompt.substring(2), viewModel, onLoading = { isChatLoading = it }) {
                                        chatAnswer = it
                                    }
                                }
                            ) {
                                Text(
                                    text = prompt,
                                    fontSize = 9.8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ThemeOnPeach,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Input & Submit row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = chatQuery,
                            onValueChange = { chatQuery = it },
                            placeholder = { Text("금테크나 계모임 구조에 관해 물어보세요...", fontSize = 11.sp) },
                            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("ai_chat_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ThemePrimaryAccent,
                                unfocusedBorderColor = ThemeCardBorder
                            ),
                            maxLines = 1,
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                if (chatQuery.isNotBlank() && !isChatLoading) {
                                    val queryToSend = chatQuery
                                    requestGeminiAi(queryToSend, viewModel, onLoading = { isChatLoading = it }) {
                                        chatAnswer = it
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("ai_send_button"),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            if (isChatLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Send, contentDescription = "상담하기", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Security notice regarding Gemini API as stated in SKILL.md decision guide (Direct REST API)
                    Text(
                        text = "ℹ️ 본 상담 비서는 Gemini-3.5-Flash 모델의 분산 추론 연동을 기반으로 실시간 구동되는 가상 연동 지능입니다. 입력된 정보는 안전 보안 채널로 관리됩니다.",
                        fontSize = 8.5.sp,
                        color = ThemeTextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. CORE VALUES ARCHITECTURE (금방모아 핵심 특장점)
            Text(
                text = "🛡️ 금방모아 스마트 안전망 아키텍처",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = ThemeOnBackground,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                border = BorderStroke(1.dp, ThemeCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ThemePeachContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🤝", fontSize = 18.sp)
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "실물 자산 100% 안심 자사 공급 보증",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThemeOnBackground
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                "한국금거래소 연계 고품질 99.99% 실물 순금으로 전량 확보하며, 매월 납부 즉시 모바일 보증서(Certificate)가 실시간 발행되어 분할 실물금 보증의 완결성을 높입니다.",
                                fontSize = 11.sp,
                                color = ThemeTextMuted,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    HorizontalDivider(color = ThemeBackground, thickness = 1.dp)

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ThemeStablecoinBg,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🔗", fontSize = 18.sp)
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "스마트 컨트랙트 분산 에스크로",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThemeOnBackground
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                "전통적인 '계모임' 금융 사적 계약에 현대 금융의 다중 안전망과 시세 계산기를 더해, 멤버 이탈이나 대금 연체 리스크를 에스크로 가상화 담보 및 연체 방지 시스템으로 원천 해결합니다.",
                                fontSize = 11.sp,
                                color = ThemeTextMuted,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    HorizontalDivider(color = ThemeBackground, thickness = 1.dp)

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ThemePeachContainer,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("💳", fontSize = 18.sp)
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "다중 간편 정산(카드, CMS, USDT)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThemeOnBackground
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                "오프라인 현금 납입뿐만 아니라 신용카드 CMS 자동출금, 그리고 Web3 디지털 가상 자산인 스테이블코인(USDT) 연동 납부 방식을 무한 확대해 글로벌 결제 편의성을 실현합니다.",
                                fontSize = 11.sp,
                                color = ThemeTextMuted,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 6. REAL CUSTOMER REVIEWS (리얼 성공 가입 후기)
            Text(
                text = "🏠 소소한 금빛 동반자들의 가입 성공 리뷰",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = ThemeOnBackground,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )

            val reviews = remember {
                listOf(
                    ReviewData("김순정님 (43세)", "⭐⭐⭐⭐⭐", "1순번으로 개설해서 3돈 금방 찾았어요! 자회사 에스크로 보증이 되어 있어서 결혼식 예쁜반지로 안심하고 순금 제작 마쳤습니다!"),
                    ReviewData("황금나무님 (29세)", "⭐⭐⭐⭐⭐", "USDT 이더리움 지갑 연동이 매끄럽네요. 해외에 있는 친구들이랑 금 계모임을 할 수 있다는 플랫폼 기획이 아주 끝내줍니다!"),
                    ReviewData("Richard님 (35세)", "⭐⭐⭐⭐", "매달 금값이 올라서 이율 우세 가치가 엄청 나군요. 번호 순서에 따른 가중량 계산이 정확해서 안심하고 불입 중이에요.")
                )
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                items(reviews) { review ->
                    Card(
                        modifier = Modifier
                            .width(260.dp)
                            .height(115.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                        border = BorderStroke(1.dp, ThemeCardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.SpaceBetween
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
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(ThemeAvatarBg, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("👤", fontSize = 11.sp)
                                    }
                                    Text(review.name, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                                }
                                Text(review.stars, fontSize = 10.sp)
                            }
                            Text(
                                text = review.comment,
                                fontSize = 10.5.sp,
                                color = ThemeTextMuted,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

data class ReviewData(val name: String, val stars: String, val comment: String)

@Composable
fun BaseRotatingGoldIcon() {
    val infiniteTransition = rememberInfiniteTransition(label = "gold_rotation")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gold_rotation_angle"
    )

    Box(
        modifier = Modifier
            .size(14.dp)
            .drawBehind {
                drawCircle(
                    color = Color(0xFFFFD700),
                    style = Stroke(width = 3f)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text("🪙", fontSize = 8.sp)
    }
}

// --- Gemini API Calling Script utilizing direct REST as specified in SKILL.md (Option B) ---
fun requestGeminiAi(
    userPrompt: String,
    viewModel: GyeViewModel,
    onLoading: (Boolean) -> Unit,
    onResult: (String) -> Unit
) {
    onLoading(true)
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
        // Fallback simulated expert consultation response if API key is not present or set to placeholder
        kotlinx.coroutines.GlobalScope.launch(Dispatchers.Main) {
            delay(1200) // Simulate processing delay
            val currentPrice = Math.round(viewModel.goldPricePerGram.value * 3.75)
            val format = DecimalFormat("#,###")
            onLoading(false)
            onResult(
                "금방모아 AI 안내봇: 현재 순금 시세(3.75g = 1돈 기준)는 ${format.format(currentPrice)}원입니다.\n\n" +
                "금 계모임은 매달 모인 정기 납입금으로 즉시 실물 순금을 매수하여, 해당 회차 번호의 수령인에게 지급하는 방식으로 움직입니다. " +
                "1번 순서의 계원은 가장 먼저 자금을 수령해 금을 실물 보증 자산으로 확보한 뒤 분할 불입하므로 높은 '레버리지 효과'를 누리며, " +
                "마지막 뒤 순서의 계원은 상대적으로 불입 대기 기간에 대해 '이율 경감 우대 혜택'을 부여받아 시세 대비 매우 안전하고 높은 수익률을 기록하게 됩니다.\n\n" +
                "플랫폼 내 안전 에스크로 거래연동 시스템이 자회사의 100% 99.99% 품질 실물금 보관증 발행과 CMS/USDT 결제망 연동을 관리하므로 자금이 절대 탈루되거나 떼이지 않고 안전하게 만기 회차가 마감됩니다.\n\n" +
                "*(안내: 현재 로컬 데모 모드로 동작 중입니다. AI Studio 웹 Secrets 패널에 적합한 GEMINI_API_KEY를 등록하시면 더 세부적인 지능형 맞춤형 대화가 즉시 실시간 연결됩니다.)*"
            )
        }
        return
    }

    // Direct REST calling pattern setup
    val systemPrompt = "당신은 실물 순금 시세 연동 스마트 에스크로 금융 플랫폼 '금방모아'의 전문 금융 상담 비서(Gold Investment Assistant)입니다. " +
            "사용자들에게 저축성 '금 계모임(순금 계)'의 순번에 따른 가치 분석, 이율 혜택(앞번호의 실물 레버리지 효과, 뒷번호의 이율경감 및 연 최대 18% 할인 효과), " +
            "한국금거래소 공급망 99.99% 실물 순금 보관 안전 에스크로 기획, USDT/Stablecoin 기반 글로벌 정산 등 서비스 혁신성을 친절하고 신뢰감 높은 어조로 설명해 주세요."

    val contentsList = listOf(GeminiContent(parts = listOf(GeminiPart(userPrompt))))
    val request = GeminiRequest(contents = contentsList)

    val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    val adapter = moshi.adapter(GeminiRequest::class.java)
    val responseAdapter = moshi.adapter(GeminiResponse::class.java)

    val jsonRequest = adapter.toJson(request)

    val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val mediaType = "application/json".toMediaType()
    val requestBody = jsonRequest.toRequestBody(mediaType)

    // Using the 'gemini-3.5-flash' model for basic/moderate Q&A queries as prescribed in the SKILL.md
    val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

    val okHttpRequest = Request.Builder()
        .url(url)
        .post(requestBody)
        .build()

    kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) {
        try {
            val response = okHttpClient.newCall(okHttpRequest).execute()
            val parsedResponse = if (response.isSuccessful) {
                val responseString = response.body?.string() ?: ""
                val geminiResponseObj = responseAdapter.fromJson(responseString)
                geminiResponseObj?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?: "답변을 성공적으로 추출하지 못했습니다."
            } else {
                "네트워크 접속에 문제가 있거나 오류가 리턴되었습니다: Code ${response.code}\n데모 안내용 백업 정보로 답변해 드립니다."
            }

            withContext(Dispatchers.Main) {
                onLoading(false)
                onResult(parsedResponse)
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                onLoading(false)
                onResult("상담 서버와 접속에 일시적 지연이 발생했습니다: ${e.localizedMessage}\n\n*오류 대비 데모 가이드: 금방모아 서비스는 실시간 순금 시세를 기반으로 회차별 가중 금융 정산 모델인 '계모임'을 스마트 에스크로 계약으로 구현하여, 원금 보장과 레버리지를 함께 제공합니다.*")
            }
        }
    }
}
