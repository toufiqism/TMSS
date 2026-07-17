package com.banglatrac.tmss.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.banglatrac.tmss.domain.model.Session
import com.banglatrac.tmss.domain.model.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore by preferencesDataStore(name = "session")

@Serializable
private data class StoredSession(
    val token: String,
    val userId: String,
    val userName: String,
    val userDesignation: String,
    val userEmail: String
)

private fun StoredSession.toDomain() = Session(
    token = token,
    user = User(id = userId, name = userName, designation = userDesignation, email = userEmail)
)

private fun Session.toStored() = StoredSession(
    token = token,
    userId = user.id,
    userName = user.name,
    userDesignation = user.designation,
    userEmail = user.email
)

@Singleton
class SessionLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val sessionKey = stringPreferencesKey("session_json")

    val session: Flow<Session?> = context.sessionDataStore.data.map { prefs ->
        prefs[sessionKey]?.let { json ->
            runCatching { Json.decodeFromString<StoredSession>(json) }.getOrNull()
        }?.toDomain()
    }

    suspend fun save(session: Session) {
        context.sessionDataStore.edit { prefs ->
            prefs[sessionKey] = Json.encodeToString(session.toStored())
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { prefs -> prefs.remove(sessionKey) }
    }
}
