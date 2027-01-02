package com.tsaiting.stocktracker.ui.stock

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.annotation.ColorInt
import androidx.annotation.StringRes
import com.tsaiting.stocktracker.databinding.ViewStockMetricBinding

class StockMetricView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {
    private val binding = ViewStockMetricBinding.inflate(LayoutInflater.from(context), this)

    init {
        orientation = VERTICAL
    }

    fun bind(@StringRes label: Int, value: CharSequence) {
        binding.textMetricLabel.setText(label)
        binding.textMetricValue.text = value
    }

    fun setValueTextColor(@ColorInt color: Int) {
        binding.textMetricValue.setTextColor(color)
    }
}
