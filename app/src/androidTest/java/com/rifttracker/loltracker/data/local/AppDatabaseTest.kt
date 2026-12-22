package com.rifttracker.loltracker.data.local

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rifttracker.loltracker.di.AppContainer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Teste de instrumentação: roda no emulador/aparelho, com o Android de verdade.
 * Verifica o que o build sozinho não prova: o banco abre, o schema bate e o
 * AppContainer devolve sempre a mesma instância.
 */
@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private lateinit var context: Context
    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        // Garante que cada teste começa com o banco vazio.
        context.deleteDatabase("rift-tracker.db")
        container = AppContainer(context)
    }

    @After
    fun tearDown() {
        container.database.close()
        context.deleteDatabase("rift-tracker.db")
    }

    @Test
    fun databaseIsSingleton() {
        assertSame(container.database, container.database)
    }

    @Test
    fun upsertDoesNotDuplicateAndUpdatesTimestamp() = runBlocking {
        val dao = container.database.recentSearchDao()

        dao.upsert(RecentSearchEntity("Faker#KR1", 100L))
        dao.upsert(RecentSearchEntity("Faker#KR1", 200L))

        val rows = dao.observeRecent().first()
        assertEquals(1, rows.size)
        assertEquals(200L, rows.single().searchedAt)
    }

    @Test
    fun queryRespectsLimitAndTrimKeepsTen() = runBlocking {
        val dao = container.database.recentSearchDao()

        repeat(15) { index ->
            dao.upsert(RecentSearchEntity("Player$index#BR1", index.toLong()))
        }

        assertEquals(10, dao.observeRecent().first().size)

        dao.trimTo(10)
        assertEquals(10, dao.observeRecent().first().size)
    }
}
