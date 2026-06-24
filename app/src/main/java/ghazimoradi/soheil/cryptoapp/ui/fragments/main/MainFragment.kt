package ghazimoradi.soheil.cryptoapp.ui.fragments.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import ghazimoradi.soheil.cryptoapp.R.layout.dropdown_menu_popup_item
import ghazimoradi.soheil.cryptoapp.data.models.main.ResponseCoinsList
import ghazimoradi.soheil.cryptoapp.data.models.main.ResponseCoinsMarket
import ghazimoradi.soheil.cryptoapp.data.models.main.ResponseSupportedCurrencies
import ghazimoradi.soheil.cryptoapp.databinding.FragmentMainBinding
import ghazimoradi.soheil.cryptoapp.ui.adapters.CoinsAdapter
import ghazimoradi.soheil.cryptoapp.ui.fragments.main.MainIntent.*
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState.*
import ghazimoradi.soheil.cryptoapp.utils.base.BaseState.Main.*
import ghazimoradi.soheil.cryptoapp.utils.base.BaseFragment
import ghazimoradi.soheil.cryptoapp.utils.doWorkOnLifecycle
import ghazimoradi.soheil.cryptoapp.utils.isVisible
import ghazimoradi.soheil.cryptoapp.utils.setupRecyclerview
import ghazimoradi.soheil.cryptoapp.utils.showSnackBar
import ghazimoradi.soheil.cryptoapp.viewmodels.MainViewModel
import javax.inject.Inject

@AndroidEntryPoint
class MainFragment : BaseFragment<FragmentMainBinding>() {

    override val bindingInflater: (inflater: LayoutInflater) -> FragmentMainBinding
        get() = FragmentMainBinding::inflate

    @Inject
    lateinit var coinsAdapter: CoinsAdapter

    private val mainViewModel: MainViewModel by viewModels()
    private var coinPriceId = ""
    private var coinPriceName = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()

        doWorkOnLifecycle {
            if (isNetworkAvailable) {
                mainViewModel.sendIntent(CallCoinsList)
                mainViewModel.sendIntent(CallSupportedCurrencies)
                mainViewModel.sendIntent(CallCoinsMarkets)
            }
        }

        handleUi()
    }

    private fun setupRecyclerView() {
        val layoutManager = GridLayoutManager(requireContext(), 2)
        binding.coinsMarketList.setupRecyclerview(layoutManager, coinsAdapter)

        coinsAdapter.setOnItemClickListener {
            doWorkOnLifecycle {
                mainViewModel.sendIntent(NavigateToDetailMain(it.id!!))
            }
        }
    }

    private fun handleUi() {
        binding.apply {
            doWorkOnLifecycle {
                mainViewModel.state.collect { state ->
                    when (state) {
                        is Idle -> {}

                        is Loading -> {
                            coinsMarketLoading.isVisible(true,coinsMarketList)
                        }

                        is Error -> {
                            coinsMarketLoading.isVisible(false, coinsMarketList)
                            state.error?.let {
                                root.showSnackBar(it)
                            }
                        }

                        is LoadCoinsList -> initCoinsSpinner(state.coinsList)

                        is LoadSupportedCurrencies -> initSupportedSpinner(state.supportedList)

                        is LoadingCoinPrice -> exchangeLoading.isVisible(true, exchangePriceTxt)

                        is LoadCoinPrice -> initCoinPrice(state.price)

                        is LoadCoinsMarkets -> initCoinsMarketRecyclerView(state.coinsMarkets)

                        is NavigateToDetail -> navigateToDetail(state.id)

                        else -> {}
                    }
                }
            }
        }
    }

    private fun initCoinsSpinner(data: ResponseCoinsList) {
        val coinsName = mutableListOf<String>()
        data.forEach { coinsName.add(it.name) }

        val coinsAdapter = ArrayAdapter(
            requireContext(),
            dropdown_menu_popup_item,
            coinsName,
        )

        binding.fromCoinAutoTxt.apply {
            setAdapter(coinsAdapter)
            setOnItemClickListener { _, _, position, _ ->
                coinPriceId = data[position].id

                if (coinPriceName.isNotEmpty()) callCoinPriceApi()
            }
        }
    }

    private fun initSupportedSpinner(data: ResponseSupportedCurrencies) {
        val coinsName = mutableListOf<String>()
        data.forEach { coinsName.add(it) }

        val coinsAdapter = ArrayAdapter(
            requireContext(),
            dropdown_menu_popup_item,
            coinsName,
        )

        binding.toCoinAutoTxt.apply {
            setAdapter(coinsAdapter)
            setOnItemClickListener { _, _, position, _ ->
                coinPriceName = data[position]

                if (coinPriceId.isNotEmpty())
                    callCoinPriceApi()
            }
        }
    }

    private fun initCoinPrice(price: Double) {
        binding.apply {
            exchangeLoading.isVisible(false, exchangePriceTxt)
            exchangePriceTxt.text = price.toString()
        }
    }

    private fun initCoinsMarketRecyclerView(coinsMarkets: ResponseCoinsMarket) {
        binding.apply {
            coinsMarketLoading.isVisible(false,coinsMarketList)
            coinsAdapter.setData(coinsMarkets)
        }
    }

    private fun navigateToDetail(id: String) {
        val direction = MainFragmentDirections.actionToDetail(id)
        findNavController().navigate(direction)
    }

    private fun callCoinPriceApi() {
        doWorkOnLifecycle {
            if (isNetworkAvailable) {
                mainViewModel.sendIntent(CallCoinPrice(coinPriceId,coinPriceName))
            }
        }
    }
}