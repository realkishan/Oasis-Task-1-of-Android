package com.example.task1ofandroid

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val editTextValue = findViewById<TextInputEditText>(R.id.editTextValue)
        val fromUnitSpinner = findViewById<Spinner>(R.id.fromUnitSpinner)
        val toUnitSpinner = findViewById<Spinner>(R.id.toUnitSpinner)
        val buttonConvert = findViewById<MaterialButton>(R.id.buttonConvert)
        val textViewResult = findViewById<TextView>(R.id.textViewResult)

        val units = resources.getStringArray(R.array.units)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, units)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        fromUnitSpinner.adapter = adapter
        toUnitSpinner.adapter = adapter

        buttonConvert.setOnClickListener {
            val valueString = editTextValue.text.toString()
            if (valueString.isNotEmpty()) {
                try {
                    val value = valueString.toDouble()
                    val fromUnit = fromUnitSpinner.selectedItem.toString()
                    val toUnit = toUnitSpinner.selectedItem.toString()
                    val result = convert(value, fromUnit, toUnit)
                    if (result.isNaN()) {
                        textViewResult.setText(R.string.invalid_conversion)
                    } else {
                        textViewResult.text = getString(R.string.result, result)
                    }
                } catch (e: NumberFormatException) {
                    textViewResult.setText(R.string.invalid_input)
                }
            }
        }
    }

    private fun convert(value: Double, fromUnit: String, toUnit: String): Double {
        if (fromUnit == toUnit) return value

        val lengthUnits = setOf("Millimeters (mm)", "Centimeters (cm)", "Meters (m)", "Kilometers (km)", "Inches (in)", "Feet (ft)", "Yards (yd)", "Miles (mi)")
        val weightUnits = setOf("Milligrams (mg)", "Grams (g)", "Kilograms (kg)", "Metric Ton (tonne)", "Ounces (oz)", "Pounds (lb)")
        val tempUnits = setOf("Celsius (°C)", "Fahrenheit (°F)", "Kelvin (K)")
        val volumeUnits = setOf("Milliliters (ml)", "Liters (L)", "Cubic meters (m³)", "Gallons (gal)", "Quarts", "Pints", "Cups")
        val areaUnits = setOf("Square meters (m²)", "Square kilometers (km²)", "Square feet (ft²)", "Square yards (yd²)", "Acres", "Hectares")
        val speedUnits = setOf("Meters/second (m/s)", "Kilometers/hour (km/h)", "Miles/hour (mph)", "Knots")

        val unitCategories = listOf(lengthUnits, weightUnits, tempUnits, volumeUnits, areaUnits, speedUnits)

        val fromCategory = unitCategories.find { fromUnit in it }
        val toCategory = unitCategories.find { toUnit in it }

        if (fromCategory != toCategory) {
            return Double.NaN // Invalid conversion between different categories
        }

        // Temperature is handled separately
        if (fromCategory == tempUnits) {
            return when {
                fromUnit.contains("Celsius") && toUnit.contains("Fahrenheit") -> value * 9.0/5.0 + 32.0
                fromUnit.contains("Fahrenheit") && toUnit.contains("Celsius") -> (value - 32.0) * 5.0/9.0
                fromUnit.contains("Celsius") && toUnit.contains("Kelvin") -> value + 273.15
                fromUnit.contains("Kelvin") && toUnit.contains("Celsius") -> value - 273.15
                fromUnit.contains("Fahrenheit") && toUnit.contains("Kelvin") -> (value - 32.0) * 5.0/9.0 + 273.15
                fromUnit.contains("Kelvin") && toUnit.contains("Fahrenheit") -> (value - 273.15) * 9.0/5.0 + 32.0
                else -> value // Same unit
            }
        }

        val rates = mapOf(
            "Millimeters (mm)" to 0.001,
            "Centimeters (cm)" to 0.01,
            "Meters (m)" to 1.0,
            "Kilometers (km)" to 1000.0,
            "Inches (in)" to 0.0254,
            "Feet (ft)" to 0.3048,
            "Yards (yd)" to 0.9144,
            "Miles (mi)" to 1609.34,
            "Milligrams (mg)" to 0.000001,
            "Grams (g)" to 0.001,
            "Kilograms (kg)" to 1.0,
            "Metric Ton (tonne)" to 1000.0,
            "Ounces (oz)" to 0.0283495,
            "Pounds (lb)" to 0.453592,
            "Milliliters (ml)" to 0.001,
            "Liters (L)" to 1.0,
            "Cubic meters (m³)" to 1000.0,
            "Gallons (gal)" to 3.78541,
            "Quarts" to 0.946353,
            "Pints" to 0.473176,
            "Cups" to 0.236588,
            "Square meters (m²)" to 1.0,
            "Square kilometers (km²)" to 1000000.0,
            "Square feet (ft²)" to 0.092903,
            "Square yards (yd²)" to 0.836127,
            "Acres" to 4046.86,
            "Hectares" to 10000.0,
            "Meters/second (m/s)" to 1.0,
            "Kilometers/hour (km/h)" to 0.277778,
            "Miles/hour (mph)" to 0.44704,
            "Knots" to 0.514444
        )

        val fromRate = rates[fromUnit]
        val toRate = rates[toUnit]

        return if (fromRate != null && toRate != null) {
            val valueInBase = value * fromRate
            valueInBase / toRate
        } else {
            Double.NaN
        }
    }
}