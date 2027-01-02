package com.tsaiting.stocktracker

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.tsaiting.stocktracker.core.extensions.toFormattedString
import com.tsaiting.stocktracker.databinding.ActivityMainBinding
import com.tsaiting.stocktracker.ui.stock.DataState
import com.tsaiting.stocktracker.ui.stock.StockAdapter
import com.tsaiting.stocktracker.ui.stock.StockSortBottomSheetFragment
import com.tsaiting.stocktracker.ui.stock.StockUiEvent
import com.tsaiting.stocktracker.ui.stock.StockValuationDialogFragment
import com.tsaiting.stocktracker.ui.stock.StockViewModel
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : AppCompatActivity() {
    private val viewModel: StockViewModel by viewModel()
    private var binding: ActivityMainBinding? = null
    private lateinit var stockAdapter: StockAdapter

    companion object {
        private const val SORT_DIALOG = "stockSort"
        private const val VALUATION_DIALOG = "stockValuation"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
        initObserver()
    }

    private fun initView() {
        enableEdgeToEdge()
        val viewBinding = ActivityMainBinding.inflate(layoutInflater)
        binding = viewBinding
        setContentView(viewBinding.root)
        ViewCompat.setOnApplyWindowInsetsListener(viewBinding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        stockAdapter = StockAdapter(onStockClick = { viewModel.loadValuation(it) })
        viewBinding.recyclerStocks.adapter = stockAdapter
        viewBinding.buttonSort.setOnClickListener { viewModel.showSort() }
    }

    private fun initObserver() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        val viewBinding = binding ?: return@collect
                        when (state.dataState) {
                            DataState.Idle -> {
                                viewBinding.layoutLoading.isVisible = false
                                viewBinding.textMessage.isVisible = false
                                viewBinding.recyclerStocks.isVisible = false
                            }
                            DataState.Loading -> {
                                viewBinding.layoutLoading.isVisible = true
                                viewBinding.textMessage.isVisible = false
                                viewBinding.recyclerStocks.isVisible = false
                            }
                            DataState.Success -> {
                                viewBinding.layoutLoading.isVisible = false
                                viewBinding.textStockCount.text = getString(
                                    R.string.stock_count,
                                    state.stocks.size.toLong().toFormattedString(),
                                )
                                viewBinding.textTradingDate.text = state.stocks.firstOrNull()?.stock?.date?.let {
                                    getString(R.string.stock_trading_date, it.toFormattedString())
                                } ?: getString(R.string.stock_date_unavailable)
                                if (state.stocks.isEmpty()) {
                                    viewBinding.textMessage.setText(R.string.stock_empty)
                                    viewBinding.textMessage.isVisible = true
                                    viewBinding.recyclerStocks.isVisible = false
                                } else {
                                    viewBinding.textMessage.isVisible = false
                                    viewBinding.recyclerStocks.isVisible = true
                                }
                                stockAdapter.submitList(state.stocks) {
                                    val currentBinding = binding ?: return@submitList
                                    if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) &&
                                        viewModel.consumeScrollToTop(state.stocks)
                                    ) {
                                        currentBinding.recyclerStocks.scrollToPosition(0)
                                    }
                                }
                            }
                            is DataState.Error -> {
                                viewBinding.layoutLoading.isVisible = false
                                viewBinding.recyclerStocks.isVisible = false
                                viewBinding.textMessage.setText(R.string.stock_error)
                                viewBinding.textMessage.isVisible = true
                            }
                        }
                    }
                }
                launch {
                    viewModel.uiEvents.collect { event ->
                        when (event) {
                            StockUiEvent.SortBottomSheetVisible -> {
                                if (!supportFragmentManager.isStateSaved &&
                                    supportFragmentManager.findFragmentByTag(SORT_DIALOG) == null
                                ) {
                                    StockSortBottomSheetFragment().showNow(supportFragmentManager, SORT_DIALOG)
                                }
                            }
                            is StockUiEvent.ValuationDialogVisible -> {
                                if (!supportFragmentManager.isStateSaved &&
                                    supportFragmentManager.findFragmentByTag(VALUATION_DIALOG) == null
                                ) {
                                    StockValuationDialogFragment.newInstance(event.stock, event.valuation)
                                        .showNow(supportFragmentManager, VALUATION_DIALOG)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        binding = null
    }
}
