package nil.eval.risk.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import nil.eval.risk.AppError
import nil.eval.risk.domain.interfaces.LinkRepository
import nil.eval.risk.domain.model.LinkCodeFormat

sealed interface LinkUiState {
    object Idle : LinkUiState
    object Loading : LinkUiState
    object Linked : LinkUiState
    data class Error(val message: String) : LinkUiState
}

@HiltViewModel
class LinkViewModel @Inject constructor(
    private val linkRepository: LinkRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LinkUiState>(LinkUiState.Idle)
    val uiState: StateFlow<LinkUiState> = _uiState.asStateFlow()

    private val _code = MutableStateFlow<String?>(null)
    val code: StateFlow<String?> = _code.asStateFlow()

    private var seniorJob: Job? = null
    private var lastScanned: Pair<String, Long>? = null

    fun resetUiState() {
        _uiState.value = LinkUiState.Idle
    }

    fun startSeniorLink() {
        if (seniorJob?.isActive == true) return

        seniorJob = viewModelScope.launch {
            var errorReported = false
            while (true) {
                val created = linkRepository.createLinkCode()
                if (created == null) {
                    _code.value = null
                    if (!errorReported) {
                        errorReported = true
                        _uiState.value = LinkUiState.Error(AppError.Link.CodeGenerationFailed.message)
                    }
                    delay(RETRY_DELAY_MS)
                    continue
                }

                _code.value = created.code
                val remaining = created.expiresAt - System.currentTimeMillis() - EXPIRY_MARGIN_MS
                val claimed = try {
                    withTimeoutOrNull(remaining.coerceAtLeast(0L)) {
                        linkRepository.observeClaimed(created.code).first { it }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    delay(RETRY_DELAY_MS)
                    null
                }

                linkRepository.deleteLinkCode(created.code)
                if (claimed == true) {
                    _code.value = null
                    _uiState.value = LinkUiState.Linked
                    return@launch
                }
            }
        }
    }

    fun onQrScanned(raw: String) {
        val now = System.currentTimeMillis()
        val last = lastScanned
        if (last != null && last.first == raw && now - last.second < SCAN_COOLDOWN_MS) return
        lastScanned = raw to now

        val code = LinkCodeFormat.parse(raw)
        if (code == null) {
            if (_uiState.value !is LinkUiState.Loading) {
                _uiState.value = LinkUiState.Error(AppError.Link.InvalidCode.message)
            }
            return
        }
        linkWithCode(code)
    }

    fun linkWithCode(code: String) {
        if (_uiState.value is LinkUiState.Loading || _uiState.value is LinkUiState.Linked) return
        val parsed = LinkCodeFormat.parse(code)
        if (parsed == null) {
            _uiState.value = LinkUiState.Error(AppError.Link.InvalidCode.message)
            return
        }

        viewModelScope.launch {
            _uiState.value = LinkUiState.Loading

            val result = linkRepository.linkWithCode(parsed)

            _uiState.value = if (result == AppError.Ok) {
                LinkUiState.Linked
            } else {
                LinkUiState.Error(result.message)
            }
        }
    }

    override fun onCleared() {
        _code.value?.let(linkRepository::deleteLinkCode)
        super.onCleared()
    }

    companion object {
        private const val RETRY_DELAY_MS = 5_000L
        private const val EXPIRY_MARGIN_MS = 10_000L
        private const val SCAN_COOLDOWN_MS = 3_000L
    }
}
