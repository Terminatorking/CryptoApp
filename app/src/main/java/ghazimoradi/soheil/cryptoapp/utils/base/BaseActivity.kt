package ghazimoradi.soheil.cryptoapp.utils.base

import android.content.Context
import android.os.Bundle
import android.os.PersistableBundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors
import ghazimoradi.soheil.cryptoapp.R.id.navHost
import ghazimoradi.soheil.cryptoapp.di.ViewPumpEntryPoint
import io.github.inflationx.viewpump.ViewPumpContextWrapper

@AndroidEntryPoint
open class BaseActivity : AppCompatActivity() {

    private lateinit var navHostFragment: NavHostFragment

    override fun attachBaseContext(newBase: Context) {
        val viewPump = EntryPointAccessors.fromApplication(
            newBase.applicationContext,
            ViewPumpEntryPoint::class.java
        ).viewPump()
        super.attachBaseContext(ViewPumpContextWrapper.wrap(newBase, viewPump))
    }

    override fun onCreate(savedInstanceState: Bundle?, persistentState: PersistableBundle?) {
        super.onCreate(savedInstanceState, persistentState)
        navHostFragment = supportFragmentManager.findFragmentById(navHost) as NavHostFragment
    }

    override fun onNavigateUp(): Boolean {
        return navHostFragment.navController.navigateUp() || super.onNavigateUp()
    }
}