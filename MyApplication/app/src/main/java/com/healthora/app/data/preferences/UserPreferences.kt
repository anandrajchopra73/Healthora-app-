package com.healthora.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "healthora_prefs")

class UserPreferences(private val context: Context) {
    
    companion object {
        val USER_ID_KEY = stringPreferencesKey("user_id")
        val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        val LAST_SYNC_KEY = longPreferencesKey("last_sync_time")
        val OFFLINE_MODE_KEY = booleanPreferencesKey("offline_mode")
        val FIRST_LAUNCH_KEY = booleanPreferencesKey("first_launch")
        val AUTH_TOKEN_KEY = stringPreferencesKey("auth_token")
    }
    
    val userId: Flow<String?> = context.dataStore.data.map { it[USER_ID_KEY] }
    val userEmail: Flow<String?> = context.dataStore.data.map { it[USER_EMAIL_KEY] }
    val lastSyncTime: Flow<Long> = context.dataStore.data.map { it[LAST_SYNC_KEY] ?: 0L }
    val isOfflineMode: Flow<Boolean> = context.dataStore.data.map { it[OFFLINE_MODE_KEY] ?: false }
    val isFirstLaunch: Flow<Boolean> = context.dataStore.data.map { it[FIRST_LAUNCH_KEY] ?: true }
    
    suspend fun setUserId(id: String) {
        context.dataStore.edit { it[USER_ID_KEY] = id }
    }
    
    suspend fun setUserEmail(email: String) {
        context.dataStore.edit { it[USER_EMAIL_KEY] = email }
    }
    
    suspend fun setLastSync(time: Long) {
        context.dataStore.edit { it[LAST_SYNC_KEY] = time }
    }
    
    suspend fun setOfflineMode(offline: Boolean) {
        context.dataStore.edit { it[OFFLINE_MODE_KEY] = offline }
    }
    
    suspend fun setFirstLaunch(isFirst: Boolean) {
        context.dataStore.edit { it[FIRST_LAUNCH_KEY] = isFirst }
    }
    
    suspend fun clearUserData() {
        context.dataStore.edit {
            it.remove(USER_ID_KEY)
            it.remove(USER_EMAIL_KEY)
            it.remove(AUTH_TOKEN_KEY)
            it[LAST_SYNC_KEY] = 0L
        }
    }
}
