package ghazimoradi.soheil.cryptoapp.ui.fragments.main

sealed class MainIntent {
    object CallCoinsList : MainIntent()
    object CallSupportedCurrencies : MainIntent()
    object CallCoinsMarkets : MainIntent()
    data class CallCoinPrice(val id: String, val currency: String) : MainIntent()
    data class NavigateToDetailMain(val id: String) : MainIntent()
}