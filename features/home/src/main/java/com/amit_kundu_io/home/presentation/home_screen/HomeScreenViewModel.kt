/**
 * HomeScreenViewModel.kt
 *
 * Author      : Amit Kundu
 * Created On  : 27/06/2026
 *
 * Description :
 * Part of the project codebase. This file contributes to the overall
 * functionality and follows standard coding practices and architecture.
 *
 * Notes :
 * Ensure changes are consistent with project guidelines and maintain
 * code readability and quality.
 */

package com.amit_kundu_io.home.presentation.home_screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amit_kundu_io.corenetwork.NetworkResult
import com.amit_kundu_io.home.domain.repo.CourseRepo
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class HomeScreenViewModel(
    private val repo: CourseRepo
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(HomeScreenState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                /** Load initial data here **/
                getData()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = HomeScreenState()
        )

    private val searchQuery = MutableStateFlow("")

    init {
        viewModelScope.launch {
            searchQuery
                .debounce(300)
                .distinctUntilChanged()
                .collect(::search)
        }
    }

    fun onAction(action: HomeScreenAction) {
        when (action) {
            HomeScreenAction.OnDataLoad -> {
                getData()
            }

            is HomeScreenAction.SearchCourse -> {
                _state.update { it.copy(searchQuery = action.query) }
                searchQuery.value =action.query            }
        }
    }

    private fun getData() {
        viewModelScope.launch {
            repo.getCategory().collect { res ->

                Log.d("CHECK_LOADING_DATA", "getData: $res")
                when (res) {
                    is NetworkResult.Error -> {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = res.message
                            )
                        }

                    }

                    NetworkResult.Loading -> {


                        _state.update {
                            it.copy(
                                isLoading = true,
                            )
                        }
                    }

                    is NetworkResult.Success -> {

                        val popularCourses = res.data
                            .flatMap { it.courses }
                            .sortedByDescending { it.studentsEnrolled }
                            .take(5)

                        val courses = res.data
                            .flatMap { it.courses }

                        _state.update {
                            it.copy(
                                isLoading = false,
                                categoryList = res.data,
                                popularCoursesList = popularCourses,
                                allCourses = courses
                            )
                        }
                    }
                }
            }
        }
    }

    private fun search(query: String) {
        val filtered = if (query.isBlank()) {
            state.value.allCourses
        } else {
            state.value.allCourses.filter { course ->
                course.title.contains(query, true) ||
                        course.subtitle.contains(query, true) ||
                        course.tags.any { it.contains(query, true) } ||
                        course.instructor.name.contains(query, true)
            }
        }

        _state.update {
            it.copy(filteredCourses = filtered)
        }
    }

}