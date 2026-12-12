package tn.hamzeus.android

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.animate.animate
import tn.hamzeus.android.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val splashDuration = 2500L // Total splash duration in ms

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Start animations
        startAnimations()

        // Navigate to main after delay
        Handler(Looper.getMainLooper()).postDelayed({
            navigateToMain()
        }, splashDuration)
    }

    private fun startAnimations() {
        // Animate lightning bolt - strike down with overshoot
        binding.ivLightningBolt.apply {
            scaleX = 0.1f
            scaleY = 0.1f
            alpha = 0f
            pivotX = width / 2f
            pivotY = 0f
        }

        binding.ivLightningGlow.apply {
            scaleX = 0.5f
            scaleY = 0.5f
            alpha = 0.3f
            pivotX = width / 2f
            pivotY = height / 2f
        }

        // Lightning strike animation
        binding.ivLightningBolt.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(500)
            .setInterpolator(OvershootInterpolator(1.5f))
            .setStartDelay(200)
            .start()

        // Lightning glow pulse animation
        binding.ivLightningGlow.animate()
            .scaleX(1.3f)
            .scaleY(1.3f)
            .alpha(1f)
            .setDuration(1000)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .setStartDelay(300)
            .withEndAction {
                // Pulse repeat
                pulseGlow()
            }
            .start()

        // App title fade in
        binding.tvAppTitle.apply {
            alpha = 0f
            translationY = 30f
        }

        binding.tvSubtitle.apply {
            alpha = 0f
            translationY = 30f
        }

        binding.tvAppTitle.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(600)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .setStartDelay(800)
            .start()

        binding.tvSubtitle.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(600)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .setStartDelay(1000)
            .start()

        // Subtle continuous rotation for the bolt
        startContinuousRotation()
    }

    private fun pulseGlow() {
        binding.ivLightningGlow.animate()
            .scaleX(1.1f)
            .scaleY(1.1f)
            .alpha(0.7f)
            .setDuration(800)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                binding.ivLightningGlow.animate()
                    .scaleX(1.3f)
                    .scaleY(1.3f)
                    .alpha(1f)
                    .setDuration(800)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .withEndAction { pulseGlow() }
                    .start()
            }
            .start()
    }

    private fun startContinuousRotation() {
        // Subtle continuous rotation (±5 degrees)
        binding.ivLightningBolt.animate()
            .rotation(5f)
            .setDuration(1500)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                binding.ivLightningBolt.animate()
                    .rotation(-5f)
                    .setDuration(1500)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .withEndAction { startContinuousRotation() }
                    .start()
            }
            .start()
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clean up animations
        binding.ivLightningBolt.clearAnimation()
        binding.ivLightningGlow.clearAnimation()
        binding.tvAppTitle.clearAnimation()
        binding.tvSubtitle.clearAnimation()
    }
}