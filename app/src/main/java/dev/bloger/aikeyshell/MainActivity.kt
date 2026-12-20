package dev.bloger.aikeyshell

import android.animation.Animator
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.content.Intent
import android.os.Bundle
import android.os.Process
import android.view.animation.LinearInterpolator
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import dev.bloger.aikeyshell.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val animators = mutableListOf<Animator>()

    override fun onCreate(savedInstanceState: Bundle?) {
        val savedKey = KeyStore.apiKey(this)
        val endpoint = KeyStore.endpoint(this)
        val guess = ProviderGuess.guess(savedKey, endpoint)
        val styleId = launchStyle(savedKey, guess)

        setTheme(ThemeEngine.themeFor(styleId))
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyAccent(ThemeEngine.accent(this, styleId, savedKey))

        if (savedKey.length < 8) showSetup(guess) else showShell(savedKey, endpoint, guess, styleId)
    }

    private fun launchStyle(savedKey: String, guess: Guess): String {
        val current = ThemeEngine.current(this)
        return when {
            savedKey.isBlank() -> current
            guess is Guess.Known -> guess.id
            current == "auto" -> "custom"
            else -> current
        }
    }

    private fun showSetup(guess: Guess) {
        binding.setupPanel.isVisible = true
        binding.shellPanel.isVisible = false
        binding.providerGuess.text = ThemeEngine.hintFor(guess)
        binding.saveKey.setOnClickListener { saveAndRestart() }
    }

    private fun saveAndRestart() {
        val key = binding.keyInput.text?.toString().orEmpty()
        val endpoint = binding.endpointInput.text?.toString().orEmpty()
        if (key.trim().length < 8) {
            Toast.makeText(this, R.string.bad_key, Toast.LENGTH_SHORT).show()
            return
        }
        KeyStore.save(this, key, endpoint)
        restart()
    }

    private fun showShell(savedKey: String, endpoint: String, guess: Guess, styleId: String) {
        binding.setupPanel.isVisible = false
        binding.shellPanel.isVisible = true
        binding.brandTitle.text = ThemeEngine.titleFor(guess, styleId)

        binding.stylePicker.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            ThemeEngine.styleLabels()
        )
        binding.stylePicker.setSelection(ThemeEngine.indexOfStyle(styleId))

        binding.applyStyle.setOnClickListener {
            ThemeEngine.save(this, ThemeEngine.styleIdAt(binding.stylePicker.selectedItemPosition))
            restart()
        }
        binding.resetKey.setOnClickListener {
            KeyStore.clear(this)
            ThemeEngine.save(this, "custom")
            restart()
        }

        startShellAnimation(ThemeEngine.accent(this, styleId, savedKey))
    }

    private fun startShellAnimation(accent: Int) {
        stopShellAnimation()
        binding.animatedRing.background?.setTint(accent)
        binding.statusDot.background?.setTint(accent)

        val rotate = ObjectAnimator.ofFloat(binding.animatedRing, "rotation", 0f, 360f).apply {
            duration = 2800L
            repeatCount = ObjectAnimator.INFINITE
            interpolator = LinearInterpolator()
        }
        val pulse = ObjectAnimator.ofPropertyValuesHolder(
            binding.statusDot,
            PropertyValuesHolder.ofFloat("scaleX", 1f, 1.28f, 1f),
            PropertyValuesHolder.ofFloat("scaleY", 1f, 1.28f, 1f)
        ).apply {
            duration = 1250L
            repeatCount = ObjectAnimator.INFINITE
        }

        animators += rotate
        animators += pulse
        rotate.start()
        pulse.start()
    }

    private fun stopShellAnimation() {
        animators.forEach { it.cancel() }
        animators.clear()
    }

    private fun applyAccent(accent: Int) {
        window.statusBarColor = accent
        window.navigationBarColor = accent
        binding.animatedRing.background?.setTint(accent)
        binding.statusDot.background?.setTint(accent)
        binding.saveKey.setBackgroundColor(accent)
        binding.applyStyle.setBackgroundColor(accent)
        binding.resetKey.setBackgroundColor(accent)
    }

    private fun restart() {
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        Process.killProcess(Process.myPid())
    }

    override fun onDestroy() {
        stopShellAnimation()
        super.onDestroy()
    }
}
