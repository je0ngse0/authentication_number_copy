package kr.co.codeclip

import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

object ClipboardService {
    fun copy(value: String) {
        Toolkit.getDefaultToolkit()
            .systemClipboard
            .setContents(StringSelection(value), null)
    }
}

