package com.lezenford.mfr.launcher.service.runner

import com.lezenford.mfr.common.extensions.Logger
import com.lezenford.mfr.launcher.Launcher
import com.lezenford.mfr.launcher.config.properties.ApplicationProperties
import com.lezenford.mfr.launcher.config.properties.GameProperties
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service
import kotlin.io.path.absolutePathString

@Service
@ConditionalOnProperty(name = ["application.platform"], havingValue = "MACOS")
class MacosRunnerService(
    override val applicationProperties: ApplicationProperties,
    override val application: Launcher,
    private val gameProperties: GameProperties
) : RunnerService() {

    override fun startClassicGame() = unsupported("классический Morrowind")

    override fun startClassicLauncher() = unsupported("лаунчер классического Morrowind")

    override fun startMge(): Process = throw UnsupportedOperationException("MGE недоступен на macOS")

    override fun startMcp() = unsupported("Morrowind Code Patch")

    override fun startOpenMwGame() {
        run(gameProperties.openMw.application)
    }

    override fun startOpenMwLauncher() {
        run(gameProperties.openMw.launcher)
    }

    private fun run(command: java.nio.file.Path) {
        val executable = command.absolutePathString()
        val arguments = when {
            // Поддерживаем как прямой путь к бинарнику внутри .app, так и путь к самому .app
            executable.endsWith(".app") -> listOf("/usr/bin/open", "-a", executable)
            else -> listOf(executable)
        }
        ProcessBuilder(arguments)
            .directory(applicationProperties.gameFolder.toFile())
            .redirectOutput(ProcessBuilder.Redirect.DISCARD)
            .redirectError(ProcessBuilder.Redirect.DISCARD)
            .start()
    }

    private fun unsupported(what: String) {
        log.warn("$what не поддерживается на macOS и не будет запущен")
    }

    companion object {
        private val log by Logger()
    }
}
