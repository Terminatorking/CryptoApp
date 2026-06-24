package ghazimoradi.soheil.cryptoapp.di

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities.*
import android.net.NetworkRequest
import android.os.Build
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CheckConnection {

    @Provides
    @Singleton
    fun provideConnectivityManager(@ApplicationContext context: Context): ConnectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    @Provides
    @Singleton
    fun provideNetworkRequest(): NetworkRequest {
        val builder = NetworkRequest.Builder()
        builder.addCapability(NET_CAPABILITY_INTERNET)
        builder.addTransportType(TRANSPORT_WIFI)
        builder.addTransportType(TRANSPORT_CELLULAR)
        //Android M
        builder.addCapability(NET_CAPABILITY_VALIDATED)
        //Android P
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
            builder.addCapability(NET_CAPABILITY_FOREGROUND)

        return builder.build()
    }
}