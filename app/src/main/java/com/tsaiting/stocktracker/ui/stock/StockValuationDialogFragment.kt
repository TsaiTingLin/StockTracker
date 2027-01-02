package com.tsaiting.stocktracker.ui.stock

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.content.res.AppCompatResources
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.tsaiting.stocktracker.R
import com.tsaiting.stocktracker.core.extensions.toFormattedString
import com.tsaiting.stocktracker.databinding.DialogStockValuationBinding
import com.tsaiting.stocktracker.domain.model.Stock
import com.tsaiting.stocktracker.domain.model.StockValuation

class StockValuationDialogFragment : DialogFragment() {
    private var binding: DialogStockValuationBinding? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val viewBinding = DialogStockValuationBinding.inflate(layoutInflater)
        binding = viewBinding
        initView()
        return MaterialAlertDialogBuilder(requireContext())
            .setView(viewBinding.root)
            .setBackground(AppCompatResources.getDrawable(requireContext(), R.drawable.bg_dialog))
            .create()
    }

    private fun initView() {
        val args = requireArguments()
        binding?.apply {
            textValuationTitle.text = getString(R.string.stock_valuation_title, args.getString(NAME), args.getString(CODE))
            textPeRatio.text = ratio(args, PE_RATIO)
            textDividendYield.text = ratio(args, DIVIDEND_YIELD)
            textPbRatio.text = ratio(args, PB_RATIO)
            buttonCloseIcon.setOnClickListener { dismiss() }
            buttonClose.setOnClickListener { dismiss() }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding = null
    }

    private fun ratio(args: Bundle, key: String): String =
        if (args.containsKey(key)) args.getDouble(key).toFormattedString()
        else getString(R.string.stock_missing)

    companion object {
        private const val NAME = "name"
        private const val CODE = "code"
        private const val PE_RATIO = "peRatio"
        private const val DIVIDEND_YIELD = "dividendYield"
        private const val PB_RATIO = "pbRatio"

        fun newInstance(stock: Stock, valuation: StockValuation?) = StockValuationDialogFragment().apply {
            arguments = Bundle().apply {
                putString(NAME, stock.name)
                putString(CODE, stock.code)
                valuation?.peRatio?.let { putDouble(PE_RATIO, it) }
                valuation?.dividendYield?.let { putDouble(DIVIDEND_YIELD, it) }
                valuation?.pbRatio?.let { putDouble(PB_RATIO, it) }
            }
        }
    }
}
