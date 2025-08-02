package com.subhash.currencyconverter.presentation.view.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.subhash.currencyconverter.domain.model.ConversionResult
import com.subhash.currencyconverter.R

class CurrencyAdapter : RecyclerView.Adapter<CurrencyAdapter.ViewHolder>() {
    private var items = listOf<ConversionResult>()

    fun updateItems(newItems: List<ConversionResult>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_currency, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val currencyCodeText: TextView = itemView.findViewById(R.id.currencyCode)
        private val currencyNameText: TextView = itemView.findViewById(R.id.currencyName)
        private val amountText: TextView = itemView.findViewById(R.id.amount)

        fun bind(result: ConversionResult) {
            currencyCodeText.text = result.currency.code
            currencyNameText.text = result.currency.name
            amountText.text = String.format("%.2f", result.amount)
        }
    }
}
