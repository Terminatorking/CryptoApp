package ghazimoradi.soheil.cryptoapp.data.models.error

import com.google.gson.annotations.SerializedName

data class ResponseErrors(
    @SerializedName("error")
    val error: String?
)