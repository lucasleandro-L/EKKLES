package com.example.ekkles.core.session

import android.content.Context

class SessionManager(context: Context) {

    private val prefs = context.getSharedPreferences("ekkles_session", Context.MODE_PRIVATE)

    fun saveSession(
        token: String,
        userId: String,
        name: String,
        phone: String,
        role: String,
        churchId: Long?,
        churchName: String,
        inviteCode: String
    ) {
        prefs.edit().apply {
            putString(KEY_TOKEN, token)
            putString(KEY_USER_ID, userId)
            putString(KEY_USER_NAME, name)
            putString(KEY_USER_PHONE, phone)
            putString(KEY_USER_ROLE, role)
            if (churchId != null) putLong(KEY_CHURCH_ID, churchId) else remove(KEY_CHURCH_ID)
            putString(KEY_CHURCH_NAME, churchName)
            putString(KEY_INVITE_CODE, inviteCode)
            apply()
        }
    }

    fun saveChurch(
        churchId: Long,
        churchName: String,
        inviteCode: String,
        role: String
    ) {
        prefs.edit().apply {
            putLong(KEY_CHURCH_ID, churchId)
            putString(KEY_CHURCH_NAME, churchName)
            putString(KEY_INVITE_CODE, inviteCode)
            putString(KEY_USER_ROLE, role)
            apply()
        }
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)
    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)
    fun getUserName(): String? = prefs.getString(KEY_USER_NAME, null)
    fun getUserPhone(): String? = prefs.getString(KEY_USER_PHONE, null)
    fun getUserRole(): String? = prefs.getString(KEY_USER_ROLE, null)
    fun getChurchId(): Long? = if (prefs.contains(KEY_CHURCH_ID)) prefs.getLong(KEY_CHURCH_ID, 0L) else null
    fun getChurchName(): String? = prefs.getString(KEY_CHURCH_NAME, null)
    fun getInviteCode(): String? = prefs.getString(KEY_INVITE_CODE, null)

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_CHURCH_ID = "church_id"
        private const val KEY_CHURCH_NAME = "church_name"
        private const val KEY_INVITE_CODE = "invite_code"
    }
}