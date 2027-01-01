package io.github.mangi.eta.agent.voice

import android.app.Application
import android.content.Context
import android.provider.Settings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [27])
class DefaultAssistantRoleTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    private fun writeSecure(key: String, value: String?) {
        Settings.Secure.putString(context.contentResolver, key, value)
    }

    @Test
    fun `status reports Eta when voice interaction service is Eta`() {
        val eta = DefaultAssistantRole.etaComponent(context).flattenToShortString()
        writeSecure("voice_interaction_service", eta)
        writeSecure("assistant", eta)

        val status = DefaultAssistantRole.status(context)

        assertTrue(status.etaSelected)
        assertEquals(context.packageName, status.currentPackage)
    }

    @Test
    fun `status prefers voice interaction service over assistant activity`() {
        writeSecure("voice_interaction_service", "com.google.android.googlequicksearchbox/com.google.android.voiceinteraction.GsaVoiceInteractionService")
        writeSecure("assistant", DefaultAssistantRole.etaComponent(context).flattenToShortString())

        val status = DefaultAssistantRole.status(context)

        assertFalse(status.etaSelected)
        assertEquals("com.google.android.googlequicksearchbox", status.currentPackage)
    }

    @Test
    fun `status reports other assistant when voice interaction is blank`() {
        writeSecure("voice_interaction_service", "")
        writeSecure("assistant", "com.google.android.googlequicksearchbox/com.google.android.voiceinteraction.GsaVoiceInteractionService")

        val status = DefaultAssistantRole.status(context)

        assertFalse(status.etaSelected)
        assertEquals("com.google.android.googlequicksearchbox", status.currentPackage)
    }

    @Test
    fun `status reports no assistant when settings are empty`() {
        writeSecure("voice_interaction_service", null)
        writeSecure("assistant", null)

        val status = DefaultAssistantRole.status(context)

        assertFalse(status.etaSelected)
        assertNull(status.currentPackage)
        assertNull(status.currentLabel)
    }

    @Test
    fun `eta components match manifest declarations`() {
        assertEquals(
            "${context.packageName}/.agent.voice.EtaVoiceInteractionService",
            DefaultAssistantRole.etaComponent(context).flattenToShortString(),
        )
        assertEquals(
            "${context.packageName}/.agent.voice.EtaRecognitionService",
            DefaultAssistantRole.etaRecognitionComponent(context).flattenToShortString(),
        )
    }

    @Test
    fun `role request intent is unavailable below Android 10`() {
        assertNull(DefaultAssistantRole.roleRequestIntent(context))
    }
}
