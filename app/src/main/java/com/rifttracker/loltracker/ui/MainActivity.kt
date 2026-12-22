package com.rifttracker.loltracker.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.rifttracker.loltracker.R
import com.rifttracker.loltracker.databinding.ActivityMainBinding

/**
 * Única Activity do app. Ela só infla o layout e hospeda o NavHostFragment;
 * toda a navegação entre telas (busca -> perfil -> detalhe da partida)
 * acontece trocando Fragments dentro dela, controlada pelo nav_graph.xml
 * (declarado via app:navGraph no FragmentContainerView de activity_main.xml).
 */
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())
    private var hideNavBarRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupNavigation()
        applyWindowInsets()
        hideNavigationBar()
    }

    private fun setupNavigation() {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        binding.bottomNav.setupWithNavController(navHostFragment.navController)
    }

    private fun applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout(),
            )
            view.updatePadding(
                left = systemBars.left,
                top = systemBars.top,
                right = systemBars.right,
            )
            binding.bottomNav.updatePadding(bottom = systemBars.bottom)
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(binding.root)
    }

    private fun hideNavigationBar() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, binding.root).apply {
            show(WindowInsetsCompat.Type.statusBars())
            hide(WindowInsetsCompat.Type.navigationBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

            addOnControllableInsetsChangedListener { _, _ ->
                val insets = ViewCompat.getRootWindowInsets(binding.root)
                if (insets?.isVisible(WindowInsetsCompat.Type.navigationBars()) == true) {
                    scheduleHideNavigationBar()
                }
            }
        }
    }

    private fun scheduleHideNavigationBar() {
        hideNavBarRunnable?.let { handler.removeCallbacks(it) }
        val runnable = Runnable {
            WindowInsetsControllerCompat(window, binding.root)
                .hide(WindowInsetsCompat.Type.navigationBars())
            hideNavBarRunnable = null
        }
        hideNavBarRunnable = runnable
        handler.postDelayed(runnable, NAV_BAR_HIDE_DELAY_MS)
    }

    override fun onDestroy() {
        hideNavBarRunnable?.let { handler.removeCallbacks(it) }
        super.onDestroy()
    }

    companion object {
        private const val NAV_BAR_HIDE_DELAY_MS = 3_000L
    }
}
