package tn.hamzeus.android

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import tn.hamzeus.android.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val families = listOf("Auto Detect", "First", "Second", "Third")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupFamilySpinner()
        setupTextWatchers()
        setupGenerateButton()
        setupCopyButton()

        // Animate entrance
        animateEntrance()
    }

    private fun setupFamilySpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, families)
        binding.actvFamily.setAdapter(adapter)
        binding.actvFamily.setText(adapter.getItem(0), false)
    }

    private fun setupTextWatchers() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                validateInputs()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        binding.etSerialNumber.addTextChangedListener(watcher)
        binding.etPageCount.addTextChangedListener(watcher)
    }

    private fun validateInputs(): Boolean {
        val serial = binding.etSerialNumber.text.toString().trim()
        val pageCount = binding.etPageCount.text.toString().trim()

        val serialValid = serial.isNotEmpty()
        val pageValid = pageCount.isNotEmpty() && pageCount.toIntOrNull() != null

        binding.tilSerialNumber.isErrorEnabled = !serialValid
        binding.tilSerialNumber.error = if (!serialValid) getString(R.string.error_serial) else null

        binding.tilPageCount.isErrorEnabled = !pageValid
        binding.tilPageCount.error = if (!pageValid) getString(R.string.error_page_count) else null

        binding.btnGenerate.isEnabled = serialValid && pageValid
        return serialValid && pageValid
    }

    private fun setupGenerateButton() {
        binding.btnGenerate.setOnClickListener {
            if (!validateInputs()) return@setOnClickListener

            val serial = binding.etSerialNumber.text.toString().trim()
            val pageCount = binding.etPageCount.text.toString().trim().toInt()
            val family = when (binding.actvFamily.text.toString()) {
                "Auto Detect" -> null
                else -> binding.actvFamily.text.toString()
            }

            val code = CodeCalculator.computeCode(serial, pageCount, family)

            binding.tvResultCode.text = code
            binding.cardResult.visibility = View.VISIBLE
            binding.cardResult.alpha = 0f
            binding.cardResult.animate().alpha(1f).setDuration(300).start()

            // Scroll to result
            binding.scrollView.post {
                binding.scrollView.smoothScrollTo(0, binding.cardResult.top)
            }
        }
    }

    private fun setupCopyButton() {
        binding.btnCopy.setOnClickListener {
            val code = binding.tvResultCode.text.toString()
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("12-Digit Code", code)
            clipboard.setPrimaryClip(clip)

            Toast.makeText(this, R.string.code_copied, Toast.LENGTH_SHORT).show()

            // Button feedback
            binding.btnCopy.scaleX = 0.9f
            binding.btnCopy.scaleY = 0.9f
            binding.btnCopy.animate().scaleX(1f).scaleY(1f).setDuration(150).start()
        }
    }

    private fun animateEntrance() {
        // Animate cards sequentially
        binding.cardInputs.alpha = 0f
        binding.cardInputs.translationY = 50f

        binding.cardInputs.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(600)
            .setStartDelay(200)
            .start()

        binding.btnGenerate.alpha = 0f
        binding.btnGenerate.translationY = 30f

        binding.btnGenerate.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(500)
            .setStartDelay(400)
            .start()
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}