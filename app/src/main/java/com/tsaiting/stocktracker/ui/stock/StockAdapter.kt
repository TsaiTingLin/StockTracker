package com.tsaiting.stocktracker.ui.stock

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tsaiting.stocktracker.R
import com.tsaiting.stocktracker.core.extensions.toFormattedString
import com.tsaiting.stocktracker.databinding.ItemStockBinding
import com.tsaiting.stocktracker.domain.model.Stock

class StockAdapter(
    private val onStockClick: (Stock) -> Unit,
) :
    ListAdapter<StockItemUiModel, StockAdapter.StockViewHolder>(StockDiffCallback) {

    init {
        stateRestorationPolicy = StateRestorationPolicy.PREVENT_WHEN_EMPTY
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StockViewHolder =
        StockViewHolder(ItemStockBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: StockViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class StockViewHolder(private val binding: ItemStockBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: StockItemUiModel) = with(binding) {
            val stock = item.stock
            textStockCode.text = stock.code
            textStockName.text = stock.name
            textClosingPrice.text = stock.closingPrice.toFormattedString()
            textChange.text = stock.change.toFormattedString(showPositiveSign = true)
            metricOpeningPrice.bind(R.string.stock_opening_price, stock.openingPrice.toFormattedString())
            metricHighestPrice.bind(R.string.stock_highest_price, stock.highestPrice.toFormattedString())
            metricLowestPrice.bind(R.string.stock_lowest_price, stock.lowestPrice.toFormattedString())
            metricMonthlyAverage.bind(R.string.stock_monthly_average, stock.monthlyAveragePrice.toFormattedString())
            metricTradeVolume.bind(R.string.stock_trade_volume, stock.tradeVolume.toFormattedString())
            metricTransactions.bind(R.string.stock_transactions, stock.transaction.toFormattedString())
            textTradeValue.text = stock.tradeValue.toFormattedString()

            metricOpeningPrice.setValueTextColor(ContextCompat.getColor(root.context, colorFor(item.openingPriceTrend)))
            textClosingPrice.setTextColor(ContextCompat.getColor(root.context, colorFor(item.closingPriceTrend)))
            textChange.setTextColor(ContextCompat.getColor(root.context, colorFor(item.changeTrend)))
            root.contentDescription = root.context.getString(R.string.stock_open_valuation, stock.name, stock.code)
            root.setOnClickListener { onStockClick(stock) }
        }
    }

    private fun colorFor(trend: PriceTrend): Int = when (trend) {
        PriceTrend.UP -> R.color.price_up
        PriceTrend.DOWN -> R.color.price_down
        PriceTrend.FLAT -> R.color.price_flat
        PriceTrend.UNKNOWN -> R.color.text_missing
    }

    private object StockDiffCallback : DiffUtil.ItemCallback<StockItemUiModel>() {
        override fun areItemsTheSame(oldItem: StockItemUiModel, newItem: StockItemUiModel): Boolean =
            oldItem.stock.code == newItem.stock.code

        override fun areContentsTheSame(oldItem: StockItemUiModel, newItem: StockItemUiModel): Boolean = oldItem == newItem
    }
}
