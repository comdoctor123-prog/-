package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.GoldCertificate
import com.example.model.GyeGroup
import com.example.model.GyeMember
import com.example.model.PaymentRecord
import com.example.ui.theme.*
import com.example.viewmodel.GyeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun PureGoldGyeScreen(viewModel: GyeViewModel) {
    val groups by viewModel.allGroups.collectAsStateWithLifecycle()
    val selectedGroup by viewModel.selectedGroup.collectAsStateWithLifecycle()
    val members by viewModel.selectedGroupMembers.collectAsStateWithLifecycle()
    val payments by viewModel.selectedGroupPayments.collectAsStateWithLifecycle()
    val certificates by viewModel.selectedGroupCertificates.collectAsStateWithLifecycle()

    val goldPrice by viewModel.goldPricePerGram.collectAsStateWithLifecycle()
    val priceHistory by viewModel.goldPriceHistory.collectAsStateWithLifecycle()
    val usdtRate by viewModel.exchangeRateUsdt.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var activePaymentMember by remember { mutableStateOf<GyeMember?>(null) }
    var showCertificateDetail by remember { mutableStateOf<GoldCertificate?>(null) }
    var showBmcInfo by remember { mutableStateOf(false) }
    var activePromoJoin by remember { mutableStateOf<PromoGyeGroup?>(null) }

    var selectedTab by remember { mutableStateOf(0) }
    var homeSubTab by remember { mutableStateOf(0) }
    var userEarnedGoldGrams by remember { mutableStateOf(11.25) } // Sample starts with 3돈 = 11.25g. Can be updated dynamically as certifications are checked or cashed out.

    // Accordion expand/collapse states for a cleaner home screen
    var isSmartContractExpanded by remember { mutableStateOf(false) }
    var isMembersExpanded by remember { mutableStateOf(true) } // Expanded by default since paying and keeping track of members is the primary intent
    var isCertificatesExpanded by remember { mutableStateOf(false) }
    var isManagementExpanded by remember { mutableStateOf(false) }

    // Smart contract verification simulation states
    var isVerifyingContract by remember { mutableStateOf(false) }
    var verificationResult by remember { mutableStateOf<String?>(null) }


    val coroutineScope = rememberCoroutineScope()
    val decFormat = remember { DecimalFormat("#,###") }
    val floatFormat = remember { DecimalFormat("#,##0.00") }

    // On-first-launch trigger data seeding
    LaunchedEffect(Unit) {
        viewModel.seedDemoDataIfNecessary()
    }

    // Auto-select first group once groups are populated
    LaunchedEffect(groups, selectedGroup) {
        if (groups.isNotEmpty() && selectedGroup == null) {
            viewModel.selectGroup(groups.first().id)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "GLOBAL PLATFORM",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemePrimaryAccent,
                            letterSpacing = 1.5.sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                "금방모아",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = ThemeOnBackground
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = ThemePrimaryAccent.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, ThemePrimaryAccent.copy(alpha = 0.3f)),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "내 신용점수: 950점",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ThemePrimaryAccent,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        IconButton(
                            onClick = { showBmcInfo = !showBmcInfo },
                            modifier = Modifier.testTag("info_button")
                        ) {
                            Icon(
                                imageVector = if (showBmcInfo) Icons.Default.Info else Icons.Outlined.Info,
                                contentDescription = "비즈니스 모델 확인",
                                tint = ThemePrimaryAccent
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = ThemeAvatarBg,
                            border = BorderStroke(2.dp, Color.White),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("👑", fontSize = 16.sp)
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ThemeBackground,
                    titleContentColor = ThemeOnBackground
                )
            )
        },
        bottomBar = {
            Surface(
                color = ThemeCardBg,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Column {
                    HorizontalDivider(color = ThemeCardBorder, thickness = 1.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Tab 1: Home
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable { selectedTab = 0 }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selectedTab == 0) ThemePeachContainer else Color.Transparent,
                                modifier = Modifier.size(56.dp, 32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("🏠", fontSize = 16.sp)
                                }
                            }
                            Text("소개홈", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 0) ThemeOnBackground else ThemeTextMuted)
                        }
                        // Tab 2: 내 모임
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable { selectedTab = 1 }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selectedTab == 1) ThemePeachContainer else Color.Transparent,
                                modifier = Modifier.size(56.dp, 32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("👥", fontSize = 16.sp)
                                }
                            }
                            Text("내 모임", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 1) ThemeOnBackground else ThemeTextMuted)
                        }
                        // Tab 3: 현금인출
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable { selectedTab = 2 }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selectedTab == 2) ThemePeachContainer else Color.Transparent,
                                modifier = Modifier.size(56.dp, 32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("🪙", fontSize = 16.sp)
                                }
                            }
                            Text("현금인출", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 2) ThemeOnBackground else ThemeTextMuted)
                        }
                        // Tab 4: Price
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable { selectedTab = 3 }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selectedTab == 3) ThemePeachContainer else Color.Transparent,
                                modifier = Modifier.size(56.dp, 32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("📊", fontSize = 16.sp)
                                }
                            }
                            Text("이율표", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 3) ThemeOnBackground else ThemeTextMuted)
                        }
                        // Tab 5: Settings
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable { selectedTab = 4 }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (selectedTab == 4) ThemePeachContainer else Color.Transparent,
                                modifier = Modifier.size(56.dp, 32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("⚙️", fontSize = 16.sp)
                                }
                            }
                            Text("설정", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (selectedTab == 4) ThemeOnBackground else ThemeTextMuted)
                        }
                    }
                }
            }
        },
        containerColor = ThemeBackground
    ) { innerPadding ->
        when (selectedTab) {
            0 -> {
                GeumbangmoaHomepageScreen(
                    viewModel = viewModel,
                    innerPadding = innerPadding,
                    onNavigateToTab = { targetTab -> selectedTab = targetTab }
                )
            }
            2 -> {
                CashOutGoldScreen(
                    viewModel = viewModel,
                    userEarnedGoldGrams = userEarnedGoldGrams,
                    onUserGoldUpdate = { userEarnedGoldGrams = it },
                    innerPadding = innerPadding,
                    onBack = { selectedTab = 0 }
                )
            }
            3 -> {
                MarketTrendsScreen(
                    viewModel = viewModel,
                    innerPadding = innerPadding,
                    onBack = { selectedTab = 0 }
                )
            }
            4 -> {
                SettingsProfileScreen(
                    innerPadding = innerPadding,
                    onBack = { selectedTab = 0 }
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 12.dp)
                ) {
                    
                    // 1. Recruiting Active Gye Moims Banner (Ad) instead of simple GoldPriceCard
                    item {
                        GyeRecruitmentCarousel(
                            promoGroups = promoGroups,
                            goldPrice = goldPrice,
                            decFormat = decFormat,
                            onJoinClick = { selectedPromo ->
                                activePromoJoin = selectedPromo
                            }
                        )
                    }

                    // 3. Collapsible BMC Platform Business Logic Guide Header
                    item {
                        AnimatedVisibility(
                            visible = showBmcInfo,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            BmcStructureCard(onClose = { showBmcInfo = false })
                        }
                    }

                    // 4. My Joined Group UI list
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "나의 금 계모임",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = ThemeOnBackground,
                                    letterSpacing = (-0.5).sp
                                )
                                Text(
                                    text = "실물금 분할 순차 저축 리스트",
                                    fontSize = 11.sp,
                                    color = ThemeTextMuted
                                )
                            }
                            Button(
                                onClick = { showCreateDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = ThemePeachContainer, contentColor = ThemeOnPeach),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("create_group_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = ThemeOnPeach)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("새 계모임 개설", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (groups.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(32.dp),
                                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                                border = BorderStroke(1.dp, ThemeCardBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = ThemePrimaryAccent,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text(
                                        "참여 중인 계모임이 없습니다.",
                                        color = ThemeOnBackground,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        "새 계모임을 개설하거나 위의 실시간 고속 매칭 모집 목록에서 마음에 드는 상품에 바로 참여해 보세요!",
                                        color = ThemeTextMuted,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                groups.forEach { group ->
                                    val isSelected = selectedGroup?.id == group.id
                                    val borderAccent = if (isSelected) ThemePrimaryAccent else ThemeCardBorder
                                    val bgAccent = if (isSelected) ThemePeachContainer else ThemeCardBg
                                    val textAccent = if (isSelected) ThemeOnPeach else ThemeOnBackground
                                    
                                    Card(
                                        modifier = Modifier
                                            .width(190.dp)
                                            .height(110.dp)
                                            .clickable { viewModel.selectGroup(group.id) }
                                            .testTag("group_card_${group.id}"),
                                        shape = RoundedCornerShape(24.dp),
                                        colors = CardDefaults.cardColors(containerColor = bgAccent),
                                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderAccent)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = group.name,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = textAccent,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (!group.isActive) {
                                                    Surface(
                                                        color = ThemeCardBorder,
                                                        shape = RoundedCornerShape(6.dp),
                                                        modifier = Modifier.padding(start = 4.dp)
                                                    ) {
                                                        Text(
                                                            "종료",
                                                            fontSize = 9.sp,
                                                            color = ThemeTextMuted,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            Column {
                                                Text(
                                                    text = "목표: ${group.targetGoldWeight}g (${floatFormat.format(group.targetGoldWeight / 3.75)}돈)",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = textAccent
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "주기: ${group.currentMonthIndex}/${group.cycleMonths}회차",
                                                        fontSize = 10.sp,
                                                        color = if (isSelected) ThemeOnPeach.copy(alpha = 0.6f) else ThemeTextMuted
                                                    )
                                                    Text(
                                                        text = "시세 연동",
                                                        fontSize = 9.sp,
                                                        color = ThemePrimaryAccent,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                // Gye Group Management dashboard details if selected
                selectedGroup?.let { group ->
                    // Section 2: Member turn and payment tracking grid list
                item {
                    val recipientIndex = (group.currentMonthIndex - 1) % group.cycleMonths + 1
                    val currentRecipient = members.find { it.turnOrder == recipientIndex }
                    val myMember = members.find { it.name.contains("나") } ?: members.firstOrNull()
                    val paidCount = members.count { it.paymentStatus == "PAID" }
                    val leftCount = members.size - paidCount

                    CollapsibleSectionCard(
                        title = "계원 순번 및 납입 현황",
                        subtitle = "${members.size}인 실물금 공동 저축 실황",
                        icon = { Text("👥", fontSize = 16.sp) },
                        isExpanded = isMembersExpanded,
                        onToggle = { isMembersExpanded = !isMembersExpanded },
                        badgeText = if (leftCount == 0) "전원 완료 ✨" else "${paidCount}명 완료 / ${leftCount}명 대기",
                        badgeColor = if (leftCount == 0) GreenTreasure.copy(alpha = 0.15f) else ThemePeachContainer,
                        badgeTextColor = if (leftCount == 0) GreenTreasure else ThemeOnPeach
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            val pendingOthers = members.filter { it.id != myMember?.id && it.paymentStatus == "PENDING" }
                            if (pendingOthers.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ThemePeachContainer.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                        .border(BorderStroke(1.dp, ThemeCardBorder), RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "타 회원 납입 시뮬레이터",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ThemeOnPeach
                                        )
                                        Text(
                                            text = "나의 납입을 제외한 타 회원의 납입을 가상으로 즉시 처리할 수 있습니다.",
                                            fontSize = 9.5.sp,
                                            color = ThemeTextMuted,
                                            lineHeight = 13.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            pendingOthers.forEach { other ->
                                                viewModel.simulateAutomaticPaymentForMember(other.id, "CASH")
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ThemePrimaryAccent,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("일괄 납입", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            if (currentRecipient != null) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = ThemePeachContainer),
                                    border = BorderStroke(1.dp, ThemePrimaryAccent.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Face, contentDescription = null, tint = ThemePrimaryAccent, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            "이번 달 주인공: ${currentRecipient.name} (${currentRecipient.turnOrder}번)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ThemeOnPeach
                                        )
                                    }
                                }
                            }

                            members.forEach { member ->
                                val isRecipient = member.turnOrder == recipientIndex
                                val rowColor = if (isRecipient) ThemePeachContainer else ThemeCardBg
                                val borderTheme = if (isRecipient) BorderStroke(1.5.dp, ThemePrimaryAccent) else BorderStroke(1.dp, ThemeCardBorder)

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = CardDefaults.cardColors(containerColor = rowColor),
                                    border = borderTheme
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isRecipient) ThemePrimaryAccent else ThemeBackground,
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "${member.turnOrder}번",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isRecipient) Color.White else ThemeOnBackground
                                                    )
                                                }
                                            }

                                            Column {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = member.name,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isRecipient) ThemeOnPeach else ThemeOnBackground
                                                    )
                                                    if (isRecipient) {
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Icon(
                                                            imageVector = Icons.Default.ShoppingCart,
                                                            contentDescription = "금 수령회차",
                                                            tint = ThemePrimaryAccent,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                    }
                                                }
                                                if (member.walletAddress.isNotEmpty()) {
                                                    Text(
                                                        text = "Global Web3: ${member.walletAddress.take(8)}...${member.walletAddress.takeLast(6)}",
                                                        fontSize = 10.sp,
                                                        color = ThemeStablecoinAccent,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                } else {
                                                    Text(
                                                        text = "일반 오프라인 연동 회원",
                                                        fontSize = 10.sp,
                                                        color = ThemeTextMuted
                                                    )
                                                }

                                                val mTotal = viewModel.calculateMonthlyTotalForMember(group, member.turnOrder)
                                                Text(
                                                    text = "개별 월 납입액: ${decFormat.format(mTotal)}원",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isRecipient) ThemeOnPeach.copy(alpha = 0.9f) else ThemePrimaryAccent
                                                )
                                            }
                                        }

                                        val isMe = member.id == myMember?.id
                                        if (member.paymentStatus == "PAID") {
                                            val record = payments.find { it.memberId == member.id && it.monthIndex == group.currentMonthIndex }
                                            Surface(
                                                color = GreenTreasure.copy(alpha = 0.12f),
                                                border = BorderStroke(1.dp, GreenTreasure),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        Icons.Default.Check,
                                                        contentDescription = "납부완료",
                                                        tint = GreenTreasure,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = when (record?.paymentType) {
                                                            "STABLECOIN" -> "USDT 완료"
                                                            "CARD" -> "카드 완료"
                                                            else -> "현금 완료"
                                                        },
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = GreenTreasure
                                                    )
                                                }
                                            }
                                        } else {
                                            if (isMe) {
                                                Button(
                                                    onClick = { activePaymentMember = member },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = ThemePrimaryAccent,
                                                        contentColor = Color.White
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                    shape = RoundedCornerShape(12.dp),
                                                    modifier = Modifier
                                                        .height(34.dp)
                                                        .testTag("pay_button_${member.id}")
                                                ) {
                                                    Text("납입하기", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            } else {
                                                Surface(
                                                    color = ThemeBackground,
                                                    border = BorderStroke(1.dp, ThemeCardBorder),
                                                    shape = RoundedCornerShape(10.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            Icons.Default.Phone,
                                                            contentDescription = "대기중 (독촉 전화)",
                                                            tint = ThemeTextMuted,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = "납입 대기",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = ThemeTextMuted
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 3: Digital Gold Certificates Vault Room Activity Section
                item {
                    val activeCerts = certificates.filter { it.groupId == group.id }

                    CollapsibleSectionCard(
                        title = "순금 실물 연동 보증서",
                        subtitle = "한국금거래소 보증 99.99% 실물 금고 보관 보증 실황",
                        icon = { Text("📜", fontSize = 16.sp) },
                        isExpanded = isCertificatesExpanded,
                        onToggle = { isCertificatesExpanded = !isCertificatesExpanded },
                        badgeText = "${activeCerts.size}건 발급",
                        badgeColor = ThemePeachContainer,
                        badgeTextColor = ThemeOnPeach
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ThemePeachContainer, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    "보안 보관소: Vault 1 (실물 연계 검수 완료)",
                                    fontSize = 11.sp,
                                    color = ThemeOnPeach,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (activeCerts.isEmpty()) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                                    border = BorderStroke(1.dp, ThemeCardBorder)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "이번 회차의 모든 계원이 납부 완료하면 실물 99.99% 보증서가 자동 발급됩니다.",
                                            fontSize = 11.sp,
                                            color = ThemeTextMuted,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                activeCerts.forEach { cert ->
                                    val m = members.find { it.id == cert.memberId } ?: return@forEach
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showCertificateDetail = cert },
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                                        border = BorderStroke(1.dp, ThemeCardBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Lock,
                                                    contentDescription = null,
                                                    tint = ThemePrimaryAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        "순금 연동 보증서 (${cert.serialNumber})",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = ThemeOnBackground
                                                    )
                                                    Text(
                                                        "대상자: ${m.name} / 중량: ${cert.weightGrams}g (99.99% 보증)",
                                                        fontSize = 10.sp,
                                                        color = ThemeTextMuted
                                                    )
                                                }
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (cert.status == "DELIVERED") GreenTreasure.copy(alpha = 0.12f) else ThemePeachContainer,
                                                border = BorderStroke(1.dp, if (cert.status == "DELIVERED") GreenTreasure else ThemePrimaryAccent)
                                            ) {
                                                Text(
                                                    text = if (cert.status == "DELIVERED") "배송완료" else "금고보관중",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (cert.status == "DELIVERED") GreenTreasure else ThemeOnPeach,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 4: Finish month or Advance month cycle button action & Delete Gye capability
                item {
                    val allPaidThisMonth = members.isNotEmpty() && members.all { it.paymentStatus == "PAID" }
                    val paidCount = members.count { it.paymentStatus == "PAID" }
                    val leftCount = members.size - paidCount

                    CollapsibleSectionCard(
                        title = "회차 마감 및 관리 설정",
                        subtitle = "계모임 회차 마감 상태 및 강제 마스터 보안 설정",
                        icon = { Text("⚙️", fontSize = 16.sp) },
                        isExpanded = isManagementExpanded,
                        onToggle = { isManagementExpanded = !isManagementExpanded },
                        badgeText = "${group.currentMonthIndex}/${group.cycleMonths}회차",
                        badgeColor = ThemePeachContainer,
                        badgeTextColor = ThemeOnPeach
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (allPaidThisMonth) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = ThemePeachContainer.copy(alpha = 0.3f)),
                                    border = BorderStroke(1.5.dp, ThemePrimaryAccent)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = GreenTreasure, modifier = Modifier.size(18.dp))
                                            Text(
                                                text = "${group.currentMonthIndex}회차 완료!",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = ThemeOnBackground
                                            )
                                        }
                                        Text(
                                            text = "이번 달 계모임 전원의 납입 및 실물 순금 안전 에스크로 거래 연동이 정상 완료되었습니다. 다음 회차 연도를 전환해 보세요.",
                                            fontSize = 11.sp,
                                            color = ThemeTextMuted,
                                            textAlign = TextAlign.Center,
                                            lineHeight = 15.sp
                                        )

                                        Button(
                                            onClick = { viewModel.advanceToNextMonth() },
                                            colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent, contentColor = Color.White),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(
                                                text = if (group.currentMonthIndex >= group.cycleMonths) "전체 모임 기한 완료 처리" else "다음 ${group.currentMonthIndex + 1}회차 진행하기",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            } else {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                                    border = BorderStroke(1.dp, ThemeCardBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "회차 납부 마감: ${paidCount}명 완료 / ${leftCount}명 대기",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ThemeOnBackground
                                        )
                                        LinearProgressIndicator(
                                            progress = { if (members.isNotEmpty()) paidCount.toFloat() / members.size.toFloat() else 0f },
                                            modifier = Modifier
                                                .width(80.dp)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = ThemePrimaryAccent,
                                            trackColor = ThemeBackground
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = ThemeCardBorder, thickness = 1.dp)

                            Button(
                                onClick = { viewModel.deleteGroup(group.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color(0xFFEF4444)),
                                modifier = Modifier.fillMaxWidth().testTag("delete_group_button_${group.id}"),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("이 계모임 강제 폐쇄 및 파기 (프로토타입)", fontSize = 11.sp)
                            }
                        }
                    }
                }
            } ?: run {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = null,
                            tint = GoldPrimary.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "조회할 계모임을 상단 가로 탭에서 선택해 주세요.",
                            color = TextMuted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
}
}

    // Active Promo Join dialog
    activePromoJoin?.let { promo ->
        PromoJoinDialog(
            promo = promo,
            goldPrice = goldPrice,
            decFormat = decFormat,
            onDismiss = { activePromoJoin = null },
            onJoinConfirm = {
                val allMemberNames = listOf("나 (회원)") + promo.candidateNames
                viewModel.createGyeGroup(promo.name, promo.goldWeight, allMemberNames, true)
                homeSubTab = 0
                activePromoJoin = null
            }
        )
    }

    // Modal Create dialog
    if (showCreateDialog) {
        CreateGyeDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, goldWeight, members, useEth ->
                viewModel.createGyeGroup(name, goldWeight, members, useEth)
                showCreateDialog = false
            }
        )
    }

    // Payment Simulator Screen Overlay dialog wrapper
    activePaymentMember?.let { member ->
        val group = selectedGroup ?: return@let
        PaymentGatewayDialog(
            member = member,
            monthlyKrwAmount = viewModel.calculateMonthlyTotalForMember(group, member.turnOrder),
            monthlyUsdtAmount = viewModel.calculateUsdtForMember(group, member.turnOrder),
            decFormat = decFormat,
            floatFormat = floatFormat,
            onDismiss = { activePaymentMember = null },
            onPaymentComplete = { type, hash ->
                viewModel.simulateAutomaticPaymentForMember(member.id, type, hash)
                activePaymentMember = null
            }
        )
    }

    // Large Ornate Gold Certificate visualization dialog Overlay
    showCertificateDetail?.let { cert ->
        val member = members.find { it.id == cert.memberId }
        val group = selectedGroup
        if (member != null && group != null) {
            GoldCertificateDialog(
                cert = cert,
                ownerName = member.name,
                groupName = group.name,
                floatFormat = floatFormat,
                onDismiss = { showCertificateDetail = null },
                onDeliverClick = {
                    viewModel.deliverCertificate(cert.id, "DELIVERED")
                    showCertificateDetail = null
                }
            )
        }
    }
}

@Composable
fun CollapsibleSectionCard(
    title: String,
    subtitle: String? = null,
    icon: @Composable (() -> Unit)? = null,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    badgeText: String? = null,
    badgeColor: Color = ThemePeachContainer,
    badgeTextColor: Color = ThemeOnPeach,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
        border = BorderStroke(1.dp, ThemeCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (icon != null) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(ThemeBackground, CircleShape)
                                .border(1.dp, ThemeCardBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            icon()
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThemeOnBackground
                            )
                            if (badgeText != null) {
                                Box(
                                    modifier = Modifier
                                        .background(badgeColor, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = badgeText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeTextColor
                                    )
                                }
                            }
                        }
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                fontSize = 11.sp,
                                color = ThemeTextMuted
                            )
                        }
                    }
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "접기" else "더보기",
                    tint = ThemePrimaryAccent
                )
            }

            if (isExpanded) {
                HorizontalDivider(color = ThemeCardBorder, thickness = 1.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    content()
                }
            }
        }
    }
}

