package com.tsaiting.stocktracker.ui.stock

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.tsaiting.stocktracker.R
import com.tsaiting.stocktracker.databinding.FragmentStockSortBinding
import com.tsaiting.stocktracker.domain.model.SortDirection
import com.tsaiting.stocktracker.domain.model.StockSort
import com.tsaiting.stocktracker.domain.model.StockSortField
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.activityViewModel

class StockSortBottomSheetFragment : BottomSheetDialogFragment() {
    private val viewModel: StockViewModel by activityViewModel()
    private var binding: FragmentStockSortBinding? = null

    override fun getTheme(): Int = R.style.ThemeOverlay_StockTracker_BottomSheet

    override fun onStart() {
        super.onStart()
        (dialog as? BottomSheetDialog)?.behavior?.state = BottomSheetBehavior.STATE_EXPANDED
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = FragmentStockSortBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initObserver()
    }

    private fun initView() {
        binding?.apply {
            buttonClose.setOnClickListener { dismiss() }
            radioDescending.setOnClickListener { select(SortDirection.DESCENDING) }
            radioAscending.setOnClickListener { select(SortDirection.ASCENDING) }
        }
    }

    private fun initObserver() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding?.radioGroupSort?.check(
                        if (state.sort.direction == SortDirection.DESCENDING) R.id.radio_descending else R.id.radio_ascending,
                    )
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }

    private fun select(direction: SortDirection) {
        viewModel.changeSort(StockSort(field = StockSortField.CODE, direction = direction))
        dismiss()
    }
}
