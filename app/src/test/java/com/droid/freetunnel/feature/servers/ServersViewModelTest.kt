package com.droid.freetunnel.feature.servers

import com.droid.freetunnel.FakeServerRepository
import com.droid.freetunnel.MainDispatcherRule
import com.droid.freetunnel.core.model.SelectedServerStore
import com.droid.freetunnel.core.servers.ServerList
import com.droid.freetunnel.feature.servers.viewmodel.ServersUiEvent
import com.droid.freetunnel.feature.servers.viewmodel.ServersViewModel
import com.droid.freetunnel.server
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.plus
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ServersViewModelTest {
    @get:Rule val mainDispatcher = MainDispatcherRule()

    private val japan = server("jp")
    private val korea = server("kr", country = "Korea", code = "KR")
    private val repository = FakeServerRepository(ServerList(listOf(japan, korea), updatedAt = 1))
    private val selected = SelectedServerStore()

    private fun viewModel() = ServersViewModel(repository, selected)

    @Test fun loadsOnStart() {
        viewModel()
        assertEquals(1, repository.loads)
    }

    @Test fun showsTheRepositoryList() = runTest {
        val viewModel = viewModel()
        viewModel.state.launchIn(backgroundScope + UnconfinedTestDispatcher(testScheduler))
        assertEquals(listOf(japan, korea), viewModel.state.value.filtered)

        repository.list.value = ServerList(loading = true, error = "offline")
        assertEquals(true, viewModel.state.value.loading)
        assertEquals("offline", viewModel.state.value.error)
    }

    @Test fun searchFiltersByCountryNameOrCode() = runTest {
        val viewModel = viewModel()
        viewModel.state.launchIn(backgroundScope + UnconfinedTestDispatcher(testScheduler))
        viewModel.onEvent(ServersUiEvent.Search("kor"))
        assertEquals(listOf(korea), viewModel.state.value.filtered)
        viewModel.onEvent(ServersUiEvent.Search("jp"))
        assertEquals(listOf(japan), viewModel.state.value.filtered)
    }

    @Test fun selectAndRefresh() {
        val viewModel = viewModel()
        viewModel.onEvent(ServersUiEvent.Select(korea))
        viewModel.onEvent(ServersUiEvent.Refresh)
        assertEquals(korea, selected.selected.value)
        assertEquals(1, repository.refreshes)
    }
}
