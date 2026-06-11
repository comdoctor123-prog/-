package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.GyeRepository
import com.example.model.GoldCertificate
import com.example.model.GyeGroup
import com.example.model.GyeMember
import com.example.model.PaymentRecord
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class GyeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GyeRepository

    // Gold Price State
    private val _goldPricePerGram = MutableStateFlow(118450.0) // KRW per 1 gram
    val goldPricePerGram: StateFlow<Double> = _goldPricePerGram.asStateFlow()

    private val _goldPriceHistory = MutableStateFlow<List<Double>>(
        listOf(116800.0, 117200.0, 116950.0, 117900.0, 118100.0, 118300.0, 118450.0)
    )
    val goldPriceHistory: StateFlow<List<Double>> = _goldPriceHistory.asStateFlow()

    private val _exchangeRateUsdt = MutableStateFlow(1385.0) // KRW per USDT
    val exchangeRateUsdt: StateFlow<Double> = _exchangeRateUsdt.asStateFlow()

    // Active UI states
    private val _selectedGroupId = MutableStateFlow<Int?>(null)
    val selectedGroupId: StateFlow<Int?> = _selectedGroupId.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = GyeRepository(database.gyeDao())
        
        // Start simulated gold price updates
        startGoldPriceSimulation()
    }

    val allGroups: StateFlow<List<GyeGroup>> = repository.allGroups
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val selectedGroup: StateFlow<GyeGroup?> = _selectedGroupId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getGroupById(id)
            } else {
                flowOf(null)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val selectedGroupMembers: StateFlow<List<GyeMember>> = _selectedGroupId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getMembersByGroupId(id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val selectedGroupPayments: StateFlow<List<PaymentRecord>> = _selectedGroupId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getPaymentsByGroupId(id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val selectedGroupCertificates: StateFlow<List<GoldCertificate>> = _selectedGroupId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getCertificatesByGroupId(id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectGroup(groupId: Int?) {
        _selectedGroupId.value = groupId
    }

    private fun startGoldPriceSimulation() {
        viewModelScope.launch {
            while (true) {
                delay(12000) // update price every 12 seconds
                val changePercent = (Random.nextDouble() - 0.48) * 0.003 // biased slightly upward
                val currentPrice = _goldPricePerGram.value
                val newPrice = (currentPrice * (1 + changePercent)).coerceIn(112000.0, 130000.0)
                _goldPricePerGram.value = Math.round(newPrice).toDouble()

                // Update USDT rate slightly
                val exChangePercent = (Random.nextDouble() - 0.5) * 0.001
                val currentEx = _exchangeRateUsdt.value
                _exchangeRateUsdt.value = Math.round(currentEx * (1 + exChangePercent) * 10.0) / 10.0

                // Append and keep history to 7 points
                val currentHistory = _goldPriceHistory.value.toMutableList()
                currentHistory.removeAt(0)
                currentHistory.add(Math.round(newPrice).toDouble())
                _goldPriceHistory.value = currentHistory
            }
        }
    }

    // Helper math to calculate the deposit amount for a group
    fun calculateMonthlyTotalCostForGroup(group: GyeGroup): Double {
        return group.targetGoldWeight * _goldPricePerGram.value
    }

    fun calculateMonthlyBasePerMember(group: GyeGroup): Double {
        val totalCost = calculateMonthlyTotalCostForGroup(group)
        return totalCost / group.cycleMonths
    }

    fun calculateMonthlyFeePerMember(group: GyeGroup): Double {
        return calculateMonthlyBasePerMember(group) * 0.02 // 2.0% Fixed operating commission
    }

    fun calculateMonthlyTotalPerMember(group: GyeGroup): Double {
        val base = calculateMonthlyBasePerMember(group)
        val fee = calculateMonthlyFeePerMember(group)
        return base + fee
    }

    fun calculateUsdtPerMember(group: GyeGroup): Double {
        val krwAmount = calculateMonthlyTotalPerMember(group)
        return krwAmount / _exchangeRateUsdt.value
    }

    // Dynamic Turn-based Pricing: Earlier turn orders pay more, later turn orders pay less.
    fun getTurnFactor(cycleMonths: Int, turnOrder: Int): Double {
        val n = cycleMonths.toDouble()
        val t = turnOrder.toDouble()
        val mean = (n + 1.0) / 2.0
        val alpha = 0.04 // 4% difference factor per step
        return 1.0 + alpha * (mean - t)
    }

    fun calculateMonthlyBaseForMember(group: GyeGroup, turnOrder: Int): Double {
        val baseAvg = calculateMonthlyBasePerMember(group)
        val factor = getTurnFactor(group.cycleMonths, turnOrder)
        return baseAvg * factor
    }

    fun calculateMonthlyFeeForMember(group: GyeGroup, turnOrder: Int): Double {
        // Platform commission is strictly fixed at 2% of the base amount of that specific turn order
        return calculateMonthlyBaseForMember(group, turnOrder) * 0.02
    }

    fun calculateMonthlyTotalForMember(group: GyeGroup, turnOrder: Int): Double {
        val base = calculateMonthlyBaseForMember(group, turnOrder)
        val fee = calculateMonthlyFeeForMember(group, turnOrder)
        return base + fee
    }

    fun calculateUsdtForMember(group: GyeGroup, turnOrder: Int): Double {
        val krwAmount = calculateMonthlyTotalForMember(group, turnOrder)
        return krwAmount / _exchangeRateUsdt.value
    }

    // Interactive actions
    fun createGyeGroup(name: String, targetGoldWeight: Double, memberNames: List<String>, isEthWalletUsed: Boolean) {
        viewModelScope.launch {
            val numMembers = memberNames.size.coerceIn(5, 10)
            val gyeGroup = GyeGroup(
                name = name,
                targetGoldWeight = targetGoldWeight,
                cycleMonths = numMembers
            )

            val members = memberNames.mapIndexed { idx, mName ->
                val mockWallet = if (isEthWalletUsed) {
                    "0x" + (1..40).map { "0123456789abcdef".random() }.joinToString("")
                } else {
                    ""
                }
                GyeMember(
                    groupId = 0,
                    name = mName,
                    turnOrder = idx + 1,
                    walletAddress = mockWallet,
                    paymentStatus = "PENDING"
                )
            }

            repository.createGyeGroup(gyeGroup, members)
        }
    }

    fun simulateAutomaticPaymentForMember(memberId: Int, paymentType: String, txHash: String = "") {
        viewModelScope.launch {
            val group = selectedGroup.value ?: return@launch
            val members = selectedGroupMembers.value
            val member = members.find { it.id == memberId } ?: return@launch

            if (member.paymentStatus == "PAID") return@launch

            val krwAmount = calculateMonthlyTotalForMember(group, member.turnOrder)

            // 1. Log payment
            val payment = PaymentRecord(
                groupId = group.id,
                memberId = member.id,
                monthIndex = group.currentMonthIndex,
                amountPaid = krwAmount,
                paymentType = paymentType,
                paymentDate = System.currentTimeMillis(),
                txHash = txHash
            )
            repository.addPayment(payment)

            // 2. Clear status
            val updatedMember = member.copy(paymentStatus = "PAID")
            repository.updateMember(updatedMember)

            // 3. Check if all members paid this month. If so, automatically generate certificate and option to advance
            checkAndGenerateCertificateIfAllPaid()
        }
    }

    private suspend fun checkAndGenerateCertificateIfAllPaid() {
        val group = selectedGroup.value ?: return
        val members = repository.getMembersByGroupId(group.id).first()
        val allPaidThisMonth = members.all { it.paymentStatus == "PAID" }

        if (allPaidThisMonth) {
            // All members paid! The recipient of this month receives the Gold Certificate.
            val recipientIndex = (group.currentMonthIndex - 1) % group.cycleMonths + 1
            val recipient = members.find { it.turnOrder == recipientIndex }
            
            if (recipient != null) {
                // Generate a custom gold certificate
                val certNo = "GC-${9999 + Random.nextInt(10000, 90000)}-${recipient.id}"
                val cert = GoldCertificate(
                    groupId = group.id,
                    memberId = recipient.id,
                    weightGrams = group.targetGoldWeight,
                    serialNumber = certNo,
                    status = "MINTED"
                )
                repository.addCertificate(cert)
            }
        }
    }

    fun advanceToNextMonth() {
        viewModelScope.launch {
            val group = selectedGroup.value ?: return@launch
            val members = selectedGroupMembers.value

            if (group.currentMonthIndex >= group.cycleMonths) {
                // Gye finished successfully!
                val updatedGroup = group.copy(isActive = false)
                repository.updateGroup(updatedGroup)
            } else {
                // Advance to next month index
                val updatedGroup = group.copy(currentMonthIndex = group.currentMonthIndex + 1)
                repository.updateGroup(updatedGroup)

                // Reset member payment status for the next month
                val resetMembers = members.map { it.copy(paymentStatus = "PENDING") }
                repository.updateMembers(resetMembers)
            }
        }
    }

    fun deliverCertificate(certificateId: Int, newStatus: String) {
        viewModelScope.launch {
            // Find certificate
            val certificates = selectedGroupCertificates.value
            val cert = certificates.find { it.id == certificateId } ?: return@launch
            val updatedCert = cert.copy(status = newStatus)
            
            // Re-insert or update
            // Wait, we don't have an update certificate in Dao, let's look at Dao.
            // In GyeDao: we have @Insert with OnConflictStrategy.REPLACE! So addCertificate compiles as insertCertificate, which updates on conflict if same ID
            repository.addCertificate(updatedCert)
        }
    }

    fun deleteGroup(groupId: Int) {
        viewModelScope.launch {
            repository.deleteGyeGroup(groupId)
            if (_selectedGroupId.value == groupId) {
                _selectedGroupId.value = null
            }
        }
    }

    // Inject demo data if DB is empty
    fun seedDemoDataIfNecessary() {
        viewModelScope.launch {
            val currentList = repository.allGroups.first()
            if (currentList.isEmpty()) {
                // Create a couple of highly realistic demo Gye groups conforming to BMC layout
                
                // Group 1: 아이티센 시범 1호 계 (5 members, target 3.75g = 1 Don)
                val group1Name = "아이티센 금계 파일럿 1호"
                val members1 = listOf("골드리치", "황금나무", "이민중 부장", "최연희 주임", "정태우 책임")
                
                // Create Group 1
                val g1Id = repository.createGyeGroup(
                    GyeGroup(name = group1Name, targetGoldWeight = 3.75, cycleMonths = 5, currentMonthIndex = 1),
                    members1.mapIndexed { idx, name ->
                        GyeMember(
                            groupId = 0,
                            name = name,
                            turnOrder = idx + 1,
                            walletAddress = "0x" + (1..32).map { "0123456789abcdef".random() }.joinToString(""),
                            paymentStatus = if (idx < 2) "PAID" else "PENDING"
                        )
                    }
                )

                // Add initial payment history for group 1 if needed, we'll let it be managed dynamically by user

                // Group 2: 글로벌 금 자산 형성 모임 (8 members, target 10g)
                val group2Name = "글로벌 금 자산 소액 적립 계"
                val members2 = listOf("미소천사", "행복충전", "황금소나무", "대박기원", "부자열차", "금빛미소", "행복나무", "사랑가득")
                repository.createGyeGroup(
                    GyeGroup(name = group2Name, targetGoldWeight = 10.0, cycleMonths = 8, currentMonthIndex = 2),
                    members2.mapIndexed { idx, name ->
                        GyeMember(
                            groupId = 0,
                            name = name,
                            turnOrder = idx + 1,
                            walletAddress = "0x" + (1..32).map { "0123456789abcdef".random() }.joinToString(""),
                            paymentStatus = "PENDING"
                        )
                    }
                )
            }
        }
    }
}
