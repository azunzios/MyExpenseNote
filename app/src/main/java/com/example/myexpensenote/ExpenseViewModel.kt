package com.example.myexpensenote

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myexpensenote.data.AppDatabase
import com.example.myexpensenote.data.Expense
import com.example.myexpensenote.data.Profile
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val profileDao = database.profileDao()
    private val expenseDao = database.expenseDao()
    
    // Current selected profile
    private val _currentProfile = MutableStateFlow<Profile?>(null)
    val currentProfile: StateFlow<Profile?> = _currentProfile.asStateFlow()
    
    // All profiles
    val allProfiles: StateFlow<List<Profile>> = profileDao.getAllProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    // Expenses for current profile
    val expenses: StateFlow<List<Expense>> = currentProfile
        .filterNotNull()
        .flatMapLatest { profile ->
            expenseDao.getExpensesByProfile(profile.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    // Total expense for current profile
    val totalExpense: StateFlow<Double> = currentProfile
        .filterNotNull()
        .flatMapLatest { profile ->
            expenseDao.getTotalExpenseByProfile(profile.id)
        }
        .map { it ?: 0.0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    
    init {
        loadDefaultProfile()
    }
    
    private fun loadDefaultProfile() {
        viewModelScope.launch {
            val defaultProfile = profileDao.getDefaultProfile()
            _currentProfile.value = defaultProfile
        }
    }
    
    fun selectProfile(profile: Profile) {
        _currentProfile.value = profile
    }
    
    fun addExpense(title: String, amount: Double, type: String) {
        viewModelScope.launch {
            currentProfile.value?.let { profile ->
                expenseDao.insertExpense(
                    Expense(
                        profileId = profile.id,
                        title = title,
                        amount = amount,
                        type = type
                    )
                )
            }
        }
    }
    
    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseDao.deleteExpense(expense)
        }
    }
    
    fun addProfile(name: String, setAsDefault: Boolean = false) {
        viewModelScope.launch {
            if (setAsDefault) {
                profileDao.clearDefaultProfiles()
            }
            val profileId = profileDao.insertProfile(
                Profile(
                    name = name,
                    isDefault = setAsDefault
                )
            )
            if (setAsDefault) {
                val newProfile = profileDao.getProfileById(profileId)
                newProfile?.let { _currentProfile.value = it }
            }
        }
    }
    
    fun updateProfile(profile: Profile) {
        viewModelScope.launch {
            if (profile.isDefault) {
                profileDao.clearDefaultProfiles()
            }
            profileDao.updateProfile(profile)
            if (profile.isDefault) {
                _currentProfile.value = profile
            }
        }
    }
    
    fun deleteProfile(profile: Profile) {
        viewModelScope.launch {
            // Delete all expenses for this profile
            expenseDao.deleteExpensesByProfile(profile.id)
            // Delete the profile
            profileDao.deleteProfile(profile)
            // If deleted profile was current, load default
            if (_currentProfile.value?.id == profile.id) {
                loadDefaultProfile()
            }
        }
    }
    
    fun setDefaultProfile(profile: Profile) {
        viewModelScope.launch {
            profileDao.clearDefaultProfiles()
            profileDao.updateProfile(profile.copy(isDefault = true))
            _currentProfile.value = profile.copy(isDefault = true)
        }
    }
}