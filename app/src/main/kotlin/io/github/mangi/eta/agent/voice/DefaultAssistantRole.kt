package io.github.mangi.eta.agent.voice

import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import io.github.mangi.eta.agent.device.BoundedRootCommandExecutor
import io.github.mangi.eta.agent.device.RootAccess
import io.github.mangi.eta.core.AndroidAgentLogger
import io.github.mangi.eta.core.safeLogType

/**
 * 系统默认数字助理（系统设置里的“辅助应用”）的读取与设置。
 *
 * 部分 ROM 的设置页缺少摘要控制器：无论当前辅助应用是谁都显示“无”，页面上的开关也不会写入系统设置。
 * Eta 因此在应用内直接读取 secure 设置，并在已授权 Root 时写入 assistant、voice_interaction_service 与
 * voice_recognition_service；Android 10 及以上优先请求系统角色对话框。
 */
internal object DefaultAssistantRole {
    private const val SECURE_ASSISTANT = "assistant"
    private const val SECURE_VOICE_INTERACTION_SERVICE = "voice_interaction_service"
    private const val SECURE_VOICE_RECOGNITION_SERVICE = "voice_recognition_service"
    private const val VOICE_INTERACTION_SERVICE_CLASS =
        "io.github.mangi.eta.agent.voice.EtaVoiceInteractionService"
    private const val RECOGNITION_SERVICE_CLASS =
        "io.github.mangi.eta.agent.voice.EtaRecognitionService"
    private const val ROOT_TIMEOUT_MS = 10_000L

    data class Status(
        val etaSelected: Boolean,
        val currentPackage: String?,
        val currentLabel: String?,
    )

    fun etaComponent(context: Context): ComponentName =
        ComponentName(context.packageName, VOICE_INTERACTION_SERVICE_CLASS)

    fun etaRecognitionComponent(context: Context): ComponentName =
        ComponentName(context.packageName, RECOGNITION_SERVICE_CLASS)

    /** 当前生效的辅助应用：优先 voice_interaction_service，其次 assistant。 */
    fun currentComponent(context: Context): ComponentName? {
        val resolver = context.contentResolver
        return sequenceOf(
            Settings.Secure.getString(resolver, SECURE_VOICE_INTERACTION_SERVICE),
            Settings.Secure.getString(resolver, SECURE_ASSISTANT),
        ).mapNotNull { value -> value?.trim()?.takeIf { it.isNotEmpty() } }
            .mapNotNull { value -> ComponentName.unflattenFromString(value) }
            .firstOrNull()
    }

    fun status(context: Context): Status {
        val current = currentComponent(context)
        val label = current?.let { component ->
            runCatching {
                val pm = context.packageManager
                pm.getApplicationLabel(pm.getApplicationInfo(component.packageName, 0)).toString()
            }.getOrNull()
        }
        return Status(
            etaSelected = current != null && current.packageName == context.packageName,
            currentPackage = current?.packageName,
            currentLabel = label,
        )
    }

    /** Android 10 及以上可以通过系统角色对话框设置默认助理；更低版本没有角色 API。 */
    fun roleRequestIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val roleManager = context.getSystemService(RoleManager::class.java) ?: return null
        if (!roleManager.isRoleAvailable(RoleManager.ROLE_ASSISTANT)) return null
        return roleManager.createRequestRoleIntent(RoleManager.ROLE_ASSISTANT)
    }

    /** 通过 Root 写入三项 secure 设置；返回读回后 Eta 是否已成为默认助理。 */
    fun setWithRoot(context: Context): Boolean {
        val appContext = context.applicationContext
        if (!RootAccess.isGranted) return false
        val voiceInteraction = etaComponent(appContext).flattenToShortString()
        val recognition = etaRecognitionComponent(appContext).flattenToShortString()
        val command = listOf(
            "settings put secure $SECURE_ASSISTANT $voiceInteraction",
            "settings put secure $SECURE_VOICE_INTERACTION_SERVICE $voiceInteraction",
            "settings put secure $SECURE_VOICE_RECOGNITION_SERVICE $recognition",
        ).joinToString("; ")
        val result = runCatching {
            BoundedRootCommandExecutor(AndroidAgentLogger).use { executor ->
                executor.execute(command = command, timeoutMillis = ROOT_TIMEOUT_MS)
            }
        }.getOrElse { error ->
            AndroidAgentLogger.warn("Default assistant root command failed: type=${error.safeLogType()}")
            return false
        }
        if (!result.ok) {
            AndroidAgentLogger.warn(
                "Default assistant root command failed: exit=${result.exitCode} " +
                    "error=${result.errorCode.ifEmpty { "none" }} timedOut=${result.timedOut}",
            )
            return false
        }
        return status(appContext).etaSelected
    }
}