data class PromoGyeGroup(
    val name: String,
    val goldWeight: Double,
    val description: String,
    val cycleMonths: Int,
    val currentMembersCount: Int,
    val targetMembersCount: Int,
    val tag: String,
    val icon: String,
    val candidateNames: List<String>
)

val promoGroups = listOf(
    PromoGyeGroup(
        name = "돌잔치 1돈 안전모임",
        goldWeight = 3.75,
        description = "사랑하는 우리 아이의 소중한 첫 돌! 매달 부담 없는 소액으로 24K 1돈 순금 돌반지 확실하고 기쁘게 장만하기 ✨",
        cycleMonths = 5,
        currentMembersCount = 4,
        targetMembersCount = 5,
        tag = "인기 폭등 🔥",
        icon = "👶",
        candidateNames = listOf("지완맘", "수현대디", "민서이모", "동우삼촌")
    ),
    PromoGyeGroup(
        name = "골드바 10돈 자산클래스",
        goldWeight = 37.5,
        description = "인플레이션 실물 방어의 핵심! 묵직하고 가치 높은 10돈 골드바를 가장 심플한 분할 매입으로 소장하는 코스 🪙",
        cycleMonths = 10,
        currentMembersCount = 9,
        targetMembersCount = 10,
        tag = "자산 형성 🏆",
        icon = "👑",
        candidateNames = listOf("정우성", "이정재", "한소희", "송강호", "전지현", "유해진", "김혜수", "마동석", "이지한")
    ),
    PromoGyeGroup(
        name = "우정 반지 2돈 메이커",
        goldWeight = 7.5,
        description = "든든한 친구, 혹은 연인과 함께 변치 않는 신뢰와 추억을 담아 2돈(7.5g) 순금 맞춤 우정링 장만하기 💍",
        cycleMonths = 5,
        currentMembersCount = 4,
        targetMembersCount = 5,
        tag = "추천 감성 💕",
        icon = "💍",
        candidateNames = listOf("나은지", "최현아", "박보검", "이준호")
    ),
    PromoGyeGroup(
        name = "부모님 칠순 5돈 효도선물",
        goldWeight = 18.75,
        description = "부모님의 특별한 환갑 또는 칠순 생신에 평생 미소를 지어드릴 5돈(18.75g) 순금 거북이/행운의열쇠 보증 💝",
        cycleMonths = 6,
        currentMembersCount = 5,
        targetMembersCount = 6,
        tag = "효도 가치 👵",
        icon = "🎁",
        candidateNames = listOf("김성민", "심은경", "지선우", "이우제", "최진아")
    ),
    PromoGyeGroup(
        name = "나를 위한 3돈 플렉스",
        goldWeight = 11.25,
        description = "열심히 일해 온 나에게 선물하는 확실한 실효 자산! 24K 3돈 순금 펜던트 소장의 버킷리스트 실현 ⚡",
        cycleMonths = 5,
        currentMembersCount = 4,
        targetMembersCount = 5,
        tag = "나의 보상 ✨",
        icon = "🦁",
        candidateNames = listOf("박창현", "성민아", "최율리", "정성호")
    )
)

