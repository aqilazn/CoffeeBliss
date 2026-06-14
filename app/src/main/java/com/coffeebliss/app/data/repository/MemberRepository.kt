package com.coffeebliss.app.data.repository

import com.coffeebliss.app.data.dao.MemberDao
import com.coffeebliss.app.data.dao.RedeemHistoryDao
import com.coffeebliss.app.data.dao.TransactionDao
import com.coffeebliss.app.data.entity.Member
import com.coffeebliss.app.data.entity.RedeemHistory
import com.coffeebliss.app.data.entity.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.*

class MemberRepository(
    private val memberDao: MemberDao,
    private val transactionDao: TransactionDao,
    private val redeemHistoryDao: RedeemHistoryDao
) {

    val allMembers: Flow<List<Member>> = memberDao.getAllMembers()
    val memberCount: Flow<Int> = memberDao.getMemberCount()

    suspend fun insertMember(member: Member): Long = memberDao.insertMember(member)

    suspend fun getMemberByEmail(email: String): Member? = memberDao.getMemberByEmail(email)

    suspend fun updateMember(member: Member) = memberDao.updateMember(member)

    fun getMemberById(id: Int): Flow<Member?> = memberDao.getMemberById(id)

    fun getTransactionsByMember(memberId: Int): Flow<List<Transaction>> =
        transactionDao.getTransactionsByMember(memberId)

    fun getRedeemHistoryByMember(memberId: Int): Flow<List<RedeemHistory>> =
        redeemHistoryDao.getByMember(memberId)

    suspend fun addTransaction(memberId: Int, amount: Double) {
        val pointEarned = (amount / 10000).toInt()
        val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        val date = dateFormat.format(Date())

        val transaction = Transaction(
            memberId = memberId,
            amount = amount,
            pointEarned = pointEarned,
            date = date
        )
        transactionDao.insertTransaction(transaction)

        // Update member points
        val members = allMembers.first()
        val member = members.find { it.id == memberId } ?: return
        val updated = member.copy(
            points = member.points + pointEarned,
            totalPointsEarned = member.totalPointsEarned + pointEarned
        )
        memberDao.updateMember(updated)
    }

    suspend fun redeemPoints(member: Member, rewardName: String, pointsToRedeem: Int): Boolean {
        if (member.points < pointsToRedeem) return false
        val updated = member.copy(points = member.points - pointsToRedeem)
        val date = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
        memberDao.redeemReward(
            updated,
            RedeemHistory(
                memberId = member.id,
                rewardName = rewardName,
                pointsUsed = pointsToRedeem,
                date = date
            )
        )
        return true
    }
}
