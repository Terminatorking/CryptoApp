package ghazimoradi.soheil.cryptoapp.utils.network

import ghazimoradi.soheil.cryptoapp.data.models.error.ResponseError429
import ghazimoradi.soheil.cryptoapp.data.models.error.ResponseErrors
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState
import com.google.gson.Gson
import retrofit2.Response

open class ErrorResponse<T>(private val response: Response<T>) {

    open fun generateResponse(): BaseState {
        return when (response.code()) {
            404 -> {
                var errorMessage = ""
                val errorBody = response.errorBody()
                if (errorBody != null) {
                    val errorResponse = Gson().fromJson(
                        errorBody.charStream(),
                        ResponseErrors::class.java
                    )
                    errorMessage = errorResponse.error.toString()
                }
                BaseState.Error(errorMessage)
            }

            429 -> {
                var errorMessage = ""
                val errorBody = response.errorBody()
                if (errorBody != null) {
                    val errorResponse = Gson().fromJson(
                        errorBody.charStream(),
                        ResponseError429::class.java
                    )
                    errorMessage = errorResponse.status?.errorMessage.toString()
                }
                BaseState.Error(errorMessage)
            }

            500 -> BaseState.Error("Try again!")
            else -> BaseState.Error(response.message())
        }
    }
}