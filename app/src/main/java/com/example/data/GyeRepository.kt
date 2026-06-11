package com.example.data

import com.example.model.GyeGroup
import com.example.model.GyeMember
import com.example.model.PaymentRecord
import com.example.model.GoldCertificate
import kotlinx.coroutines.flow.Flow

class GyeRepository(private val gyeDao: GyeDao) {

    val allGroups: Flow<List<GyeGroup>> = gyeDao.getAllGroups()

    fun getGroupById(groupId: Int): Flow<GyeGroup?> = gyeDao.getGroupById(groupId)

    fun getMembersByGroupId(groupId: Int): Flow<List<GyeMember>> = gyeDao.getMembersByGroupId(groupId)

    fun getPaymentsByGroupId(groupId: Int): Flow<List<PaymentRecord>> = gyeDao.getPaymentsByGroupId(groupId)

    fun getCertificatesByGroupId(groupId: Int): Flow<List<GoldCertificate>> = gyeDao.getCertificatesByGroupId(groupId)

    suspend fun createGyeGroup(group: GyeGroup, members: List<GyeMember>) {
        val groupId = gyeDao.insertGroup(group).toInt()
        val membersWithId = members.map { it.copy(groupId = groupId) }
        gyeDao.insertMembers(membersWithId)
    }

    suspend fun updateGroup(group: GyeGroup) {
        gyeDao.updateGroup(group)
    }

    suspend fun updateMember(member: GyeMember) {
        gyeDao.updateMember(member)
    }

    suspend fun updateMembers(members: List<GyeMember>) {
        gyeDao.updateMembers(members)
    }

    suspend fun addPayment(payment: PaymentRecord) {
        gyeDao.insertPayment(payment)
    }

    suspend fun addCertificate(certificate: GoldCertificate) {
        gyeDao.insertCertificate(certificate)
    }

    suspend fun deleteGyeGroup(groupId: Int) {
        gyeDao.deleteCertificatesByGroup(groupId)
        gyeDao.deletePaymentsByGroup(groupId)
        gyeDao.deleteMembersByGroup(groupId)
        gyeDao.deleteGroup(groupId)
    }
}
