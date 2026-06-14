package com.coffeebliss.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.coffeebliss.app.data.database.CoffeeBlissDatabase
import com.coffeebliss.app.data.entity.Member
import com.coffeebliss.app.data.entity.RedeemHistory
import com.coffeebliss.app.data.entity.Transaction
import com.coffeebliss.app.data.repository.MemberRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

data class HomeUiState(
    val members: List<Member> = emptyList(),
    val memberCount: Int = 0,
    val isLoading: Boolean = false
)

data class MemberDetailUiState(
    val member: Member? = null,
    val transactions: List<Transaction> = emptyList(),
    val redeemHistory: List<RedeemHistory> = emptyList(),
    val isLoading: Boolean = false,
    val message: String? = null
)

class MemberViewModel(application: Application) : AndroidViewModel(application) {

    private val database = CoffeeBlissDatabase.getDatabase(application)
    private val repository = MemberRepository(
        memberDao = database.memberDao(),
        transactionDao = database.transactionDao(),
        redeemHistoryDao = database.redeemHistoryDao()
    )

    // Home state
    private val _homeState = MutableStateFlow(HomeUiState(isLoading = true))
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    // Member detail state
    private val _detailState = MutableStateFlow(MemberDetailUiState(isLoading = true))
    val detailState: StateFlow<MemberDetailUiState> = _detailState.asStateFlow()

    // Form state
    private val _formMessage = MutableStateFlow<String?>(null)
    val formMessage: StateFlow<String?> = _formMessage.asStateFlow()
    private var detailJob: Job? = null

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            combine(
                repository.allMembers,
                repository.memberCount
            ) { members, count ->
                HomeUiState(members = members, memberCount = count, isLoading = false)
            }.collect { state ->
                _homeState.value = state
            }
        }
    }

    fun loadMemberDetail(memberId: Int) {
        detailJob?.cancel()
        detailJob = viewModelScope.launch {
            combine(
                repository.getMemberById(memberId),
                repository.getTransactionsByMember(memberId),
                repository.getRedeemHistoryByMember(memberId)
            ) { member, transactions, redeemHistory ->
                MemberDetailUiState(
                    member = member,
                    transactions = transactions,
                    redeemHistory = redeemHistory,
                    isLoading = false
                )
            }.collect { state ->
                _detailState.value = state
            }
        }
    }

    fun addMember(name: String, email: String, phone: String, onSuccess: () -> Unit) {
        if (name.isBlank() || email.isBlank() || phone.isBlank()) {
            _formMessage.value = "Semua field wajib diisi!"
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _formMessage.value = "Format email tidak valid!"
            return
        }
        viewModelScope.launch {
            if (repository.getMemberByEmail(email.trim()) != null) {
                _formMessage.value = "Email sudah terdaftar. Silakan login."
                return@launch
            }
            val member = Member(name = name.trim(), email = email.trim(), phone = phone.trim())
            repository.insertMember(member)
            _formMessage.value = "Member berhasil didaftarkan!"
            onSuccess()
        }
    }

    fun updateProfile(member: Member, name: String, email: String, phone: String, onSuccess: () -> Unit) {
        if (name.isBlank() || email.isBlank() || phone.isBlank()) {
            _formMessage.value = "Semua field wajib diisi!"
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _formMessage.value = "Format email tidak valid!"
            return
        }
        viewModelScope.launch {
            val trimmedEmail = email.trim()
            val existingMember = repository.getMemberByEmail(trimmedEmail)
            if (existingMember != null && existingMember.id != member.id) {
                _formMessage.value = "Email sudah digunakan member lain."
                return@launch
            }

            repository.updateMember(
                member.copy(
                    name = name.trim(),
                    email = trimmedEmail,
                    phone = phone.trim()
                )
            )
            _formMessage.value = "Profil berhasil diperbarui!"
            onSuccess()
        }
    }

    fun login(email: String, onSuccess: (Int) -> Unit) {
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _formMessage.value = "Masukkan email yang valid."
            return
        }
        viewModelScope.launch {
            val member = repository.getMemberByEmail(email.trim())
            if (member == null) {
                _formMessage.value = "Member tidak ditemukan. Silakan daftar terlebih dahulu."
            } else {
                _formMessage.value = null
                onSuccess(member.id)
            }
        }
    }

    fun addTransaction(memberId: Int, amount: Double, onSuccess: (Int) -> Unit) {
        if (amount <= 0) {
            _formMessage.value = "Nominal pembelian tidak valid!"
            return
        }
        viewModelScope.launch {
            repository.addTransaction(memberId, amount)
            val pointEarned = (amount / 10000).toInt()
            _formMessage.value = "Transaksi berhasil! +$pointEarned poin"
            onSuccess(pointEarned)
        }
    }

    fun redeemReward(member: Member, rewardName: String, pointsRequired: Int, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.redeemPoints(member, rewardName, pointsRequired)
            if (success) {
                _formMessage.value = "Reward '$rewardName' berhasil ditukar!"
            } else {
                _formMessage.value = "Poin tidak cukup untuk reward ini."
            }
            onResult(success)
        }
    }

    fun clearMessage() {
        _formMessage.value = null
    }
}
