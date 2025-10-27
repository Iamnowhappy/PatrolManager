package com.example.patrolmanager_v8

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("user_prefs")

class UserDataStore(private val context: Context) {
    companion object {
        private val COMPANY_KEY = stringPreferencesKey("company")
        private val BRANCH_KEY = stringPreferencesKey("branch")
        private val WORKER_KEY = stringPreferencesKey("worker")
        private val POINT_COUNT_KEY = intPreferencesKey("point_count")
    }

    suspend fun saveCompany(value: String) {
        context.dataStore.edit { it[COMPANY_KEY] = value }
    }

    suspend fun saveBranch(value: String) {
        context.dataStore.edit { it[BRANCH_KEY] = value }
    }

    suspend fun saveWorker(value: String) {
        context.dataStore.edit { it[WORKER_KEY] = value }
    }

    suspend fun savePointCount(value: Int) {
        context.dataStore.edit { it[POINT_COUNT_KEY] = value }
    }

    suspend fun getCompany(): String =
        context.dataStore.data.map { it[COMPANY_KEY] ?: "" }.first()

    suspend fun getBranch(): String =
        context.dataStore.data.map { it[BRANCH_KEY] ?: "" }.first()

    suspend fun getWorker(): String =
        context.dataStore.data.map { it[WORKER_KEY] ?: "" }.first()

    suspend fun getPointCount(): Int =
        context.dataStore.data.map { it[POINT_COUNT_KEY] ?: 0 }.first()
}
