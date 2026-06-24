package ghazimoradi.soheil.cryptoapp.utils.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.viewbinding.ViewBinding
import ghazimoradi.soheil.cryptoapp.R.string.checkYourNetwork
import ghazimoradi.soheil.cryptoapp.utils.doWorkOnLifecycle
import ghazimoradi.soheil.cryptoapp.utils.showSnackBar
import ghazimoradi.soheil.cryptoapp.viewmodels.CheckInternetViewModel

abstract class BaseFragment<T : ViewBinding> : Fragment() {

    protected abstract val bindingInflater: (inflater: LayoutInflater) -> T
    private var _binding: T? = null
    protected val binding: T get() = requireNotNull(_binding)

    private val checkInternetViewModel: CheckInternetViewModel by viewModels()

    var isNetworkAvailable = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = bindingInflater.invoke(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        doWorkOnLifecycle {
            checkInternetViewModel.isNetworkAvailable.collect {
                isNetworkAvailable = it
                if (!it) {
                    binding.root.showSnackBar(getString(checkYourNetwork))
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}