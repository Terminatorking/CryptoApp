package ghazimoradi.soheil.cryptoapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ghazimoradi.soheil.cryptoapp.data.repositories.DetailRepository
import ghazimoradi.soheil.cryptoapp.ui.fragments.detail.DetailIntent
import ghazimoradi.soheil.cryptoapp.ui.fragments.detail.DetailIntent.CallCoinDetail
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState.Idle
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState.Detail.LoadCoinDetail
import ghazimoradi.soheil.cryptoapp.utils.network.ErrorResponse
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val repository: DetailRepository
) : ViewModel() {
    val intentChannel = Channel<DetailIntent>()

    private val _state = MutableStateFlow<BaseState>(Idle)
    val state: StateFlow<BaseState> get() = _state

    init {
        handleIntents()
    }

    private fun handleIntents() = viewModelScope.launch {
        intentChannel.consumeAsFlow().collect { intent ->
            if (intent is CallCoinDetail) {
                fetchingCoinDetail(intent.id)
            }
        }
    }

    private fun fetchingCoinDetail(id: String) = viewModelScope.launch {
        _state.emit(BaseState.Loading)
        val response = repository.getCoinDetail(id)
        if (response.isSuccessful) {
            response.body()?.let {
                LoadCoinDetail(it)
            }?.let {
                _state.emit(it)
            }
        } else {
            val error = ErrorResponse(response).generateResponse()
            _state.emit(error)
        }
    }
}