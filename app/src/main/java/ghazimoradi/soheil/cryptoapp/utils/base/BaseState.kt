package ghazimoradi.soheil.cryptoapp.utils.base

import ghazimoradi.soheil.cryptoapp.data.models.detail.ResponseDetail
import ghazimoradi.soheil.cryptoapp.data.models.main.ResponseCoinsList
import ghazimoradi.soheil.cryptoapp.data.models.main.ResponseCoinsMarket
import ghazimoradi.soheil.cryptoapp.data.models.main.ResponseSupportedCurrencies

sealed class BaseState(val error: String? = null) {
    object Idle : BaseState()
    object Loading : BaseState()
    class Error(error: String?) : BaseState(error)

    sealed class Main : BaseState() {
        data class LoadCoinsList(val coinsList: ResponseCoinsList) : Main()
        data class LoadSupportedCurrencies(val supportedList: ResponseSupportedCurrencies) : Main()
        data class LoadCoinPrice(val price: Double) : Main()
        data class LoadCoinsMarkets(val coinsMarkets: ResponseCoinsMarket) : Main()
        data class NavigateToDetail(val id: String) : Main()
        object LoadingCoinPrice : Main()
    }

    sealed class Detail : BaseState() {
        data class LoadCoinDetail(val detail: ResponseDetail) : Detail()
    }
}