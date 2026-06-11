package com.example.data

import androidx.room.*
import com.example.model.GyeGroup
import com.example.model.GyeMember
import com.example.model.PaymentRecord
import com.example.model.GoldCertificate
import kotlinx.coroutines.flow.Flow

@Dao
interface GyeDao {
    @Query("SELECT * FROM gye_groups ORDER BY createdAt DESC")
    fun getAllGroups(): Flow<List<GyeGroup>>

    @Query("SELECT * FROM gye_groups WHERE id = :groupId LIMIT 1")
    fun getGroupById(groupId: Int): Flow<GyeGroup?>

    @Query("SELECT * FROM gye_members WHERE groupId = :groupId ORDER BY turnOrder ASC")
    fun getMembersByGroupId(groupId: Int): Flow<List<GyeMember>>

    @Query("SELECT * FROM payment_records WHERE groupId = :groupId")
    fun getPaymentsByGroupId(groupId: Int): Flow<List<PaymentRecord>>

    @Query("SELECT * FROM gold_certificates WHERE groupId = :groupId")
    fun getCertificatesByGroupId(groupId: Int): Flow<List<GoldCertificate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: GyeGroup): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<GyeMember>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertificate(certificate: GoldCertificate): Long

    @Update
    suspend fun updateGroup(group: GyeGroup)

    @Update
    suspend fun updateMember(member: GyeMember)

    @Update
    suspend fun updateMembers(members: List<GyeMember>)

    @Query("DELETE FROM gye_groups WHERE id = :groupId")
    suspend fun deleteGroup(groupId: Int)

    @Query("DELETE FROM gye_members WHERE groupId = :groupId")
    suspend fun deleteMembersByGroup(groupId: Int)

    @Query("DELETE FROM payment_records WHERE groupId = :groupId")
    suspend fun deletePaymentsByGroup(groupId: Int)

    @Query("DELETE FROM gold_certificates WHERE groupId = :groupId")
    suspend fun deleteCertificatesByGroup(groupId: Int)
}
