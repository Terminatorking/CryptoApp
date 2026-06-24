package ghazimoradi.soheil.cryptoapp.ui.fragments.detail

import android.annotation.SuppressLint
import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.core.text.HtmlCompat.FROM_HTML_MODE_COMPACT
import androidx.core.text.HtmlCompat.fromHtml
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import dagger.hilt.android.AndroidEntryPoint
import ghazimoradi.soheil.cryptoapp.R.string.category
import ghazimoradi.soheil.cryptoapp.R.string.genesisDate
import ghazimoradi.soheil.cryptoapp.data.models.detail.ResponseDetail
import ghazimoradi.soheil.cryptoapp.databinding.FragmentDetailBinding
import ghazimoradi.soheil.cryptoapp.ui.fragments.detail.DetailIntent.CallCoinDetail
import ghazimoradi.soheil.cryptoapp.utils.base.BaseFragment
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState.Detail.LoadCoinDetail
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState.Error
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState.Idle
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState.Loading
import ghazimoradi.soheil.cryptoapp.utils.chartColorAlpha
import ghazimoradi.soheil.cryptoapp.utils.chartColorLine
import ghazimoradi.soheil.cryptoapp.utils.doWorkOnLifecycle
import ghazimoradi.soheil.cryptoapp.utils.doublePairs
import ghazimoradi.soheil.cryptoapp.utils.isVisible
import ghazimoradi.soheil.cryptoapp.utils.loadImage
import ghazimoradi.soheil.cryptoapp.utils.moneySeparating
import ghazimoradi.soheil.cryptoapp.utils.openBrowser
import ghazimoradi.soheil.cryptoapp.utils.showSnackBar
import ghazimoradi.soheil.cryptoapp.utils.showTwoDecimal
import ghazimoradi.soheil.cryptoapp.viewmodels.DetailViewModel

@AndroidEntryPoint
class DetailFragment : BaseFragment<FragmentDetailBinding>() {
    override val bindingInflater: (inflater: LayoutInflater) -> FragmentDetailBinding
        get() = FragmentDetailBinding::inflate

    private val detailViewModel: DetailViewModel by viewModels()
    private val args: DetailFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backImg.setOnClickListener {
            findNavController().popBackStack()
        }

        args.id.let {
            if (it.isNotEmpty()) {
                doWorkOnLifecycle {
                    if (isNetworkAvailable) {
                        detailViewModel.sendIntent(CallCoinDetail(it))
                    }
                }
            }
        }

        handleUi()
    }

    private fun handleUi() {
        binding.apply {
            doWorkOnLifecycle {
                detailViewModel.state.collect { state ->
                    when (state) {
                        is Idle -> {}
                        is Loading -> loading.isVisible = true
                        is Error -> {
                            loading.isVisible(false, container)
                            state.error?.let {
                                root.showSnackBar(it)
                            }
                        }

                        is LoadCoinDetail -> initDetailViews(state.detail)
                        else -> {}
                    }
                }
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private fun initDetailViews(detail: ResponseDetail) {
        binding.apply {
            loading.isVisible(false, container)

            nameTxt.text = "${detail.name} (${detail.symbol})"
            GenesisDate.text = "${getString(genesisDate)} : ${detail.genesisDate}"
            detail.categories?.let { categoryDate.text = "${getString(category)} : ${it[0]}" }

            detail.description?.en?.let {
                val descFormatter = fromHtml(it, FROM_HTML_MODE_COMPACT)
                descText.text = descFormatter
            }

            detail.marketData?.let { market ->

                market.currentPrice?.let {
                    priceTxt.text = "$${it.usd?.toInt()?.moneySeparating()}"
                }

                market.high24h?.let {
                    highPriceTxt.text = "$${it.usd?.toInt()?.moneySeparating()}"
                }

                market.low24h?.let {
                    lowPriceTxt.text = "$${it.usd?.toInt()?.moneySeparating()}"
                }

                market.priceChangePercentage24h?.let {
                    price1Day.text = "${it.showTwoDecimal()}%"
                }

                market.priceChangePercentage7d?.let {
                    price7Day.text = "${it.showTwoDecimal()}%"
                }

                market.priceChangePercentage14d?.let {
                    price14Day.text = "${it.showTwoDecimal()}%"
                }

                market.priceChangePercentage30d?.let {
                    price30Day.text = "${it.showTwoDecimal()}%"
                }

                market.priceChangePercentage60d?.let {
                    price60Day.text = "${it.showTwoDecimal()}%"
                }

                market.priceChangePercentage200d?.let {
                    price200Day.text = "${it.showTwoDecimal()}%"
                }

                market.priceChangePercentage1y?.let {
                    price1Year.text = "${it.showTwoDecimal()}%"
                }
            }

            detail.links?.let { links ->
                if (links.homepage != null) {
                    links.homepage[0]?.let { link ->
                        homePageTxt.apply {
                            text = link
                            setOnClickListener { openBrowser(requireContext(), link) }
                        }
                    }
                } else {
                    homePageLay.isVisible = false
                }

                if (links.officialForumUrl != null) {
                    links.officialForumUrl[0]?.let { link ->
                        officialFormTxt.apply {
                            text = link
                            setOnClickListener { openBrowser(requireContext(), link) }
                        }
                    }
                } else {
                    officialFormLay.isVisible = false
                }

                if (links.reposUrl != null) {
                    links.reposUrl.github?.let { github ->
                        github[0]?.let { link ->
                            githubTxt.apply {
                                text = link
                                setOnClickListener { openBrowser(requireContext(), link) }
                            }
                        }
                    }
                } else {
                    githubLay.isVisible = false
                }
            }

            detail.image?.small?.let {
                iconImg.loadImage(it)
            }

            detail.marketData?.let { market ->
                coinChartBig.apply {
                    gradientFillColors =
                        intArrayOf(
                            requireContext().chartColorAlpha(market.priceChangePercentage24h!!),
                            TRANSPARENT
                        )
                    lineColor = requireContext().chartColorLine(market.priceChangePercentage24h)
                    animation.duration = 800
                    val chartData = market.sparkline7d?.price?.dropLast(100).doublePairs()
                    animate(chartData)
                }
            }
        }
    }

}