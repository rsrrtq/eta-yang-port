package io.github.mangi.eta.agent.terminal

import android.content.Context
import io.github.mangi.eta.core.AndroidAgentLogger
import io.github.mangi.eta.data.repository.LinuxEnvironmentSettingsRepository
import java.io.File

/** 两个 Linux rootfs 共用的磁盘布局和就绪判定。 */
internal object LinuxEnvironmentPaths {
    const val READY_MARKER = ".eta-environment-ready"

    fun environmentDir(context: Context, distribution: LinuxDistribution): File =
        environmentDir(context, distribution, LinuxEnvironmentSettingsRepository.backend(context, distribution))

    fun environmentDir(context: Context, distribution: LinuxDistribution, backend: LinuxExecutionBackend): File =
        if (backend == LinuxExecutionBackend.CHROOT) {
            File(context.filesDir, "terminal/${distribution.wireName}")
        } else {
            TerminalPrivateStorage.prootEnvironment(context.filesDir, distribution)
        }

    fun rootfsDir(context: Context, distribution: LinuxDistribution): File =
        File(environmentDir(context, distribution), "rootfs")

    fun rootfsDir(context: Context, distribution: LinuxDistribution, backend: LinuxExecutionBackend): File =
        File(environmentDir(context, distribution, backend), "rootfs")

    fun legacyRootfsDir(context: Context, distribution: LinuxDistribution): File =
        rootfsDir(context, distribution, LinuxExecutionBackend.CHROOT)

    fun backendOf(rootfsPath: String?): LinuxExecutionBackend =
        if (TerminalPrivateStorage.isProotPath(rootfsPath)) LinuxExecutionBackend.PROOT else LinuxExecutionBackend.CHROOT

    fun rootfsReady(rootfsPath: String?): Boolean {
        if (rootfsPath.isNullOrBlank()) return false
        return File(rootfsPath, READY_MARKER).isFile
    }

    /**
     * chroot 内以 root 身份创建的文件会继承 su 域的 SELinux 标签；不回标为 app 数据上下文时，
     * app 进程会因 MCS 类别不匹配读取失败，就绪标记会被误判为未就绪。
     * PROOT 环境的文件由 app 身份创建，无需处理。
     */
    suspend fun relabelFileForApp(rootfsPath: String, relativePath: String): Boolean {
        if (backendOf(rootfsPath) != LinuxExecutionBackend.CHROOT) return true
        val appDataContext = appDataSelinuxContext() ?: return false
        val result = InstallerShellRunner.run(
            command = "chcon " + shellQuote(appDataContext) + " " +
                shellQuote(File(rootfsPath, relativePath).absolutePath),
            timeoutSeconds = 30,
            environment = TerminalEnvironment.ANDROID,
        )
        AndroidAgentLogger.info(
            "Linux environment action=relabel_for_app path=${relativePath} " +
                "outcome=${if (result.exitCode == 0) "succeeded" else "failed"} exitCode=${result.exitCode}",
        )
        return result.exitCode == 0
    }

    /** App-private files created by su inherit Magisk's SELinux domain unless relabeled explicitly. */
    fun appDataSelinuxContext(): String? = runCatching {
        val processContext = File("/proc/self/attr/current").readText().trimEnd('\u0000', '\n')
        val categories = processContext.substringAfterLast(":s0", missingDelimiterValue = "")
        require(categories.matches(Regex("(?:\\:c[0-9]+(?:,c[0-9]+)*)?")))
        "u:object_r:app_data_file:s0$categories"
    }.getOrNull()
}
