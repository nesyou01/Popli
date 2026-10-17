package com.nesyou.popli.data.user.local

import androidx.datastore.core.okio.OkioSerializer
import com.nesyou.popli.data.user.local.models.UserSession
import kotlinx.serialization.json.Json
import me.tatarka.inject.annotations.Inject
import okio.BufferedSink
import okio.BufferedSource
import okio.use

@Inject
class UserSettingsSerializer(
    private val json: Json
) : OkioSerializer<UserSession> {
    override val defaultValue = UserSession()

    override suspend fun readFrom(source: BufferedSource): UserSession =
        json.decodeFromString(source.use { it.readUtf8() })

    override suspend fun writeTo(t: UserSession, sink: BufferedSink) {
        sink.use {
            it.writeUtf8(json.encodeToString(t))
        }
    }
}