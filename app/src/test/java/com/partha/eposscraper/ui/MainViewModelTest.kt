//package com.partha.eposscraper.ui
//
//import com.partha.eposscraper.model.SrcItem
//import com.partha.eposscraper.repo.Repository
//import kotlinx.coroutines.ExperimentalCoroutinesApi
//import kotlinx.coroutines.test.runTest
//import org.junit.Assert.assertTrue
//import org.junit.Test
//
//@OptIn(ExperimentalCoroutinesApi::class)
//class MainViewModelTest {
//
//    // Fake repository for unit testing
//    class FakeRepo(private val items: List<SrcItem>) : Repository() {
//        // override fetch function by adding a new function signature; easier to test by composition
//    }
//
//    @Test
//    fun viewModel_loads_data() = runTest {
//        // Instead of subclassing Repository (complicated), we can create a simple ViewModel with a custom repo
//        val testRepo = object : Repository() {
//            override suspend fun fetchSrcList(
//                distCode: String,
//                fpsId: String,
//                month: String,
//                year: String,
//                maxRetries: Int
//            ): List<SrcItem> {
//                return listOf(SrcItem("A"), SrcItem("B"))
//            }
//        }
//
//        val vm = MainViewModel(testRepo)
//        vm.load()
//        // wait a bit (runTest will schedule)
//        kotlinx.coroutines.test.advanceUntilIdle()
//
//        val state = vm.uiState.value
//        assertTrue(state is UiState.Success)
//        val items = (state as UiState.Success).items
//        assertTrue(items.size == 2)
//    }
//}
