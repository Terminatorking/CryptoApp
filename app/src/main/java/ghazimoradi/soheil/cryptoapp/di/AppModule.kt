package ghazimoradi.soheil.cryptoapp.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ghazimoradi.soheil.cryptoapp.utils.network.CheckInternetConnection
import io.github.inflationx.calligraphy3.CalligraphyConfig
import io.github.inflationx.calligraphy3.CalligraphyInterceptor
import io.github.inflationx.viewpump.ViewPump
import javax.inject.Singleton

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ViewPumpEntryPoint {
    fun viewPump(): ViewPump
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideViewPump(): ViewPump {
        return ViewPump.builder()
            .addInterceptor(
                CalligraphyInterceptor(
                    CalligraphyConfig.Builder()
                        .setDefaultFontPath("fonts/atlas_regular.ttf")
                        .build()
                )
            ).build()
    }

    @Provides
    @Singleton
    fun provideCheckInternetHelper(
        @ApplicationContext context: Context
    ): CheckInternetConnection = CheckInternetConnection(context)

}