package ghazimoradi.soheil.cryptoapp.utils.base

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors
import ghazimoradi.soheil.cryptoapp.di.ViewPumpEntryPoint
import io.github.inflationx.viewpump.ViewPumpContextWrapper

@AndroidEntryPoint
open class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        val viewPump = EntryPointAccessors.fromApplication(
            newBase.applicationContext,
            ViewPumpEntryPoint::class.java
        ).viewPump()
        super.attachBaseContext(ViewPumpContextWrapper.wrap(newBase, viewPump))
    }
}