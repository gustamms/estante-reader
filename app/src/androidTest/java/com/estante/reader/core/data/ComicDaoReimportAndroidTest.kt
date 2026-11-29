package com.estante.reader.core.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Regressão da perda de grifos na reimportação: o upsert não pode apagar a linha do livro. */
@RunWith(AndroidJUnit4::class)
class ComicDaoReimportAndroidTest {
    private lateinit var database: ComicDatabase

    @Before
    fun openDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, ComicDatabase::class.java).allowMainThreadQueries().build()
        database.openHelper.writableDatabase.execSQL("PRAGMA foreign_keys = ON")
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun upsertDoMesmoIdPreservaGrifos() = runBlocking {
        val dao = database.comicDao()
        val highlights = database.bookHighlightDao()
        val original = comic(id = HASH_OLD, hash = HASH_OLD, title = "Original")
        dao.upsert(original)
        highlights.insert(highlight(bookId = HASH_OLD))

        dao.upsert(original.copy(title = "Título novo"))

        assertEquals("Título novo", dao.findById(HASH_OLD)?.title)
        assertNotNull(highlights.findById(HIGHLIGHT_ID))
    }

    @Test
    fun novoItemComOutroHashNaoAfetaOGrifoDoAntigo() = runBlocking {
        val dao = database.comicDao()
        val highlights = database.bookHighlightDao()
        dao.upsert(comic(id = HASH_OLD, hash = HASH_OLD, title = "Original"))
        highlights.insert(highlight(bookId = HASH_OLD))

        dao.upsert(comic(id = HASH_NEW, hash = HASH_NEW, title = "Versão alterada"))

        assertNotNull(dao.findById(HASH_OLD))
        assertNotNull(highlights.findById(HIGHLIGHT_ID))
        assertEquals(HASH_NEW, dao.findById(HASH_NEW)?.id)
    }

    private fun comic(id: String, hash: String, title: String) = ComicEntity(
        id = id,
        contentHash = hash,
        title = title,
        displayName = "$title.cbz",
        format = ComicFormat.CBZ,
        managedPath = "/tmp/$id.cbz",
        sourceUri = "content://documento",
        pageCount = 3,
        coverPageIndex = 0,
        coverPath = null,
        importState = ComicImportState.READY,
        importError = null,
        addedAt = 1L,
        lastOpenedAt = null,
        lastPageIndex = 0,
        lastRegionId = null,
        completed = false,
    )

    private fun highlight(bookId: String) = BookHighlightEntity(
        id = HIGHLIGHT_ID,
        bookId = bookId,
        chapterIndex = 0,
        chapterHref = "capitulo.xhtml",
        startOffset = 0,
        endOffset = 5,
        selectedText = "texto",
        prefix = "",
        suffix = "",
        colorId = "amber",
        createdAt = 1L,
    )

    private companion object {
        const val HASH_OLD = "a".repeat(64)
        const val HASH_NEW = "b".repeat(64)
        const val HIGHLIGHT_ID = "highlight-1"
    }
}
