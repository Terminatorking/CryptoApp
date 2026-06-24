package ghazimoradi.soheil.cryptoapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ghazimoradi.soheil.cryptoapp.data.repositories.MainRepository
import ghazimoradi.soheil.cryptoapp.ui.fragments.main.MainIntent
import ghazimoradi.soheil.cryptoapp.ui.fragments.main.MainIntent.*
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState.*
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState.Main.*
import ghazimoradi.soheil.cryptoapp.utils.network.ErrorResponse
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: MainRepository
) : ViewModel() {
    private val intentChannel = Channel<MainIntent>()

    private val _state = MutableStateFlow<BaseState>(Idle)
    val state: StateFlow<BaseState> get() = _state

    init {
        handleIntents()
    }

    fun sendIntent(intent: MainIntent) = viewModelScope.launch {
        intentChannel.send(intent)
    }

    private fun handleIntents() = viewModelScope.launch {
        intentChannel.consumeAsFlow().collect { intent ->
            when (intent) {
                is CallCoinsList -> fetchingCoinsList()
                is CallSupportedCurrencies -> fetchingSupportedCurrencies()
                is CallCoinPrice -> fetchingCoinPrice(intent.id, intent.currency)
                is CallCoinsMarkets -> fetchingCoinsMarkets()
                is NavigateToDetailMain -> navigateToDetail(intent.id)
            }
        }
    }

    private fun fetchingCoinsList() = viewModelScope.launch {
        try {
            val response = repository.getCoinsList()
            if (response.isSuccessful) {
                response.body()?.let {
                    LoadCoinsList(it)
                }?.let {
                    _state.emit(it)
                }
            } else {
                val error = ErrorResponse(response).generateResponse()
                _state.emit(error)
            }
        } catch (e: Exception) {
            _state.emit(Error(e.message))
        }
    }

    private fun fetchingSupportedCurrencies() = viewModelScope.launch {
        try {
            val response = repository.getSupportedCurrencies()
            if (response.isSuccessful) {
                response.body()?.let {
                    LoadSupportedCurrencies(it)
                }?.let {
                    _state.emit(it)
                }
            } else {
                val error = ErrorResponse(response).generateResponse()
                _state.emit(error)
            }
        } catch (e: Exception) {
            _state.emit(Error(e.message))
        }
    }

    private fun fetchingCoinPrice(id: String, currency: String) = viewModelScope.launch {
        _state.emit(LoadingCoinPrice)
        try {
            val response = repository.getCoinPrice(id, currency)
            if (response.isSuccessful) {
                val responseData = response.body()
                responseData?.let {
                    val coinInfo = it[id]?.get(currency)
                    coinInfo?.let { info ->
                        LoadCoinPrice(info)
                    }?.let { price ->
                        _state.emit(price)
                    }
                }
            } else {
                val error = ErrorResponse(response).generateResponse()
                _state.emit(error)
            }
        } catch (e: Exception) {
            _state.emit(Error(e.message))
        }
    }

    private fun fetchingCoinsMarkets() = viewModelScope.launch {
        _state.emit(Loading)
        try {
            val response = repository.getCoinsMarkets()
            if (response.isSuccessful) {
                response.body()?.let {
                    LoadCoinsMarkets(it)
                }?.let {
                    _state.emit(it)
                }
            } else {
                val error = ErrorResponse(response).generateResponse()
                _state.emit(error)
            }
        } catch (e: Exception) {
            _state.emit(Error(e.message))
        }
    }

    private fun navigateToDetail(id: String) = viewModelScope.launch {
        _state.emit(NavigateToDetail(id))
    }
}