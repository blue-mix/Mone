package com.example.money.data.datastore
//
//import android.content.Context
//import androidx.datastore.preferences.core.booleanPreferencesKey
//import androidx.datastore.preferences.core.stringPreferencesKey
//import androidx.datastore.preferences.core.edit
//import kotlinx.coroutines.flow.Flow
//import kotlinx.coroutines.flow.first
//import kotlinx.coroutines.flow.map
//
//object UserPreferences {
//    private val CURRENCY_KEY = stringPreferencesKey("selected_currency")
//
//    fun getSelectedCurrency(context: Context): Flow<String> {
//        return context.dataStore.data.map { preferences ->
//            preferences[CURRENCY_KEY] ?: "USD" // Default to USD
//        }
//    }
//
//    suspend fun saveSelectedCurrency(context: Context, currency: String) {
//        context.dataStore.edit { settings ->
//            settings[CURRENCY_KEY] = currency
//        }
//    }
//    private val PERMISSION_KEY = booleanPreferencesKey("sms_permission")
//
//    suspend fun saveSmsPermission(context: Context, granted: Boolean) {
//        context.dataStore.edit { prefs -> prefs[PERMISSION_KEY] = granted }
//    }
//
//    suspend fun getSmsPermission(context: Context): Boolean {
//        return context.dataStore.data.map { prefs -> prefs[PERMISSION_KEY] ?: false }.first()
//    }
//}
//
//import android.content.Context
//import androidx.datastore.preferences.core.booleanPreferencesKey
//import androidx.datastore.preferences.core.stringPreferencesKey
//import androidx.datastore.preferences.core.edit
//import kotlinx.coroutines.flow.first
//import kotlinx.coroutines.flow.map
//
//object UserPreferences {
//    private val CURRENCY_KEY = stringPreferencesKey("selected_currency")
//    private val SMS_PERMISSION_KEY = booleanPreferencesKey("sms_permission")
//    private val NOTIFICATION_PERMISSION_KEY = booleanPreferencesKey("notification_permission")
//
//    fun getSelectedCurrency(context: Context) = context.dataStore.data.map { prefs ->
//        prefs[CURRENCY_KEY] ?: "USD"
//    }
//
//    suspend fun saveSelectedCurrency(context: Context, currency: String) {
//        context.dataStore.edit { prefs ->
//            prefs[CURRENCY_KEY] = currency
//        }
//    }
//
//    suspend fun saveSmsPermission(context: Context, granted: Boolean) {
//        context.dataStore.edit { prefs ->
//            prefs[SMS_PERMISSION_KEY] = granted
//        }
//    }
//
//    suspend fun getSmsPermission(context: Context): Boolean {
//        return context.dataStore.data.map { prefs ->
//            prefs[SMS_PERMISSION_KEY] ?: false
//        }.first()
//    }
//
//    suspend fun saveNotificationPermission(context: Context, granted: Boolean) {
//        context.dataStore.edit { prefs ->
//            prefs[NOTIFICATION_PERMISSION_KEY] = granted
//        }
//    }
//
//    suspend fun getNotificationPermission(context: Context): Boolean {
//        return context.dataStore.data.map { prefs ->
//            prefs[NOTIFICATION_PERMISSION_KEY] ?: false
//        }.first()
//    }
//}
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

object UserPreferences {

    private val CURRENCY_KEY = stringPreferencesKey("selected_currency")
    private val SMS_PERMISSION_KEY = booleanPreferencesKey("sms_permission")
    private val NOTIFICATION_PERMISSION_KEY = booleanPreferencesKey("notification_permission")

    private val SMS_PARSING_ENABLED_KEY = booleanPreferencesKey("sms_parsing_enabled")
    private val NOTIFICATION_PARSING_ENABLED_KEY = booleanPreferencesKey("notification_parsing_enabled")

    // Currency
    fun getSelectedCurrency(context: Context): Flow<String> =
        context.dataStore.data.map { prefs -> prefs[CURRENCY_KEY] ?: "USD" }

    suspend fun saveSelectedCurrency(context: Context, currency: String) {
        context.dataStore.edit { prefs -> prefs[CURRENCY_KEY] = currency }
    }

    // Permission Flags (set from system response)
    suspend fun saveSmsPermission(context: Context, granted: Boolean) {
        context.dataStore.edit { prefs -> prefs[SMS_PERMISSION_KEY] = granted }
    }

    suspend fun getSmsPermission(context: Context): Boolean {
        return context.dataStore.data.map { prefs -> prefs[SMS_PERMISSION_KEY] ?: false }.first()
    }

    suspend fun saveNotificationPermission(context: Context, granted: Boolean) {
        context.dataStore.edit { prefs -> prefs[NOTIFICATION_PERMISSION_KEY] = granted }
    }

    suspend fun getNotificationPermission(context: Context): Boolean {
        return context.dataStore.data.map { prefs -> prefs[NOTIFICATION_PERMISSION_KEY] ?: false }.first()
    }

    // Parsing Toggles (from UI switches)
    suspend fun setSmsParsingEnabled(context: Context, enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[SMS_PARSING_ENABLED_KEY] = enabled }
    }

    fun getSmsParsingEnabled(context: Context): Flow<Boolean> {
        return context.dataStore.data.map { prefs -> prefs[SMS_PARSING_ENABLED_KEY] ?: true }
    }

    suspend fun setNotificationParsingEnabled(context: Context, enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[NOTIFICATION_PARSING_ENABLED_KEY] = enabled }
    }

    fun getNotificationParsingEnabled(context: Context): Flow<Boolean> {
        return context.dataStore.data.map { prefs -> prefs[NOTIFICATION_PARSING_ENABLED_KEY] ?: true }
    }
}


