package kr.co.codeclip

import java.awt.AWTException
import java.awt.Color
import java.awt.EventQueue
import java.awt.Font
import java.awt.MenuItem
import java.awt.PopupMenu
import java.awt.SystemTray
import java.awt.TrayIcon
import java.awt.image.BufferedImage
import kotlin.system.exitProcess

fun main() {
    System.setProperty("apple.awt.UIElement", "true")

    if (!SystemTray.isSupported()) {
        System.err.println("이 환경에서는 메뉴 막대를 사용할 수 없습니다.")
        return
    }

    EventQueue.invokeLater {
        try {
            CodeClipTray().start()
        } catch (error: AWTException) {
            System.err.println("메뉴 막대 아이콘을 만들지 못했습니다: ${error.message}")
        }
    }
}

private class CodeClipTray {
    private val tray = SystemTray.getSystemTray()
    private val popup = PopupMenu()
    private val trayIcon = TrayIcon(createIcon(), "CodeClip", popup).apply {
        isImageAutoSize = true
    }
    private val monitor = MessageMonitor(
        reader = MessageDatabaseReader(),
        extractor = SecretExtractor(),
        onSecretsChanged = ::renderSecrets,
        onError = ::renderError
    )

    fun start() {
        renderSecrets(emptyList())
        tray.add(trayIcon)
        monitor.start()

        Runtime.getRuntime().addShutdownHook(Thread {
            monitor.close()
            tray.remove(trayIcon)
        })
    }

    private fun renderSecrets(secrets: List<DetectedSecret>) {
        EventQueue.invokeLater {
            popup.removeAll()

            if (secrets.isEmpty()) {
                popup.add(MenuItem("새 인증정보를 기다리는 중").apply { isEnabled = false })
            } else {
                secrets.forEach { secret ->
                    popup.add(MenuItem("${secret.menuLabel} 복사").apply {
                        addActionListener {
                            ClipboardService.copy(secret.value)
                            trayIcon.displayMessage(
                                "CodeClip",
                                if (secret.kind == SecretKind.PASSWORD) "PW를 복사했습니다" else "인증번호를 복사했습니다",
                                TrayIcon.MessageType.NONE
                            )
                        }
                    })
                }
            }

            popup.addSeparator()
            popup.add(MenuItem("종료").apply {
                addActionListener {
                    monitor.close()
                    tray.remove(trayIcon)
                    exitProcess(0)
                }
            })
        }
    }

    private fun renderError(message: String) {
        EventQueue.invokeLater {
            popup.removeAll()
            popup.add(MenuItem(message).apply { isEnabled = false })
            popup.addSeparator()
            popup.add(MenuItem("종료").apply { addActionListener { exitProcess(1) } })
            trayIcon.toolTip = "CodeClip: $message"
        }
    }

    private fun createIcon(): BufferedImage {
        val size = 22
        return BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB).apply {
            createGraphics().use { graphics ->
                graphics.color = Color.BLACK
                graphics.font = Font(Font.SANS_SERIF, Font.BOLD, 16)
                graphics.drawString("K", 4, 17)
            }
        }
    }
}

private inline fun <T : java.awt.Graphics> T.use(block: (T) -> Unit) {
    try {
        block(this)
    } finally {
        dispose()
    }
}

