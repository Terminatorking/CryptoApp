package ghazimoradi.soheil.cryptoapp.data.repositories

import ghazimoradi.soheil.cryptoapp.data.models.main.ResponseCoinsList
import ghazimoradi.soheil.cryptoapp.data.models.main.ResponseCoinsMarket
import ghazimoradi.soheil.cryptoapp.data.models.main.ResponseSupportedCurrencies
import ghazimoradi.soheil.cryptoapp.data.network.ApiServices
import ghazimoradi.soheil.cryptoapp.utils.PER_PAGE
import ghazimoradi.soheil.cryptoapp.utils.USD
import retrofit2.Response
import javax.inject.Inject

class MainRepository @Inject constructor(private val api: ApiServices) {

    suspend fun getCoinsList(): Response<ResponseCoinsList> = api.getCoinsList()

    suspend fun getSupportedCurrencies(): Response<ResponseSupportedCurrencies> =
        api.getSupportedCurrencies()

    suspend fun getCoinPrice(
        ids: String,
        currency: String
    ): Response<Map<String, Map<String, Double>>> = api.getCoinPrice(ids, currency)

    suspend fun getCoinsMarkets(): Response<ResponseCoinsMarket> =
        api.getCoinsMarkets(USD, PER_PAGE, true)

}