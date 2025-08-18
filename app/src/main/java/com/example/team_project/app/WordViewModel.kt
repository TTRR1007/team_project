package com.example.team_project.app

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.team_project.R
import com.example.team_project.domain.SearchItem
import com.example.team_project.domain.WordDetail
import com.example.team_project.domain.WordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val result: List<SearchItem> = emptyList(),
    val error: String? = null,
    val detail: WordDetail? = null,
    val detailLoading: Boolean = false
)

@HiltViewModel
class WordViewModel @Inject constructor(
    private val repo: WordRepository,
    @ApplicationContext private val appContext: Context
) : ViewModel() {

    private val errorMessage by lazy { appContext.getString(R.string.error_message) }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val queryFlow = MutableStateFlow("")

    init {
        observeQueryInternal()
    }

    fun observeQuery(q: String) {
        queryFlow.value = q
        _state.update { it.copy(query = q) }
    }

    @OptIn(FlowPreview::class)
    private fun observeQueryInternal() {
        viewModelScope.launch {
            queryFlow
                .debounce(350)
                .map { it.trim() }
                .distinctUntilChanged()
                .onEach { q ->
                    if (q.isBlank()) {
                        _state.update { it.copy(result = emptyList(), isLoading = false, error = null) }
                    }
                }
                .filter { it.isNotBlank() }
                .onEach { _state.update { s -> s.copy(isLoading = true, error = null) } }
                .flatMapLatest { q -> flow { emit(repo.search(q)) } }
                .collect { result ->
                    result.fold(
                        onSuccess = { list ->
                            _state.update { it.copy(isLoading = false, result = list, error = null) }
                        },
                        onFailure = { e ->
                            _state.update { it.copy(isLoading = false, error = e.message ?: errorMessage) }
                        }
                    )
                }
        }
    }

    fun clearDetail() {
        _state.update { it.copy(detail = null) }
    }

    fun loadDetail(targetCode: String) = viewModelScope.launch {
            _state.update { it.copy(detailLoading = true) }
            val res = repo.viewByTargetCode(targetCode)
            res.fold(
                onSuccess = { d ->
                    if (d == null) {
                        _state.update {
                            it.copy(
                                detailLoading = false,
                                detail = d,
                                error = errorMessage) }
                    } else {
                        _state.update {
                            it.copy(
                                detailLoading = false,
                                detail = d,
                                error = null) }
                    }
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            detailLoading = false,
                            error = e.message ?: errorMessage
                        )
                    }
                }
            )
        }
}