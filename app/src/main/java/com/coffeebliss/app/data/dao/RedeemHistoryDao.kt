package com.coffeebliss.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.coffeebliss.app.data.entity.RedeemHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface RedeemHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: RedeemHistory)

    @Query("SELECT * FROM redeem_history WHERE memberId = :memberId ORDER BY id DESC")
    fun getByMember(memberId: Int): Flow<List<RedeemHistory>>
}
