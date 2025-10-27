package com.example.patrolmanager_v8

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStore = UserDataStore(application.applicationContext)

    private val _company = MutableStateFlow("")
    val company: StateFlow<String> = _company

    private val _branch = MutableStateFlow("")
    val branch: StateFlow<String> = _branch

    private val _worker = MutableStateFlow("")
    val worker: StateFlow<String> = _worker

    init {
        viewModelScope.launch {
            _company.value = dataStore.getCompany()
            _branch.value = dataStore.getBranch()
            _worker.value = dataStore.getWorker()
        }
    }

    fun saveSettings(company: String, branch: String, worker: String) {
        viewModelScope.launch {
            dataStore.saveCompany(company)
            dataStore.saveBranch(branch)
            dataStore.saveWorker(worker)
            _company.value = company
            _branch.value = branch
            _worker.value = worker
        }
    }
}
