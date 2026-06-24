package ghazimoradi.soheil.cryptoapp.ui.adapters

import android.graphics.Color.TRANSPARENT
import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil.calculateDiff
import androidx.recyclerview.widget.RecyclerView.Adapter
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import androidx.core.view.isVisible
import ghazimoradi.soheil.cryptoapp.R.color.goldenrod
import ghazimoradi.soheil.cryptoapp.R.color.goldenrodAlpha
import ghazimoradi.soheil.cryptoapp.R.color.turquoise
import ghazimoradi.soheil.cryptoapp.R.color.turquoiseAlpha
import ghazimoradi.soheil.cryptoapp.R.drawable.round_arrow_drop_down_24
import ghazimoradi.soheil.cryptoapp.R.drawable.round_arrow_drop_up_24
import ghazimoradi.soheil.cryptoapp.data.models.main.ResponseCoinsMarket.ResponseCoinsMarketItem
import ghazimoradi.soheil.cryptoapp.databinding.ItemCoinsMarketBinding
import ghazimoradi.soheil.cryptoapp.utils.base.BaseDiffUtils
import ghazimoradi.soheil.cryptoapp.utils.doublePairs
import ghazimoradi.soheil.cryptoapp.utils.getColorResource
import ghazimoradi.soheil.cryptoapp.utils.loadImage
import ghazimoradi.soheil.cryptoapp.utils.moneySeparating

class CoinsAdapter(private val context: Context) : Adapter<CoinsAdapter.CoinsViewModel>() {

    private var items: List<ResponseCoinsMarketItem> = emptyList()

    private var onItemClickListener: ((ResponseCoinsMarketItem) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CoinsViewModel {
        val binding = ItemCoinsMarketBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return CoinsViewModel(binding)
    }

    override fun onBindViewHolder(holder: CoinsViewModel, position: Int) {
        val model = items[position]
        holder.bindData(model)
    }

    override fun getItemCount(): Int = items.size

    override fun getItemViewType(position: Int) = position

    override fun getItemId(position: Int) = position.toLong()

    inner class CoinsViewModel(private val binding: ItemCoinsMarketBinding) : ViewHolder(binding.root) {
        @SuppressLint("SetTextI18n")
        fun bindData(model: ResponseCoinsMarketItem) {
            binding.apply {
                symbolTxt.text = model.symbol
                nameTxt.text = model.name
                priceTxt.text = "$${model.currentPrice?.toInt()?.moneySeparating()}"

                model.image?.let { iconImg.loadImage(it) }

                coinChart.apply {
                    model.priceChangePercentage24h?.let {
                        gradientFillColors = intArrayOf(chartColorAlpha(it), TRANSPARENT)
                        lineColor = chartColorLine(it)
                    }
                    animation.duration = 800
                    val charData = model.sparklineIn7d?.price?.dropLast(100).doublePairs()
                    if (charData.isNotEmpty()) {
                        isVisible = true
                        animate(charData)
                    } else {
                        isVisible = false
                    }
                }

                changeTxt.apply {
                    model.priceChangePercentage24h?.let {
                        setCompoundDrawablesWithIntrinsicBounds(changeIcon(it), 0, 0, 0)
                        compoundDrawables[0].setTint(chartColorLine(it))
                        text = "$$it"
                        setTextColor(chartColorLine(it))
                    }
                }

                root.setOnClickListener {
                    onItemClickListener?.invoke(model)
                }
            }
        }
    }

    fun setData(data: List<ResponseCoinsMarketItem>) {
        val baseDiffUtils = BaseDiffUtils(items, data)
        val result = calculateDiff(baseDiffUtils)
        items = data
        result.dispatchUpdatesTo(this)
    }

    fun setOnItemClickListener(listener: (ResponseCoinsMarketItem) -> Unit) {
        onItemClickListener = listener
    }

    private fun chartColorLine(percent: Double): Int =
        if (percent < 0) context.getColorResource(goldenrod)
        else context.getColorResource(turquoise)

    private fun chartColorAlpha(percent: Double): Int =
        if (percent < 0) context.getColorResource(goldenrodAlpha)
        else context.getColorResource(turquoiseAlpha)

    private fun changeIcon(percent: Double): Int =
        if (percent < 0) round_arrow_drop_down_24
        else round_arrow_drop_up_24
}