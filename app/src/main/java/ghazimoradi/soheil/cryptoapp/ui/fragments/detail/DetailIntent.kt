package ghazimoradi.soheil.cryptoapp.ui.fragments.detail

sealed class DetailIntent {
    data class CallCoinDetail(val id: String) : DetailIntent()
}