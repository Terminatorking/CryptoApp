package ghazimoradi.soheil.cryptoapp.utils

import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.ImageView
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle.State.CREATED
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.request.CachePolicy
import com.google.android.material.snackbar.Snackbar
import ghazimoradi.soheil.cryptoapp.R.color.goldenrod
import ghazimoradi.soheil.cryptoapp.R.color.goldenrodAlpha
import ghazimoradi.soheil.cryptoapp.R.color.turquoise
import ghazimoradi.soheil.cryptoapp.R.color.turquoiseAlpha
import ghazimoradi.soheil.cryptoapp.R.drawable.placeholder
import kotlinx.coroutines.launch
import java.text.DecimalFormat

fun View.showSnackBar(message: String, duration: Int = Snackbar.LENGTH_SHORT) {
    Snackbar.make(this, message, duration).show()
}

fun ImageView.loadImage(url: String) {
    this.load(url) {
        crossfade(true)
        crossfade(500)
        diskCachePolicy(CachePolicy.ENABLED)
        error(placeholder)
    }
}

fun RecyclerView.setupRecyclerview(
    myLayoutManager: RecyclerView.LayoutManager,
    myAdapter: RecyclerView.Adapter<*>
) {
    this.apply {
        layoutManager = myLayoutManager
        setHasFixedSize(true)
        adapter = myAdapter
    }
}

fun View.isVisible(
    isShownLoading: Boolean,
    container: View
) {
    if (isShownLoading) {
        this.isVisible = true
        container.isVisible = false
    } else {
        this.isVisible = false
        container.isVisible = true
    }
}

fun openBrowser(
    context: Context,
    link: String,
) {
    val intent = Intent(Intent.ACTION_VIEW, link.toUri())
    ContextCompat.startActivity(context, intent, null)
}

fun Int.moneySeparating(): String {
    return DecimalFormat("#,###.##").format(this)
}

fun List<Double?>?.doublePairs(): List<Pair<String, Float>> {
    return this?.filterNotNull()?.map {
        val s = it.toString()
        val f = it.toFloat()
        Pair(s, f)
    } ?: emptyList()
}

fun Double.showTwoDecimal(): String {
    return DecimalFormat("##.##").format(this)
}

fun Context.getColorResource(@ColorRes color: Int) = ContextCompat.getColor(this, color)

fun Fragment.doWorkOnLifecycle(
    work: suspend () -> Unit
) = this.viewLifecycleOwner.lifecycleScope.launch {
    repeatOnLifecycle(CREATED) {
        work.invoke()
    }
}

fun Context.chartColorLine(percent: Double): Int =
    if (percent < 0) getColorResource(goldenrod)
    else getColorResource(turquoise)

fun Context.chartColorAlpha(percent: Double): Int =
    if (percent < 0) getColorResource(goldenrodAlpha)
    else getColorResource(turquoiseAlpha)