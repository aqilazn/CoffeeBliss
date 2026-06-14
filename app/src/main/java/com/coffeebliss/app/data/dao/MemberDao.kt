package com.coffeebliss.app.data.dao

import androidx.room.*
import com.coffeebliss.app.data.entity.Member
import com.coffeebliss.app.data.entity.RedeemHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: Member): Long

    @Update
    suspend fun updateMember(member: Member)

    @Insert
    suspend fun insertRedeemHistory(history: RedeemHistory)

    @Transaction
    suspend fun redeemReward(updatedMember: Member, history: RedeemHistory) {
        updateMember(updatedMember)
        insertRedeemHistory(history)
    }

    @Delete
    suspend fun deleteMember(member: Member)

    @Query("SELECT * FROM members ORDER BY name ASC")
    fun getAllMembers(): Flow<List<Member>>

    @Query("SELECT * FROM members WHERE id = :id")
    fun getMemberById(id: Int): Flow<Member?>

    @Query("SELECT * FROM members WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getMemberByEmail(email: String): Member?

    @Query("SELECT COUNT(*) FROM members")
    fun getMemberCount(): Flow<Int>
}
