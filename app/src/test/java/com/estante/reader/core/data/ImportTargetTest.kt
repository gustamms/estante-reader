package com.estante.reader.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ImportTargetTest {
    private val hashA = "a".repeat(64)
    private val hashB = "b".repeat(64)

    private fun comic(id: String, contentHash: String?) = ComicEntity(
        id = id,
        contentHash = contentHash,
        title = "Título",
        displayName = "arquivo.cbz",
        format = ComicFormat.CBZ,
        managedPath = null,
        sourceUri = "content://documento",
        pageCount = 1,
        coverPageIndex = 0,
        coverPath = null,
        importState = ComicImportState.READY,
        importError = null,
        addedAt = 0L,
        lastOpenedAt = null,
        lastPageIndex = 0,
        lastRegionId = null,
        completed = false,
    )

    @Test
    fun semRegistroAnteriorCriaItemComOHash() {
        assertEquals(ImportTarget.CreateNew(hashB), resolveImportTarget(null, hashB))
    }

    @Test
    fun registroLegadoSemHashEReaproveitado() {
        val legacy = comic("legacy-1", contentHash = null)
        val target = resolveImportTarget(legacy, hashB)
        assertEquals(ImportTarget.UpdateLegacy(legacy), target)
        assertEquals("legacy-1", target.id)
    }

    @Test
    fun hashDiferenteCriaItemNovoEDeixaOAntigoIntacto() {
        val prior = comic(hashA, contentHash = hashA)
        assertEquals(ImportTarget.CreateNew(hashB), resolveImportTarget(prior, hashB))
    }

    @Test
    fun mesmoHashNaoChegaAteAqui() {
        assertThrows(IllegalArgumentException::class.java) {
            resolveImportTarget(comic(hashA, contentHash = hashA), hashA)
        }
    }
}
