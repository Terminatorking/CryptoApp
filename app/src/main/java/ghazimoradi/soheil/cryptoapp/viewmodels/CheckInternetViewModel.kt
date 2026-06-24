package ghazimoradi.soheil.cryptoapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ghazimoradi.soheil.cryptoapp.utils.network.CheckInternetConnection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckInternetViewModel @Inject constructor(
    private val checkInternet: CheckInternetConnection,
) : ViewModel() {

    private val _isNetworkAvailable = MutableStateFlow(checkInternet.isCurrentlyConnected())
    val isNetworkAvailable = _isNetworkAvailable.asStateFlow()

    init {
        checkConnection()
    }

    private fun checkConnection() {
        viewModelScope.launch {
            checkInternet.observeConnection().collect { isConnected ->
                _isNetworkAvailable.value = isConnected
            }
        }
    }
}