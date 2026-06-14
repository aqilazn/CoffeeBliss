package com.coffeebliss.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class Member(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String,
    val points: Int = 0,
    val totalPointsEarned: Int = 0
) {
    val memberId: String
        get() = "MBR${id.toString().padStart(5, '0')}"

    val membershipTier: String
        get() = when {
            totalPointsEarned >= 600 -> "PLATINUM"
            totalPointsEarned >= 300 -> "GOLD"
            totalPointsEarned >= 100 -> "SILVER"
            else -> "BRONZE"
        }
}
