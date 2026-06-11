package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gye_groups")
data class GyeGroup(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val targetGoldWeight: Double, // target gold weight in grams for the recipient (e.g., 3.75g, 10g)
    val cycleMonths: Int,         // usually matching the number of members (5 to 10)
    val currentMonthIndex: Int = 1, // current month of the Gye (1-based index)
    val commissionRate: Double = 0.02, // platform fee (2% constant as per BMC)
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "gye_members")
data class GyeMember(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupId: Int,
    val name: String,
    val turnOrder: Int,            // which month they receive the gold (1 to N)
    val walletAddress: String = "", // USDT/USDC wallet address for global stablecoin transactions
    val paymentStatus: String = "PENDING" // PENDING, PAID for the current month index
)

@Entity(tableName = "payment_records")
data class PaymentRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupId: Int,
    val memberId: Int,
    val monthIndex: Int,          // which month of the Gye cycle this payment is for
    val amountPaid: Double,       // amount in KRW
    val paymentType: String,      // CASH, CARD, STABLECOIN
    val paymentDate: Long,
    val txHash: String = "",      // Simulated blockchain tx hash for STABLECOIN
    val isPaid: Boolean = true
)

@Entity(tableName = "gold_certificates")
data class GoldCertificate(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupId: Int,
    val memberId: Int,
    val weightGrams: Double,      // physical gold weight certified (e.g. 3.75g)
    val serialNumber: String,     // guaranteed certificate serial number e.g. GC-9999-XXXX
    val issueDate: Long = System.currentTimeMillis(),
    val status: String = "MINTED" // MINTED, SAFE_DEPOSIT, DELIVERED
)
