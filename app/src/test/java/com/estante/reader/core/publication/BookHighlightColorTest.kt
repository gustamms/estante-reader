package com.estante.reader.core.publication

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookHighlightColorTest {
    @Test
    fun opcoesDoMenuTemOsMesmosIdsEmOrdem() {
        assertEquals(
            listOf("amber", "sage", "lavender", "coral", "sky"),
            BookHighlightColor.entries.map { it.id },
        )
    }

    @Test
    fun rotulosDoMenuVemDoEnum() {
        assertEquals(
            listOf("Âmbar", "Sálvia", "Lavanda", "Coral", "Azul"),
            BookHighlightColor.entries.map { it.label },
        )
    }

    @Test
    fun idValidoEhAceitoEIdsAntigosDoMenuSaoRejeitados() {
        BookHighlightColor.entries.forEach { assertTrue(BookHighlightColor.isValidId(it.id)) }
        listOf("yellow", "green", "blue", "pink").forEach { assertFalse(BookHighlightColor.isValidId(it)) }
    }
}