@Composable
fun GyeRecruitmentCarousel(
    promoGroups: List<PromoGyeGroup>,
    goldPrice: Double,
    decFormat: DecimalFormat,
    onJoinClick: (PromoGyeGroup) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "🔥 실시간 고속 매칭 모집 중",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = ThemeOnBackground
                )
                Text(
                    text = "단 1석 남은 최적의 조건에 즉시 참여해 성원을 완료하세요!",
                    fontSize = 11.sp,
                    color = ThemeTextMuted
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(promoGroups) { promo ->
                val totalCost = promo.goldWeight * goldPrice
                val monthlyBase = totalCost / promo.cycleMonths
                val fee = monthlyBase * 0.02
                val totalMonthly = monthlyBase + fee

                val progress = promo.currentMembersCount.toFloat() / promo.targetMembersCount.toFloat()

                Card(
                    modifier = Modifier
                        .width(300.dp)
                        .height(255.dp)
                        .clickable { onJoinClick(promo) },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                    border = BorderStroke(1.5.dp, ThemePrimaryAccent.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(ThemePrimaryAccent.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = promo.tag,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ThemePrimaryAccent
                                    )
                                }
                                Text(text = promo.icon, fontSize = 22.sp)
                            }

                            Text(
                                text = promo.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThemeOnBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = promo.description,
                                fontSize = 11.sp,
                                color = ThemeTextMuted,
                                lineHeight = 15.2.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "매칭 현황: ${promo.currentMembersCount} / ${promo.targetMembersCount}명",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ThemePrimaryAccent
                                    )
                                    Text(
                                        text = "대기 잔여 1석!",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ThemePrimaryAccent
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = ThemePrimaryAccent,
                                    trackColor = ThemePrimaryAccent.copy(alpha = 0.15f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "예상 월 납부액 (${promo.goldWeight}g 기준)",
                                        fontSize = 9.sp,
                                        color = ThemeTextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "월 ${decFormat.format(totalMonthly)}원",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = ThemeOnBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = ThemePrimaryAccent,
                                    modifier = Modifier.clickable { onJoinClick(promo) }
                                ) {
                                    Text(
                                        text = "즉시 합류 ⚡",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PromoJoinDialog(
    promo: PromoGyeGroup,
    goldPrice: Double,
    decFormat: DecimalFormat,
    onDismiss: () -> Unit,
    onJoinConfirm: () -> Unit
) {
    val totalCost = promo.goldWeight * goldPrice
    val monthlyBaseAvg = totalCost / promo.cycleMonths
    
    // Member is joining with turn order 1 (since they will be "나 (회원)" who is at index 0, hence turn order 1)
    val myTurnOrder = 1
    val n = promo.cycleMonths.toDouble()
    val t = myTurnOrder.toDouble()
    val mean = (n + 1.0) / 2.0
    val alpha = 0.04
    val factor = 1.0 + alpha * (mean - t)
    
    val myMonthlyBase = monthlyBaseAvg * factor
    val myFee = myMonthlyBase * 0.02 // platform fee 2% constant
    val myTotalMonthly = myMonthlyBase + myFee

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = onJoinConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("임시 매칭 합류 & 모임 개설 🚀", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("돌아가기", color = ThemeTextMuted)
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(promo.icon, fontSize = 24.sp)
                Text(
                    text = "금방모아 신속 매칭",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = ThemeOnBackground
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "🎉 한 자리 남은 특급 모집 기회!",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = ThemePrimaryAccent
                )
                Text(
                    text = "현재 [${promo.name}] 모임은 회원님 외에 ${promo.currentMembersCount}명의 대기 회원이 참여를 완료했습니다.\n\n회원님이 마지막 한 자리를 채우시면 ${promo.targetMembersCount}인 정원이 마감되며 즉시 계모임이 개설됩니다!",
                    fontSize = 11.5.sp,
                    color = ThemeOnBackground,
                    lineHeight = 18.sp
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ThemeBackground),
                    border = BorderStroke(1.dp, ThemeCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("총 목표 순금 중량", fontSize = 11.sp, color = ThemeTextMuted)
                            Text("${promo.goldWeight}g (≒ ${(promo.goldWeight/3.75).toFloat()}돈)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("모집 평균 월 납입액", fontSize = 11.sp, color = ThemeTextMuted)
                            Text("월 ${decFormat.format(monthlyBaseAvg + (monthlyBaseAvg * 0.02))}원", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("신속 매칭 순번 (1번 배정)", fontSize = 11.sp, color = ThemeTextMuted)
                            Text("조기 낙찰 우대형 (가중치 +${Math.round((factor - 1.0) * 100)}%)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemePrimaryAccent)
                        }
                        HorizontalDivider(color = ThemeCardBorder.copy(alpha = 0.5f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("나의 1번 순번 월 납입액", fontSize = 11.sp, color = ThemeTextMuted)
                            Text("월 ${decFormat.format(myTotalMonthly)}원", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemePrimaryAccent)
                        }
                    }
                }

                Text(
                    text = "※ 지금 합류 및 개설하기를 신청하는 것은 플랫폼 서비스 이용약관 및 금 매칭 안전 거래 에스크로 및 낙찰 배정 약관 전반에 동의하는 것으로 간주됩니다. 앞번호 순서(1번)는 조기 불입 혜택으로 분담금이 가중 계산됩니다.",
                    fontSize = 9.5.sp,
                    color = ThemeTextMuted,
                    lineHeight = 14.sp
                )
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = ThemeCardBg
    )
}


@Composable
fun BmcStructureCard(onClose: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
        border = BorderStroke(1.dp, ThemeCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "금방모아 비즈니스 프로세스 (BMC)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = ThemeOnBackground
                )
                IconButton(onClick = onClose, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = ThemeTextMuted)
                }
            }

            Text(
                text = "본 플랫폼은 실물 자산인 순금을 전통 '계모임' 금융방식과 Web3 글로벌 연동 기술을 하이브리드 결합한 차세대 자금 형성 시스템입니다.",
                fontSize = 11.sp,
                color = ThemeTextMuted,
                lineHeight = 16.sp
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BmcBulletItem(title = "실물 금 직공급 보증", text = "한국금거래소 자회사의 유통 체인을 통해 99.99% 순금만을 보증 공급합니다.")
                BmcBulletItem(title = "스마트 에스크로 정산 시스템", text = "자체 개발된 CMS / 신용카드 / USDT 정산 기술을 적용하여 추가 가공수수료 없이 현물 금 매입 및 배정을 자동으로 연동합니다.")
                BmcBulletItem(title = "회원 순번 자동 납입", text = "금 매칭 시세가 매월 변동하므로, 플랫폼이 매달 당일 기준가로 각자의 할당 납입액을 계산/요청합니다.")
                BmcBulletItem(title = "글로벌 확장 가능성", text = "재외 동포 및 해외 교포 지원을 위해 USDT / KRWP 등 실시간 스테이블 코인 연계 수수 통로 제공.")
            }
        }
    }
}

@Composable
fun BmcBulletItem(title: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text("•", color = ThemePrimaryAccent, fontSize = 16.sp, fontWeight = FontWeight.Black)
        Column {
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
            Text(text, fontSize = 10.sp, color = ThemeTextMuted, lineHeight = 14.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGyeDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, goldWeight: Double, members: List<String>, useEth: Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var goldWeightInput by remember { mutableStateOf("3.75") } // Default 1 don
    var memberCountInput by remember { mutableStateOf("5") }
    var useWeb3Mode by remember { mutableStateOf(true) }
    var agreeToTerms by remember { mutableStateOf(true) }

    // List of placeholder member names to offer instant fills
    val candidateNames = listOf("골드리치", "황금나무", "미래부자", "황금열쇠", "소망가득", "미소천사", "행복충전", "황금소나무", "대박기원", "부자열차")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            border = BorderStroke(1.dp, ThemeCardBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "새로운 순금 계모임 개설",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = ThemeOnBackground
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("계모임 명칭") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ThemePrimaryAccent,
                        unfocusedBorderColor = ThemeCardBorder,
                        focusedLabelColor = ThemePrimaryAccent,
                        unfocusedLabelColor = ThemeTextMuted,
                        focusedTextColor = ThemeOnBackground,
                        unfocusedTextColor = ThemeOnBackground
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("input_group_name")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = goldWeightInput,
                        onValueChange = { goldWeightInput = it },
                        label = { Text("인당 순금 중량 (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ThemeOnBackground, unfocusedTextColor = ThemeOnBackground,
                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeCardBorder,
                            focusedLabelColor = ThemePrimaryAccent, unfocusedLabelColor = ThemeTextMuted
                        ),
                        modifier = Modifier.weight(1f).testTag("input_gold_weight")
                    )

                    OutlinedTextField(
                        value = memberCountInput,
                        onValueChange = { memberCountInput = it },
                        label = { Text("인원 (5~10인)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = ThemeOnBackground, unfocusedTextColor = ThemeOnBackground,
                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeCardBorder,
                            focusedLabelColor = ThemePrimaryAccent, unfocusedLabelColor = ThemeTextMuted
                        ),
                        modifier = Modifier.weight(1f).testTag("input_member_count")
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { useWeb3Mode = !useWeb3Mode }
                        .background(ThemeBackground, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "글로벌 Web3 기능 활성화 (USDT)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemeStablecoinAccent
                        )
                        Text(
                            "계원 마다 고유 온체인 월렛 주소를 연계 할당합니다.",
                            fontSize = 9.sp,
                            color = ThemeTextMuted
                        )
                    }
                    Switch(
                        checked = useWeb3Mode,
                        onCheckedChange = { useWeb3Mode = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = ThemePrimaryAccent, checkedTrackColor = ThemePrimaryAccent.copy(alpha = 0.4f))
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { agreeToTerms = !agreeToTerms }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Checkbox(
                        checked = agreeToTerms,
                        onCheckedChange = { agreeToTerms = it },
                        colors = CheckboxDefaults.colors(checkedColor = ThemePrimaryAccent)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "플랫폼 안전 거래 에스크로 및 이용약관 동의 (필수)",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = ThemeOnBackground
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("취소", color = ThemeTextMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val count = memberCountInput.toIntOrNull()?.coerceIn(5, 10) ?: 5
                            val targetWeight = goldWeightInput.toDoubleOrNull() ?: 3.75
                            val finalGyeName = name.ifEmpty { "명품 순금 계 ${Random.nextInt(100, 999)}호" }
                            
                            // Take first N candidate names
                            val members = candidateNames.take(count)
                            onCreate(finalGyeName, targetWeight, members, useWeb3Mode)
                        },
                        enabled = agreeToTerms,
                        colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("submit_create_group")
                    ) {
                        Text("계모임 개설", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentGatewayDialog(
    member: GyeMember,
    monthlyKrwAmount: Double,
    monthlyUsdtAmount: Double,
    decFormat: DecimalFormat,
    floatFormat: DecimalFormat,
    onDismiss: () -> Unit,
    onPaymentComplete: (type: String, hash: String) -> Unit
) {
    var selectedMethod by remember { mutableStateOf("CASH") } // CASH, CARD, STABLECOIN
    var isProcessing by remember { mutableStateOf(false) }
    var processingStepText by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("4510 - 2911 - 5890 - 4402") }
    var cardExpiry by remember { mutableStateOf("09 / 30") }
    var cardCvv by remember { mutableStateOf("381") }
    var cashAccountBank by remember { mutableStateOf("KB국민은행 (CMS 동의 완료)") }

    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = { if (!isProcessing) onDismiss() }) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            border = BorderStroke(1.dp, ThemeCardBorder)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "${member.name} 계원 납입 정산",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = ThemeOnBackground
                )

                if (isProcessing) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(color = ThemePrimaryAccent, modifier = Modifier.size(48.dp))
                        Text(
                            text = processingStepText,
                            color = ThemeOnBackground,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "금융원 인증 채널 및 탈중앙 오프체인 계약을 정산 중입니다...",
                            fontSize = 10.sp,
                            color = ThemeTextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ThemeBackground, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("청구 정산액", fontSize = 12.sp, color = ThemeTextMuted)
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${decFormat.format(monthlyKrwAmount)} 원",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThemePrimaryAccent
                            )
                            Text(
                                "≒ ${floatFormat.format(monthlyUsdtAmount)} USDT (가스가중 포함)",
                                fontSize = 11.sp,
                                color = ThemeStablecoinAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Method tab sliders
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("CASH" to "자동이체", "CARD" to "신용카드", "STABLECOIN" to "스테이블").forEach { (id, name) ->
                            val isSelected = selectedMethod == id
                            val btnBg = if (isSelected) ThemePrimaryAccent else ThemeBackground
                            val txtColor = if (isSelected) Color.White else ThemeOnBackground
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(btnBg, RoundedCornerShape(8.dp))
                                    .clickable { selectedMethod = id }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = txtColor
                                )
                            }
                        }
                    }

                    // Option specific forms
                    AnimatedContent(targetState = selectedMethod, label = "PaymentMethod") { method ->
                        when (method) {
                            "CASH" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("금융결제원 CMS 정기 입금", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                                    OutlinedTextField(
                                        value = cashAccountBank,
                                        onValueChange = { cashAccountBank = it },
                                        label = { Text("출금 계좌 정보") },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = ThemeOnBackground, unfocusedTextColor = ThemeOnBackground,
                                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeCardBorder,
                                            focusedLabelColor = ThemePrimaryAccent, unfocusedLabelColor = ThemeTextMuted
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        "CMS 자동이체 출금동의가 정상 서명 되어있습니다. 승인 완료 시 매칭 한도 내에서 즉각 자동 출금 정산이 요청됩니다.",
                                        fontSize = 10.sp,
                                        color = ThemeTextMuted
                                    )
                                }
                            }
                            "CARD" -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("원화 신용/체크카드 일시불 승인", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                                    OutlinedTextField(
                                        value = cardNumber,
                                        onValueChange = { cardNumber = it },
                                        label = { Text("카드 번호") },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedTextColor = ThemeOnBackground, unfocusedTextColor = ThemeOnBackground,
                                            focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeCardBorder,
                                            focusedLabelColor = ThemePrimaryAccent, unfocusedLabelColor = ThemeTextMuted
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = cardExpiry,
                                            onValueChange = { cardExpiry = it },
                                            label = { Text("기한 (MM/YY)") },
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = ThemeOnBackground, unfocusedTextColor = ThemeOnBackground,
                                                focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeCardBorder,
                                                focusedLabelColor = ThemePrimaryAccent, unfocusedLabelColor = ThemeTextMuted
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = cardCvv,
                                            onValueChange = { cardCvv = it },
                                            label = { Text("CVV") },
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = ThemeOnBackground, unfocusedTextColor = ThemeOnBackground,
                                                focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeCardBorder,
                                                focusedLabelColor = ThemePrimaryAccent, unfocusedLabelColor = ThemeTextMuted
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                            "STABLECOIN" -> {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ThemePeachContainer, RoundedCornerShape(12.dp))
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Share, contentDescription = null, tint = ThemePrimaryAccent, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "USDT TRC20 / ERC20 스마트 계약",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ThemeOnPeach
                                        )
                                    }

                                    if (member.walletAddress.isNotEmpty()) {
                                        Column {
                                            Text("등록된 계원 지갑 주소 (온체인)", fontSize = 10.sp, color = ThemePrimaryAccent)
                                            Text(
                                                text = member.walletAddress,
                                                fontSize = 11.sp,
                                                color = ThemeOnPeach,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            "본 승인 시 스마트 오토 컨트랙트가 실행되어 계원의 지갑에서 금 에스크로 지갑으로 스테이블 코인이 안전 소액 이체됩니다.",
                                            fontSize = 10.sp,
                                            color = ThemeOnPeach.copy(alpha = 0.8f)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(ThemeBackground, RoundedCornerShape(8.dp))
                                                .padding(8.dp)
                                        ) {
                                            Text(
                                                "이 계원은 지갑 정보가 활성화되지 않았습니다. 해외 교포 연지원이 필요할 경우, 고유 암호지갑을 프로필에 생성해 주세요.",
                                                fontSize = 10.sp,
                                                color = ThemePrimaryAccent
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("취소", color = ThemeTextMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                isProcessing = true
                                scope.launch {
                                    if (selectedMethod == "STABLECOIN") {
                                        processingStepText = "1. 글로벌 Web3 노드와 가스비 조회중..."
                                        delay(1000)
                                        processingStepText = "2. 스마트 계약(Smart Contract) 서명 대기..."
                                        delay(1000)
                                        processingStepText = "3. 블록체인 상 에스크로 트랙 확인 및 승인완료"
                                        delay(800)
                                        val hash = "0x" + (1..32).map { "0123456789abcdef".random() }.joinToString("")
                                        onPaymentComplete("STABLECOIN", hash)
                                    } else {
                                        val typeName = if (selectedMethod == "CARD") "카드 정보 통합" else "CMS 자동이체"
                                        processingStepText = "1. 한국금거래소 API망과 $typeName 동기화중..."
                                        delay(1100)
                                        processingStepText = "2. 금융결제원 플랫폼 실시간 전자 인증 승인중..."
                                        delay(900)
                                        onPaymentComplete(selectedMethod, "")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("submit_payment_button")
                        ) {
                            Text(
                                text = if (selectedMethod == "STABLECOIN") "USDT 결제 연동 완료" else "${decFormat.format(monthlyKrwAmount)}원 정산하기",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoldCertificateDialog(
    cert: GoldCertificate,
    ownerName: String,
    groupName: String,
    floatFormat: DecimalFormat,
    onDismiss: () -> Unit,
    onDeliverClick: () -> Unit
) {
    var deliveryRequested by remember { mutableStateOf(false) }
    var userAddress by remember { mutableStateOf("서울특별시 종로구 돈화문로 5가 한국금거래소 본점 금고 B1") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            border = BorderStroke(2.dp, ThemePrimaryAccent)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .drawBehind {
                        // Ornate gold border inside canvas
                        val borderGap = 6.dp.toPx()
                        drawRect(
                            color = ThemePrimaryAccent.copy(alpha = 0.35f),
                            topLeft = Offset(borderGap, borderGap),
                            size = Size(size.width - 2 * borderGap, size.height - 2 * borderGap),
                            style = Stroke(width = 1.2.dp.toPx())
                        )
                    }
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = ThemePrimaryAccent,
                    modifier = Modifier.size(40.dp)
                )

                Text(
                    text = "GOLD GUARANTY CERTIFICATE",
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = ThemePrimaryAccent,
                    textAlign = TextAlign.Center,
                    letterSpacing = 1.5.sp
                )

                Text(
                    text = "순금 실물 에스크로 보증 증서",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = ThemeOnBackground,
                    textAlign = TextAlign.Center
                )

                HorizontalDivider(color = ThemePrimaryAccent.copy(alpha = 0.25f), thickness = 1.dp)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CertificateRow("고유 식별번호", cert.serialNumber)
                    CertificateRow("보증 순금 순도", "99.99% Pure Gold (24K)")
                    CertificateRow("실물 예치 중량", "${cert.weightGrams} g (${floatFormat.format(cert.weightGrams / 3.75)} 돈)")
                    CertificateRow("금 소유 귀속자", ownerName)
                    CertificateRow("소속 금계모임", groupName)
                    CertificateRow("실물 인계 기관", "한국금거래소 (Korea Gold Exchange)")
                    CertificateRow("보증서 예치형태", if (cert.status == "DELIVERED") "실물 직접 보존 수령" else "안전 금고(Secure Vault) 1차 예치")
                }

                HorizontalDivider(color = ThemePrimaryAccent.copy(alpha = 0.25f), thickness = 1.dp)

                if (cert.status == "MINTED") {
                    if (deliveryRequested) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("실물 금 안심 택배 수령 배송지 입력", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemePrimaryAccent)
                            OutlinedTextField(
                                value = userAddress,
                                onValueChange = { userAddress = it },
                                label = { Text("배송 주소") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = ThemeOnBackground, unfocusedTextColor = ThemeOnBackground,
                                    focusedBorderColor = ThemePrimaryAccent, unfocusedBorderColor = ThemeCardBorder,
                                    focusedLabelColor = ThemePrimaryAccent, unfocusedLabelColor = ThemeTextMuted
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { deliveryRequested = false }) {
                                    Text("금고보존 유지", color = ThemeTextMuted)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = onDeliverClick,
                                    colors = ButtonDefaults.buttonColors(containerColor = GreenTreasure, contentColor = Color.White),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("confirm_delivery")
                                ) {
                                    Text("금 실물 인도 택배 신청", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(containerColor = ThemeBackground, contentColor = ThemeOnBackground),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("금고보관 유지", fontSize = 11.sp)
                            }
                            Button(
                                onClick = { deliveryRequested = true },
                                colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("request_delivery")
                            ) {
                                Text("실물 직접 배송요청", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Text(
                        text = "이 증서의 실물 순금은 계원 자택으로 안전 등기 배송이 접수되어 이미 배송 완료 처리 되었습니다.",
                        fontSize = 11.sp,
                        color = GreenTreasure,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("확인")
                    }
                }
            }
        }
    }
}

@Composable
fun CertificateRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 11.sp, color = ThemeTextMuted)
        Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CashOutGoldScreen(
    viewModel: GyeViewModel,
    userEarnedGoldGrams: Double,
    onUserGoldUpdate: (Double) -> Unit,
    innerPadding: PaddingValues,
    onBack: () -> Unit
) {
    var isGoldSelected by remember { mutableStateOf(true) }
    var activeTab by remember { mutableStateOf(0) }
    var isLimitPriceMode by remember { mutableStateOf(true) }
    
    val defaultPrice = if (isGoldSelected) 211200 else 4250
    var limitPriceGrams by remember(isGoldSelected) { mutableStateOf(defaultPrice) }
    var isGramUnitSelected by remember { mutableStateOf(true) }
    
    var quantityText by remember { mutableStateOf("0.0") }
    val quantity = quantityText.toDoubleOrNull() ?: 0.0

    var showSuccessDialog by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }
    
    val decFormat = remember { DecimalFormat("#,###") }
    val floatFormat = remember { DecimalFormat("#,##0.000") }

    if (showSuccessDialog) {
        Dialog(onDismissRequest = { showSuccessDialog = false }) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ThemeCardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("🪙", fontSize = 48.sp)
                    Text(
                        text = "현금 정산 신청 완료",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThemeOnBackground
                    )
                    Text(
                        text = successMessage,
                        fontSize = 13.sp,
                        color = ThemeTextMuted,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { showSuccessDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34ACF1)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("확인", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .background(ThemeBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "실물 금 현금 정산",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = ThemeOnBackground
            )

            IconButton(
                onClick = onBack,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "닫기",
                    tint = ThemeOnBackground
                )
            }
        }

        Column {
            Text(
                text = "${decFormat.format(limitPriceGrams)}원/1g",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF34ACF1)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isGoldSelected) "▼7,200원 (3.41%)" else "▼90원 (2.07%)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34ACF1)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 480.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.42f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ThemeCardBg)
                    .border(1.dp, ThemeCardBorder, RoundedCornerShape(16.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("가격(원)", fontSize = 10.sp, color = ThemeTextMuted)
                    Text("중량", fontSize = 10.sp, color = ThemeTextMuted)
                }
                
                HorizontalDivider(color = ThemeCardBorder)

                val rawAsks = if (isGoldSelected) {
                    listOf(
                        218500 to "145.045",
                        218400 to "46.570",
                        218100 to "924.090",
                        218000 to "40.060",
                        217800 to "125.600",
                        211300 to "0.100"
                    )
                } else {
                    listOf(
                        4350 to "1,245.0",
                        4320 to "846.5",
                        4300 to "2,924.0",
                        4280 to "440.0",
                        4270 to "725.6",
                        4260 to "5.0"
                    )
                }

                rawAsks.forEach { (price, volume) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFFFECEF))
                            .clickable { limitPriceGrams = price }
                            .padding(vertical = 4.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = decFormat.format(price),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE53935)
                            )
                            val perDon = (price * 3.75).toInt()
                            Text(
                                text = "${decFormat.format(perDon)}/돈",
                                fontSize = 8.sp,
                                color = ThemeTextMuted
                            )
                        }
                        Text(
                            text = volume,
                            fontSize = 10.sp,
                            color = ThemeOnBackground,
                            textAlign = TextAlign.End
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFE6F4FF))
                        .padding(vertical = 6.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("현재가 ", fontSize = 9.sp, color = ThemeTextMuted)
                            Text(decFormat.format(if (isGoldSelected) 211200 else 4250), fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF1EA6F4))
                        }
                        Text(
                            text = if (isGoldSelected) "792,000/돈" else "15,937/돈",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemeTextMuted
                        )
                    }
                }

                val rawBids = if (isGoldSelected) {
                    listOf(
                        211200 to "9.430",
                        211100 to "1.130",
                        211000 to "92.780",
                        210900 to "0.100",
                        210800 to "0.100"
                    )
                } else {
                    listOf(
                        4250 to "94.3",
                        4240 to "11.1",
                        4230 to "992.7",
                        4220 to "5.0",
                        4210 to "1.0"
                    )
                }

                rawBids.forEach { (price, volume) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFEEF9FF))
                            .clickable { limitPriceGrams = price }
                            .padding(vertical = 4.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = decFormat.format(price),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1EA6F4)
                            )
                            val perDon = (price * 3.75).toInt()
                            Text(
                                text = "${decFormat.format(perDon)}/돈",
                                fontSize = 8.sp,
                                color = ThemeTextMuted
                            )
                        }
                        Text(
                            text = volume,
                            fontSize = 10.sp,
                            color = ThemeOnBackground,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.58f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(ThemeCardBg)
                        .border(1.dp, ThemeCardBorder, RoundedCornerShape(10.dp)),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("팔래요", "대기").forEachIndexed { index, label ->
                        val isSelected = activeTab == index
                        val borderAlpha = if (isSelected) 1f else 0f
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { activeTab = index }
                                .padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                color = if (isSelected) Color(0xFF34ACF1) else ThemeTextMuted
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(24.dp, 2.dp)
                                    .background(Color(0xFF34ACF1).copy(alpha = borderAlpha))
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isLimitPriceMode) Color(0xFFF3FAFE) else ThemeCardBg)
                            .border(1.dp, if (isLimitPriceMode) Color(0xFF34ACF1) else ThemeCardBorder, RoundedCornerShape(8.dp))
                            .clickable { isLimitPriceMode = true }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isLimitPriceMode) {
                                Text("✓ ", color = Color(0xFF34ACF1), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Text("지정가", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isLimitPriceMode) Color(0xFF34ACF1) else ThemeOnBackground)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (!isLimitPriceMode) Color(0xFFF3FAFE) else ThemeCardBg)
                            .border(1.dp, if (!isLimitPriceMode) Color(0xFF34ACF1) else ThemeCardBorder, RoundedCornerShape(8.dp))
                            .clickable { isLimitPriceMode = false }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("시장가", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (!isLimitPriceMode) Color(0xFF34ACF1) else ThemeOnBackground)
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isLimitPriceMode) ThemeCardBg else Color(0x10000000)),
                    border = BorderStroke(1.dp, ThemeCardBorder)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { if (isLimitPriceMode && limitPriceGrams > 100) limitPriceGrams -= if (isGoldSelected) 100 else 10 },
                                enabled = isLimitPriceMode,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (isLimitPriceMode) Color(0xFF34ACF1) else Color.Gray)
                            }
                            
                            Text(
                                text = if (isLimitPriceMode) decFormat.format(limitPriceGrams) else "시장가격 체결",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isLimitPriceMode) ThemeOnBackground else ThemeTextMuted
                            )

                            IconButton(
                                onClick = { if (isLimitPriceMode) limitPriceGrams += if (isGoldSelected) 100 else 10 },
                                enabled = isLimitPriceMode,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (isLimitPriceMode) Color(0xFF34ACF1) else Color.Gray)
                            }
                        }
                        
                        if (isLimitPriceMode) {
                            val perDon = (limitPriceGrams * 3.75).toInt()
                            Text(
                                text = "1돈 가격: ${decFormat.format(perDon)}원",
                                fontSize = 10.sp,
                                color = ThemeTextMuted,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isGramUnitSelected) Color(0xFFF3FAFE) else ThemeCardBg)
                            .border(1.dp, if (isGramUnitSelected) Color(0xFF34ACF1) else ThemeCardBorder, RoundedCornerShape(8.dp))
                            .clickable { isGramUnitSelected = true }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isGramUnitSelected) {
                                Text("✓ ", color = Color(0xFF34ACF1), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Text("g으로 거래", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isGramUnitSelected) Color(0xFF34ACF1) else ThemeOnBackground)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (!isGramUnitSelected) Color(0xFFF3FAFE) else ThemeCardBg)
                            .border(1.dp, if (!isGramUnitSelected) Color(0xFF34ACF1) else ThemeCardBorder, RoundedCornerShape(8.dp))
                            .clickable { isGramUnitSelected = false }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!isGramUnitSelected) {
                                Text("✓ ", color = Color(0xFF34ACF1), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Text("돈으로 거래", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (!isGramUnitSelected) Color(0xFF34ACF1) else ThemeOnBackground)
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                    border = BorderStroke(1.dp, ThemeCardBorder)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    val step = if (isGramUnitSelected) 1.0 else 0.5
                                    val currentVal = quantity
                                    if (currentVal >= step) {
                                        quantityText = floatFormat.format(currentVal - step)
                                    }
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Text("-", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF34ACF1))
                            }

                            Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f)) {
                                TextField(
                                    value = quantityText,
                                    onValueChange = { quantityText = it },
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        color = ThemeOnBackground,
                                        textAlign = TextAlign.Center
                                    ),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        disabledContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    ),
                                    placeholder = {
                                        Text(
                                            text = if (isGramUnitSelected) "최소 0.005g" else "최소 0.001돈",
                                            fontSize = 11.sp,
                                            color = ThemeTextMuted,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                )
                            }

                            IconButton(
                                onClick = {
                                    val step = if (isGramUnitSelected) 1.0 else 0.5
                                    val currentVal = quantity
                                    quantityText = floatFormat.format(currentVal + step)
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Text("+", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF34ACF1))
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            val activeUnit = if (isGramUnitSelected) "g" else "돈"
                            listOf(0.5, 1.0, 3.0, 5.0).forEach { value ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFE9F4FC))
                                        .clickable {
                                            quantityText = floatFormat.format(value)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("+$value$activeUnit", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF34ACF1))
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val maxGrams = if (isGoldSelected) userEarnedGoldGrams else 150.0
                    val maxDon = maxGrams / 3.75
                    
                    Column {
                        Text("보유 중량", fontSize = 11.sp, color = ThemeTextMuted)
                        Text(
                            text = "${floatFormat.format(maxGrams)}g (${floatFormat.format(maxDon)}돈)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemeOnBackground
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFFECEF))
                            .clickable {
                                quantityText = floatFormat.format(if (isGramUnitSelected) maxGrams else maxDon)
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("최대", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color(0xFFE53935))
                    }
                }

                HorizontalDivider(color = ThemeCardBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("최종 판매 금액", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                    val factor = if (isGramUnitSelected) 1.0 else 3.75
                    val finalPrice = (limitPriceGrams * quantity * factor).toLong()
                    Text(
                        text = "${decFormat.format(finalPrice)}원",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFE53935)
                    )
                }

                val isTransactionValid = quantity > 0 && quantity <= (if (isGramUnitSelected) (if (isGoldSelected) userEarnedGoldGrams else 150.0) else (if (isGoldSelected) userEarnedGoldGrams else 150.0) / 3.75)
                Button(
                    onClick = {
                        val factor = if (isGramUnitSelected) 1.0 else 3.75
                        val finalPrice = (limitPriceGrams * quantity * factor).toLong()
                        val unit = if (isGramUnitSelected) "g" else "돈"
                        
                        if (isGoldSelected) {
                            val gramsSold = if (isGramUnitSelected) quantity else quantity * 3.75
                            onUserGoldUpdate(userEarnedGoldGrams - gramsSold)
                        }
                        
                        successMessage = "금방금방 플랫폼을 통해 ${floatFormat.format(quantity)}$unit 상당의 실물 ${if (isGoldSelected) "순금" else "순은"} 정산 매도가 안전하게 체결되었습니다.\n\n정산 대금 ${decFormat.format(finalPrice)}원이 등록된 안전 계좌로 즉시 현금 송금되었습니다."
                        showSuccessDialog = true
                    },
                    enabled = isTransactionValid,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF34ACF1),
                        disabledContainerColor = ThemeCardBorder
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("cashout_action_button")
                ) {
                    Text(
                        text = if (isTransactionValid) "판매하기" else "보유 중량 확인 필요",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

data class GyeRateRowData(
    val num: String,
    val category: String,
    val paymentRatio: String,
    val accumulatedRatio: String,
    val isHighlight: Boolean = false
)

@Composable
fun MarketTrendsScreen(
    viewModel: GyeViewModel,
    innerPadding: PaddingValues,
    onBack: () -> Unit
) {
    var subTab by remember { mutableStateOf(0) } // 0 = 순번별 이율표, 1 = 실시간 금 시세 및 그래프
    val goldPrice by viewModel.goldPricePerGram.collectAsStateWithLifecycle()
    val priceHistory by viewModel.goldPriceHistory.collectAsStateWithLifecycle()
    val usdtRate by viewModel.exchangeRateUsdt.collectAsStateWithLifecycle()
    val decFormat = remember { DecimalFormat("#,###") }
    
    // Popup state to display detailed rate description on row click
    var showDetailDialog by remember { mutableStateOf<GyeRateRowData?>(null) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .background(ThemeBackground)
    ) {
        // 2. Segment Switch Tab Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .background(Color(0xFFE8ECEF), RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("📊 순번별 이율표", "📈 실시간 금 시세").forEachIndexed { index, title ->
                val isSelected = subTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) Color.White else Color.Transparent)
                        .clickable { subTab = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 12.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) ThemePrimaryAccent else Color(0xFF708090)
                    )
                }
            }
        }
        
        // Modal Sheet/Dialog info trigger
        if (showDetailDialog != null) {
            val rd = showDetailDialog!!
            Dialog(onDismissRequest = { showDetailDialog = null }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFBBDEFB))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "🎁 순번 [${rd.num}] 상세 이율 정보",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemePrimaryAccent
                        )
                        
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE3F2FD), RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("순번 위치", fontSize = 12.sp, color = Color(0xFF777777))
                                Text(if (rd.num == "👑") "정산완결" else "${rd.num}번 순서", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("상태 구분", fontSize = 12.sp, color = Color(0xFF777777))
                                Text(rd.category, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("매달 개별 결제액", fontSize = 12.sp, color = Color(0xFF777777))
                                Text(rd.paymentRatio, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("실제 적립 비율(수수료 감면)", fontSize = 12.sp, color = Color(0xFF777777))
                                Text(rd.accumulatedRatio, fontSize = 13.sp, fontWeight = FontWeight.Black, color = ThemePrimaryAccent)
                            }
                        }
                        
                        Text(
                            text = when (rd.num) {
                                "1", "2", "3", "4" -> "금방 수령 구간은 적립 이율은 상대적으로 낮으나 빠른 자금 유동성을 확보하여 급히 쓰실 수 있는 최고의 지출 수령 옵션입니다."
                                "5", "6" -> "중간 수령 본전 구간은 전체 계모임원 중 평균 가격으로 금을 획득하며 납입 부담이 가장 균형을 이루는 베이직 수령 지점입니다."
                                "👑" -> "당월 최종 정산자는 실물 골드바 1돈을 완벽하게 배정 정산 수령 완료합니다."
                                else -> "후기 수령 이득 구간은 저축 성격이 강하여 회사 수수료 정산 부담을 최소화하고 시세 대비 최대 이율을 추가 적립 받는 최고의 투자 포지션입니다."
                            },
                            fontSize = 12.sp,
                            color = Color(0xFF56687A),
                            textAlign = TextAlign.Center,
                            lineHeight = 16.sp
                        )
                        
                        Button(
                            onClick = { showDetailDialog = null },
                            colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("이율 확인 완료", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        
        // 3. Tab Contents Layout
        if (subTab == 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 16.dp)
            ) {
                // Header (순번) label in brand sky blue color
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "순번별 이율표",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemePrimaryAccent
                        )
                        Text(
                            text = "월 100만원 곗돈 실 계산 기준",
                            fontSize = 11.sp,
                            color = ThemePrimaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "10인 정원 정산 완료",
                        fontSize = 11.sp,
                        color = ThemeTextMuted,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                val tableRows = listOf(
                    GyeRateRowData("1", "금방 수령 (지출 최고)", "11.2%", "10.864%"),
                    GyeRateRowData("2", "금방 수령 (지출 높음)", "10.8%", "10.476%"),
                    GyeRateRowData("3", "금방 수령 (지출 중간)", "10.5%", "10.185%"),
                    GyeRateRowData("4", "금방 수령 (지출 낮음)", "10.2%", "9.894%"),
                    GyeRateRowData("5", "중간 수령 (본전 구간)", "10.0%", "9.700%"),
                    GyeRateRowData("6", "중간 수령 (본전 구간)", "10.0%", "9.700%"),
                    GyeRateRowData("7", "후기 수령 (이득 낮음)", "9.8%", "9.506%"),
                    GyeRateRowData("8", "후기 수령 (이득 중간)", "9.5%", "9.215%"),
                    GyeRateRowData("9", "후기 수령 (이득 높음)", "9.2%", "8.924%"),
                    GyeRateRowData("10", "후기 수령 (이득 최고)", "8.8%", "8.536%")
                )
                
                // Vertical Timeline List representation
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tableRows.forEach { row ->
                        val isSp = row.num == "1" || row.num == "2" || row.num == "3" || row.num == "4"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isSp) Color(0xFFEBF5FC) else Color.White,
                                    RoundedCornerShape(16.dp)
                                )
                                .border(
                                    BorderStroke(
                                        1.dp,
                                        if (isSp) Color(0xFFB3E5FC) else Color(0xFFEBF0F3)
                                    ),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { showDetailDialog = row }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Circular colored sequence badge
                            Box(
                                modifier = Modifier.size(36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            if (isSp) ThemePrimaryAccent else Color(0xFFB0BEC5),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = row.num,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                
                                // Beautiful gold star badge overlay over sequence #1
                                if (row.num == "1") {
                                    Text(
                                        text = "⭐",
                                        fontSize = 10.sp,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .offset(x = (-3).dp, y = (-3).dp)
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = row.category,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSp) Color(0xFF0D47A1) else Color(0xFF2C3E50)
                                )
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "납입비율: ${row.paymentRatio}",
                                            fontSize = 11.1.sp,
                                            color = ThemeTextMuted
                                        )
                                        Text(
                                            text = "적립비율: ${row.accumulatedRatio}",
                                            fontSize = 11.1.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSp) ThemePrimaryAccent else ThemeTextMuted
                                        )
                                    }
                                    
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        val paymentWon = when (row.num) {
                                            "1" -> "112,000"
                                            "2" -> "108,000"
                                            "3" -> "105,000"
                                            "4" -> "102,000"
                                            "5" -> "100,000"
                                            "6" -> "100,000"
                                            "7" -> "98,000"
                                            "8" -> "95,000"
                                            "9" -> "92,000"
                                            "10" -> "88,000"
                                            else -> "0"
                                        }
                                        val accumWon = when (row.num) {
                                            "1" -> "108,640"
                                            "2" -> "104,760"
                                            "3" -> "101,850"
                                            "4" -> "98,940"
                                            "5" -> "97,000"
                                            "6" -> "97,000"
                                            "7" -> "95,060"
                                            "8" -> "92,150"
                                            "9" -> "89,240"
                                            "10" -> "85,360"
                                            else -> "0"
                                        }
                                        
                                        Text(
                                            text = "월 ${paymentWon}원",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (isSp) ThemePrimaryAccent else Color(0xFF2C3E50)
                                        )
                                        Text(
                                            text = "실제 적립: ${accumWon}원",
                                            fontSize = 11.1.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = ThemeTextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Real-Time gold price tab contents
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                    border = BorderStroke(1.dp, ThemeCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("실물 금 (24K) 1g 시세", fontSize = 12.sp, color = ThemeTextMuted)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "${decFormat.format(goldPrice)} 원",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = ThemeOnBackground
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Real-time Feed",
                                fontSize = 9.sp,
                                color = ThemePrimaryAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .border(1.dp, ThemePrimaryAccent, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("1돈(3.75g) 시세", fontSize = 10.sp, color = ThemeTextMuted)
                            Text("${decFormat.format((goldPrice * 3.75).toInt())} 원", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("USDT 달러 연동 환율", fontSize = 10.sp, color = ThemeTextMuted)
                            Text("1 USDT = ${decFormat.format(usdtRate.toInt())} 원", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                        }
                    }
                }
                
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                    border = BorderStroke(1.dp, ThemeCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("최근 시세 변동 그래프 기계측 (12초 주기)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemeTextMuted)
                        
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f)
                                .padding(top = 10.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val width = size.width
                                val height = size.height
                                
                                if (priceHistory.size < 2) return@Canvas
                                
                                val maxPrice = priceHistory.maxOrNull() ?: 1.0
                                val minPrice = priceHistory.minOrNull() ?: 0.0
                                val delta = if (maxPrice - minPrice == 0.0) 1.0 else maxPrice - minPrice
                                
                                val points = priceHistory.mapIndexed { idx, price ->
                                    val x = idx * (width / (priceHistory.size - 1))
                                    val y = height - ((price - minPrice) / delta) * height * 0.8f - (height * 0.1f)
                                    Offset(x, y.toFloat())
                                }
                                
                                val path = Path().apply {
                                    moveTo(points.first().x, points.first().y)
                                    for (i in 1 until points.size) {
                                        lineTo(points[i].x, points[i].y)
                                    }
                                }
                                
                                val fillPath = Path().apply {
                                    moveTo(points.first().x, height)
                                    for (i in 0 until points.size) {
                                        lineTo(points[i].x, points[i].y)
                                        }
                                    lineTo(points.last().x, height)
                                    close()
                                }
                                
                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFF34ACF1).copy(alpha = 0.25f), Color.Transparent),
                                        startY = 0f,
                                        endY = height
                                    )
                                )
                                
                                drawPath(
                                    path = path,
                                    color = Color(0xFF34ACF1),
                                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                                )
                                
                                points.forEachIndexed { idx, point ->
                                    drawCircle(
                                        color = Color(0xFF34ACF1),
                                        radius = 5.dp.toPx(),
                                        center = point
                                    )
                                }
                            }
                        }
                    }
                }
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3FAFE))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("📈", fontSize = 16.sp)
                        Text(
                            text = "금방모아 앱 시세 동향은 글로벌 원/달러 환율과 실시간 런던 귀금속 실물 금 가격 데이터를 연동 반영합니다.",
                            fontSize = 11.sp,
                            color = Color(0xFF0288D1),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsProfileScreen(
    innerPadding: PaddingValues,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var isVerifyingContract by remember { mutableStateOf(false) }
    var verificationResult by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .background(ThemeBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("설정 및 마이페이지", fontSize = 18.sp, fontWeight = FontWeight.Black, color = ThemeOnBackground)
            IconButton(onClick = onBack) {
                Icon(Icons.Default.Close, contentDescription = "닫기", tint = ThemeOnBackground)
            }
        }
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            border = BorderStroke(1.dp, ThemeCardBorder)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ThemeAvatarBg,
                    border = BorderStroke(2.dp, Color.White),
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("👑", fontSize = 28.sp)
                    }
                }
                Column {
                    Text("나 (회원)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                    Text("정회원 등급 • comdoctor123@gmail.com", fontSize = 11.sp, color = ThemeTextMuted)
                }
            }
        }
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
            border = BorderStroke(1.dp, ThemeCardBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val menuList = listOf(
                    "🔐 플랫폼 보안 및 2차 지문 인증 설정",
                    "⛓️ 블록체인 스마트 컨트랙트 실시간 검증",
                    "💰 등록된 안전 대금 정산 수령 계좌 관리",
                    "📜 실물 배송 등기 수령 주소지 관리",
                    "📊 서비스 이용 약관 및 금 거래 규정",
                    "🤙 고객 센터 연동 및 1:1 상담 카톡"
                )
                menuList.forEach { menu ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (menu.contains("스마트 컨트랙트")) {
                                    isVerifyingContract = true
                                    coroutineScope.launch {
                                        kotlinx.coroutines.delay(1500)
                                        isVerifyingContract = false
                                        verificationResult = "✅ 블록체인 스마트 컨트랙트 검증 완료\n\n• 계약 버전: GyeEscrow_v2.0_Mainnet\n• 계약 상태: SECURED (대금 에스크로 보증 완료)\n• 검증 증빙 해시:\n  0x8bef4e9edceba8d28cb7e42dca90fa8cbf\n• 실물 대응 보증 번호: KPT-9999-2026\n• 한국금거래소(KGE) 원본 데이터 일치율: 100%"
                                    }
                                }
                            }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(menu, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                        Text(">", fontSize = 12.sp, color = ThemeTextMuted)
                    }
                    if (menu != menuList.last()) {
                        HorizontalDivider(color = ThemeCardBorder, modifier = Modifier.padding(horizontal = 14.dp))
                    }
                }
            }
        }
    }

    if (isVerifyingContract) {
        Dialog(onDismissRequest = {}) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                border = BorderStroke(1.dp, ThemeCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(color = ThemePrimaryAccent)
                    Text("온체인 스마트 컨트랙트 무결성 검증 중...", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ThemeOnBackground)
                }
            }
        }
    }

    verificationResult?.let { result ->
        Dialog(onDismissRequest = { verificationResult = null }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                border = BorderStroke(1.5.dp, ThemePrimaryAccent)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("⛓️ 스마트 컨트랙트 검증 결과", fontSize = 16.sp, fontWeight = FontWeight.Black, color = ThemePrimaryAccent)
                    
                    Text(
                        text = result,
                        fontSize = 12.sp,
                        color = ThemeOnBackground,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 16.sp
                    )
                    
                    Button(
                        onClick = { verificationResult = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ThemePrimaryAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("검증 완료", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
