package com.subhash.currencyconverter.presentation.view

import android.R
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.subhash.currencyconverter.databinding.ActivityMainBinding
import com.subhash.currencyconverter.domain.model.Currency
import com.subhash.currencyconverter.presentation.viewmodel.MainViewModel
import com.subhash.currencyconverter.presentation.view.adapter.CurrencyAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var adapter: CurrencyAdapter
    private lateinit var currencySpinnerAdapter: ArrayAdapter<Currency>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupRecyclerView()
        setupSpinner()
        setupObservers()
        setupListeners()
        setupInputFilter()
        showSoftInput()
    }

    private fun setupRecyclerView() {
        adapter = CurrencyAdapter()
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun setupSpinner() {
        binding.currencySpinner.setOnTouchListener { view, _ ->
            hideSoftInput()
            false
        }
        currencySpinnerAdapter = ArrayAdapter(
            this,
            R.layout.simple_spinner_item,
            mutableListOf<Currency>()
        )
        currencySpinnerAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
        binding.currencySpinner.adapter = currencySpinnerAdapter
    }

    private fun setupObservers() {
        viewModel.currencies.observe(this) { currencies ->
            Log.d("Subhash", "setupObservers: currencies.observe $currencies")
            currencySpinnerAdapter.clear()
            currencySpinnerAdapter.addAll(currencies)
            currencySpinnerAdapter.notifyDataSetChanged()
        }

        viewModel.conversionResults.observe(this) { results ->
            adapter.updateItems(results)
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { errorMessage ->
            if (errorMessage.isNotEmpty()) {
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupListeners() {
        binding.convertButton.setOnClickListener {

            val amountText = binding.amountEditText.text.toString()
            val selectedCurrency = binding.currencySpinner.selectedItem as? Currency

            if (amountText.isBlank()) {
                Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedCurrency == null) {
                Toast.makeText(this, "Please select a currency", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            hideSoftInput()

            try {
                val amount = amountText.toDouble()
                viewModel.convertCurrency(amount, selectedCurrency.code)
            } catch (e: NumberFormatException) {
                Toast.makeText(this, "Please enter a valid number", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupInputFilter() {
        val maxLength = 15
        val filter = InputFilter.LengthFilter(maxLength)
        binding.amountEditText.filters = arrayOf(filter)
        binding.amountEditText.addTextChangedListener(object : TextWatcher {
            private var hasShownToast = false
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s != null && s.length == maxLength && !hasShownToast) {
                    Toast.makeText(
                        this@MainActivity,
                        "Max $maxLength digits allowed",
                        Toast.LENGTH_SHORT
                    ).show()
                    hasShownToast = true
                } else if (s != null && s.length < maxLength) {
                    hasShownToast = false
                }
            }

            override fun afterTextChanged(s: Editable?) {
                val input = s?.toString() ?: return
                val cleaned = cleanAmountInput(input)
                if (cleaned != input) {
                    binding.amountEditText.setText(cleaned)
                    binding.amountEditText.setSelection(cleaned.length)
                }
            }
        })
    }

    fun cleanAmountInput(input: String): String {
        if (input.isBlank()) return ""
        var result = input
        if (result.startsWith(".")) {
            result = "0$result"
        }
        while (result.length > 1 && result.startsWith("0") && !result.startsWith("0.")) {
            result = result.drop(1)
        }
        return result
    }

    private fun showSoftInput() {
        binding.amountEditText.requestFocus()
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.showSoftInput(binding.amountEditText, InputMethodManager.SHOW_IMPLICIT)
    }

    private fun hideSoftInput() {
        binding.amountEditText.clearFocus()
        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(binding.amountEditText.windowToken, 0)
    }
}