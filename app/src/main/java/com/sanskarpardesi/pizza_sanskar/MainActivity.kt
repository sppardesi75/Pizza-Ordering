package com.sanskarpardesi.pizza_sanskar


import android.R
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import java.text.NumberFormat
import java.util.Locale
import kotlin.text.isBlank
import kotlin.text.toIntOrNull
import com.sanskarpardesi.pizza_sanskar.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Pizza size prices
    private val pizzaSizePrices = mapOf(
        "Small" to 12.99,
        "Medium" to 16.99,
        "Large" to 20.99,
        "Party Size" to 26.99
    )

    // Delivery fee
    private val deliveryFee = 3.99

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = insets.top)
            WindowInsetsCompat.CONSUMED
        }

        // Set up Spinners
        setupSpinners()

        // Set up button click listener
        binding.placeOrderButton.setOnClickListener {
            placeOrder()
        }
    }

    private fun setupSpinners() {
        // Pizza Type Spinner
        val pizzaTypes = arrayOf("Vegetarian Pizza", "Meat Pizza")
        val pizzaTypeAdapter = ArrayAdapter(this, R.layout.simple_spinner_item, pizzaTypes)
        pizzaTypeAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
        binding.pizzaTypeSpinner.adapter = pizzaTypeAdapter

        // Pizza Size Spinner
        val pizzaSizes = pizzaSizePrices.keys.toTypedArray()
        val pizzaSizeAdapter = ArrayAdapter(this, R.layout.simple_spinner_item, pizzaSizes)
        pizzaSizeAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
        binding.pizzaSizeSpinner.adapter = pizzaSizeAdapter

        // Delivery Mode Spinner
        val deliveryModes = arrayOf("Pick-up", "Delivery")
        val deliveryModeAdapter =
            ArrayAdapter(this, R.layout.simple_spinner_item, deliveryModes)
        deliveryModeAdapter.setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
        binding.deliveryModeSpinner.adapter = deliveryModeAdapter
    }

    private fun placeOrder() {
        // Get input values
        val pizzaType = binding.pizzaTypeSpinner.selectedItem.toString()
        val pizzaSize = binding.pizzaSizeSpinner.selectedItem.toString()
        val quantityString = binding.quantityEditText.text.toString()
        val phoneNumber = binding.phoneNumberEditText.text.toString()
        val deliveryMode = binding.deliveryModeSpinner.selectedItem.toString()
        val notifyMe = binding.notificationCheckBox.isChecked

        // Validate input
        if (quantityString.isBlank() || phoneNumber.isBlank()) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val quantity = quantityString.toIntOrNull()
        if (quantity == null || quantity < 1 || quantity > 10) {
            Toast.makeText(this, "Quantity must be between 1 and 10", Toast.LENGTH_SHORT).show()
            return
        }

        if (phoneNumber.length != 10) {
            Toast.makeText(this, "Phone number must be 10 digits", Toast.LENGTH_SHORT).show()
            return
        }

        // Calculate order details
        val pizzaPrice = pizzaSizePrices[pizzaSize] ?: 0.0
        val subtotal = quantity * pizzaPrice
        val discount = if (subtotal > 80) subtotal * 0.1 else 0.0
        val tax = (subtotal - discount) * 0.13
        val deliveryCost = if (deliveryMode == "Delivery") deliveryFee else 0.0
        val totalCost = (subtotal - discount) + tax + deliveryCost

        // Format currency
        val currencyFormat = NumberFormat.getCurrencyInstance(Locale.CANADA)

        // Build receipt string
        val receipt = buildString {
            appendLine("Order Details:")
            appendLine("Pizza Type: $pizzaType")
            appendLine("Pizza Size: $pizzaSize")
            appendLine("Quantity: $quantity")
            appendLine("Phone Number: $phoneNumber")
            appendLine("Delivery Mode: $deliveryMode")
            appendLine("Notify Me: ${if (notifyMe) "Yes" else "No"}")
            appendLine("------------------------")
            appendLine("Subtotal: ${currencyFormat.format(subtotal)}")
            appendLine("Discount: ${currencyFormat.format(discount)}")
            appendLine("Tax: ${currencyFormat.format(tax)}")
            if (deliveryCost > 0) {
                appendLine("Delivery Fee: ${currencyFormat.format(deliveryCost)}")
            }
            appendLine("Total Cost: ${currencyFormat.format(totalCost)}")
        }

        // Display receipt
        binding.orderReceiptTextView.text = receipt
    }
}