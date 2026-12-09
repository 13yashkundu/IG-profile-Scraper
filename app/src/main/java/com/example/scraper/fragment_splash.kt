package com.example.scraper

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.graphics.drawable.Animatable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashFragment : Fragment() {

    private val runningAnimators = mutableListOf<Animator>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        startOpeningSequence(view)
    }

    private fun startOpeningSequence(root: View) {
        val splashRoot = root.findViewById<View>(R.id.splash_root)
        val ivSplashLogo = root.findViewById<ImageView>(R.id.iv_splash_logo)
        val radarRing1 = root.findViewById<View>(R.id.radar_ring_1)
        val radarRing2 = root.findViewById<View>(R.id.radar_ring_2)
        val scanLaserLine = root.findViewById<View>(R.id.scan_laser_line)
        val brandContainer = root.findViewById<View>(R.id.brand_container)
        val bootFooter = root.findViewById<View>(R.id.boot_footer)
        val progressBoot = root.findViewById<ProgressBar>(R.id.progress_boot)
        val tvBootStatus = root.findViewById<TextView>(R.id.tv_boot_status)

        // 1. Pop logo in & start AVD (hat drop + side-eye scan)
        ivSplashLogo.apply {
            scaleX = 0.8f
            scaleY = 0.8f
            alpha = 0f
            animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(420)
                .setInterpolator(DecelerateInterpolator())
                .start()

            (drawable as? Animatable)?.start()
        }

        // 2. Radar pulse waves
        startRadarWave(radarRing1, startDelayMs = 180L)
        startRadarWave(radarRing2, startDelayMs = 680L)

        // 3. Laser sweep over aviator glasses
        startLaserSweep(scanLaserLine)

        // 4. Brand title slide-up
        brandContainer.apply {
            translationY = 28f
            animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(320L)
                .setDuration(500L)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }

        // 5. Boot footer & smooth progress fill
        bootFooter.animate()
            .alpha(1f)
            .setStartDelay(450L)
            .setDuration(400L)
            .start()

        val progressAnimator = ObjectAnimator.ofInt(progressBoot, "progress", 0, 100).apply {
            startDelay = 450L
            duration = 1350L
            interpolator = DecelerateInterpolator()
            start()
        }
        runningAnimators.add(progressAnimator)

        // 6. Status flip + smooth exit into Home_fragment
        viewLifecycleOwner.lifecycleScope.launch {
            delay(1150L)
            tvBootStatus.text = "● ANONYMOUS MODE ACTIVE"
            tvBootStatus.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.accent_emerald)
            )

            delay(750L)
            // Subtle zoom-out fade transition into Home
            splashRoot.animate()
                .alpha(0f)
                .scaleX(1.06f)
                .scaleY(1.06f)
                .setDuration(260L)
                .withEndAction {
                    if (!isAdded) return@withEndAction
                    parentFragmentManager.beginTransaction()
                        .setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
                        .replace(R.id.fragment_container, Home_fragment())
                        .commit()
                }
                .start()
        }
    }

    private fun startRadarWave(ring: View, startDelayMs: Long) {
        val scaleX = ObjectAnimator.ofFloat(ring, View.SCALE_X, 0.75f, 1.6f)
        val scaleY = ObjectAnimator.ofFloat(ring, View.SCALE_Y, 0.75f, 1.6f)
        val alpha = ObjectAnimator.ofFloat(ring, View.ALPHA, 0.65f, 0f)

        AnimatorSet().apply {
            playTogether(scaleX, scaleY, alpha)
            duration = 1150L
            startDelay = startDelayMs
            interpolator = DecelerateInterpolator()
            start()
            runningAnimators.add(this)
        }
    }

    private fun startLaserSweep(scanLaserLine: View) {
        val sweep = ObjectAnimator.ofFloat(scanLaserLine, View.TRANSLATION_Y, -44f, 46f)
        val fade = ObjectAnimator.ofFloat(scanLaserLine, View.ALPHA, 0f, 0.9f, 0.9f, 0f)

        AnimatorSet().apply {
            playTogether(sweep, fade)
            startDelay = 420L
            duration = 700L
            interpolator = DecelerateInterpolator()
            start()
            runningAnimators.add(this)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        runningAnimators.forEach { it.cancel() }
        runningAnimators.clear()
    }
}