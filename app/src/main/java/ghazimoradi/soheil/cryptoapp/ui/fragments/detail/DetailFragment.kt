package ghazimoradi.soheil.cryptoapp.ui.fragments.detail

import android.view.LayoutInflater
import dagger.hilt.android.AndroidEntryPoint
import ghazimoradi.soheil.cryptoapp.databinding.FragmentDetailBinding
import ghazimoradi.soheil.cryptoapp.utils.base.BaseFragment

@AndroidEntryPoint
class DetailFragment : BaseFragment<FragmentDetailBinding>() {
    override val bindingInflater: (inflater: LayoutInflater) -> FragmentDetailBinding
        get() = FragmentDetailBinding::inflate
}