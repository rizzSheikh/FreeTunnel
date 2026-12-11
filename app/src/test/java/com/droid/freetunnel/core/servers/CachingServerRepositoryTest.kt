package com.droid.freetunnel.core.servers

import com.droid.freetunnel.provider.Server
import com.droid.freetunnel.provider.ServerProvider
import com.droid.freetunnel.server
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException

class CachingServerRepositoryTest {

    private class FakeProvider(var result: () -> List<Server>) : ServerProvider {
        var calls = 0
        override suspend fun fetchServers(): List<Server> {
            calls++
            delay(10)
            return result()
        }
    }

    private val provider = FakeProvider { listOf(server("slow", 200), server("unknown", null), server("fast", 5)) }
    private val repository = CachingServerRepository(provider)
    private fun hosts() = repository.list.value.servers.map { it.host.substringBefore('.') }

    @Test fun sortsByPingWithUnknownLast() = runTest {
        repository.load()
        assertEquals(listOf("fast", "slow", "unknown"), hosts())
    }

    @Test fun dropsDuplicates() = runTest {
        provider.result = { listOf(server("a"), server("a")) }
        repository.load()
        assertEquals(listOf("a"), hosts())
    }

    @Test fun loadUsesTheCache() = runTest {
        repository.load()
        repository.load()
        assertEquals(1, provider.calls)
    }

    @Test fun concurrentLoadsFetchOnce() = runTest {
        launch { repository.load() }
        launch { repository.load() }
        testScheduler.advanceUntilIdle()
        assertEquals(1, provider.calls)
    }

    @Test fun anEmptyListIsCachedAndIsNotAnError() = runTest {
        provider.result = { emptyList() }
        repository.load()
        repository.load()
        assertEquals(1, provider.calls)
        assertNull(repository.list.value.error)
    }

    @Test fun refreshFetchesAgain() = runTest {
        repository.load()
        provider.result = { listOf(server("new")) }
        repository.refresh()
        assertEquals(listOf("new"), hosts())
    }

    @Test fun failedRefreshKeepsTheOldServers() = runTest {
        repository.load()
        provider.result = { throw IOException("offline") }
        repository.refresh()
        assertEquals(3, hosts().size)
        assertEquals("offline", repository.list.value.error)
        assertEquals(false, repository.list.value.loading)
    }

    @Test fun loadRetriesAfterAFailureAndClearsTheError() = runTest {
        val good = provider.result
        provider.result = { throw IOException("offline") }
        repository.load()
        provider.result = good
        repository.load()
        assertEquals(3, hosts().size)
        assertNull(repository.list.value.error)
    }
}
