package ghazimoradi.soheil.cryptoapp.data.repositories

import ghazimoradi.soheil.cryptoapp.data.models.detail.ResponseDetail
import ghazimoradi.soheil.cryptoapp.data.network.ApiServices
import retrofit2.Response
import javax.inject.Inject

class DetailRepository @Inject constructor(private val api: ApiServices) {

    suspend fun getCoinDetail(id: String): Response<ResponseDetail> =
        api.getCoinDetail(id, true)

}