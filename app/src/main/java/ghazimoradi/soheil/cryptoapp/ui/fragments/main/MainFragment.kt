package ghazimoradi.soheil.cryptoapp.ui.fragments.main

import android.view.LayoutInflater
import dagger.hilt.android.AndroidEntryPoint
import ghazimoradi.soheil.cryptoapp.databinding.FragmentMainBinding
import ghazimoradi.soheil.cryptoapp.utils.base.BaseFragment

@AndroidEntryPoint
class MainFragment : BaseFragment<FragmentMainBinding>() {

    override val bindingInflater: (inflater: LayoutInflater) -> FragmentMainBinding
        get() = FragmentMainBinding::inflate

}