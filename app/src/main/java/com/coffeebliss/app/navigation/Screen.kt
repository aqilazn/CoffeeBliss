package com.coffeebliss.app.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Home : Screen("home")
    object AddMember : Screen("add_member")
    object MemberCard : Screen("member_card/{memberId}") {
        fun createRoute(memberId: Int) = "member_card/$memberId"
    }
    object EditProfile : Screen("edit_profile/{memberId}") {
        fun createRoute(memberId: Int) = "edit_profile/$memberId"
    }
    object Transaction : Screen("transaction/{memberId}") {
        fun createRoute(memberId: Int) = "transaction/$memberId"
    }
    object TransactionHistory : Screen("transaction_history/{memberId}") {
        fun createRoute(memberId: Int) = "transaction_history/$memberId"
    }
    object Reward : Screen("reward/{memberId}") {
        fun createRoute(memberId: Int) = "reward/$memberId"
    }
    object RedeemHistory : Screen("redeem_history/{memberId}") {
        fun createRoute(memberId: Int) = "redeem_history/$memberId"
    }
}
