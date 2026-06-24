package ghazimoradi.soheil.cryptoapp.utils.network

import android.net.ConnectivityManager
import android.net.ConnectivityManager.NetworkCallback
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkCapabilities.TRANSPORT_CELLULAR
import android.net.NetworkCapabilities.TRANSPORT_WIFI
import android.net.NetworkRequest
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

class NetworkChecker @Inject constructor(
    private val manager: ConnectivityManager,
    private val request: NetworkRequest,
) : NetworkCallback() {
    private val isNetworkAvailable = MutableStateFlow(false)
    private var capabilities: NetworkCapabilities? = null

    fun checkNetwork(): MutableStateFlow<Boolean> {

        manager.registerNetworkCallback(request, this)

        val activeNetwork = manager.activeNetwork

        if (activeNetwork == null) {
            isNetworkAvailable.value = false
            return isNetworkAvailable
        }

        capabilities = manager.getNetworkCapabilities(activeNetwork)

        if (capabilities == null) {
            isNetworkAvailable.value = false
            return isNetworkAvailable
        }

        isNetworkAvailable.value = when {
            capabilities!!.hasTransport(TRANSPORT_WIFI) -> true
            capabilities!!.hasTransport(TRANSPORT_CELLULAR) -> true
            else -> false
        }

        return isNetworkAvailable
    }

    override fun onAvailable(network: Network) {
        isNetworkAvailable.value = true
    }

    override fun onLost(network: Network) {
        isNetworkAvailable.value = false
    }
}