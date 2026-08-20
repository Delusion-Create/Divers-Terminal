package com.diversterminal.superearth

import android.app.Activity
import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.JavascriptInterface
import android.window.OnBackInvokedDispatcher
import android.widget.FrameLayout
import com.diversterminal.superearth.model.Stratagem

class MainActivity : Activity() {
    private lateinit var terminalView: TerminalView
    private lateinit var animationView: WebView
    private var animationRunId = 0L
    private var animationFinishedCallback: (() -> Unit)? = null

    @SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val root = FrameLayout(this)
        terminalView = TerminalView(this, ::playStratagemAnimation)
        animationView = WebView(this).apply {
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
            settings.javaScriptEnabled = true
            settings.cacheMode = WebSettings.LOAD_NO_CACHE
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            addJavascriptInterface(AnimationCompletionBridge(), "AndroidAnimation")
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    observeRealAnimationCompletion(view, animationRunId)
                }
            }
            visibility = View.GONE
        }
        root.addView(terminalView, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))
        root.addView(animationView, FrameLayout.LayoutParams(1, 1))
        setContentView(root)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ) {
                terminalView.handleBack()
            }
        }
        terminalView.post { enterImmersiveMode() }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enterImmersiveMode()
    }

    @Deprecated("Android back dispatch is intentionally mapped to the terminal system menu.")
    override fun onBackPressed() {
        terminalView.handleBack()
    }

    override fun onDestroy() {
        animationFinishedCallback = null
        animationView.stopLoading()
        animationView.destroy()
        terminalView.close()
        super.onDestroy()
    }

    private fun playStratagemAnimation(
        item: Stratagem,
        bounds: android.graphics.RectF,
        onFinished: () -> Unit
    ) {
        val animation = StratagemAnimation.forStratagemId(item.id) ?: return
        animationRunId += 1L
        animationFinishedCallback = onFinished
        val params = FrameLayout.LayoutParams(
            bounds.width().toInt(),
            bounds.height().toInt()
        ).apply {
            leftMargin = bounds.left.toInt()
            topMargin = bounds.top.toInt()
        }
        animationView.layoutParams = params
        animationView.visibility = View.VISIBLE
        animationView.loadUrl(
            "file:///android_asset/animations/${animation.assetFileName}?embedded=1&run=${System.currentTimeMillis()}"
        )
    }

    private fun observeRealAnimationCompletion(view: WebView, runId: Long) {
        val script = """
            (() => {
              const runId = "$runId";
              let notified = false;
              const notifyFinished = () => {
                if (notified) return;
                notified = true;
                requestAnimationFrame(() => requestAnimationFrame(() => {
                  AndroidAnimation.completed(runId);
                }));
              };
              const waitForAnimations = () => {
                if (!window.__p2mReady) {
                  requestAnimationFrame(waitForAnimations);
                  return;
                }
                const root = document.getElementById("logo-root");
                const declaredDuration = typeof DURATION !== "undefined"
                  ? Number(DURATION)
                  : Number(root && root.dataset ? root.dataset.p2mDuration : 0);
                const declaredRate = typeof playbackRate !== "undefined"
                  ? Number(playbackRate)
                  : (typeof rate !== "undefined" ? Number(rate) : 1);
                const safeRate = Number.isFinite(declaredRate) && Math.abs(declaredRate) > 0
                  ? Math.abs(declaredRate)
                  : 1;
                const realDuration = Number.isFinite(declaredDuration) && declaredDuration > 0
                  ? declaredDuration / safeRate
                  : 0;
                if (realDuration <= 0) {
                  notifyFinished();
                  return;
                }
                // Some supplied pages use infinite CSS cycles, while others use
                // requestAnimationFrame. Their own duration and active rate are the
                // common source of truth for one complete authored playback.
                window.setTimeout(notifyFinished, Math.ceil(realDuration));
              };
              waitForAnimations();
            })();
        """.trimIndent()
        view.evaluateJavascript(script, null)
    }

    private fun finishStratagemAnimation(runId: Long) {
        if (runId != animationRunId) return
        animationView.stopLoading()
        animationView.visibility = View.GONE
        val callback = animationFinishedCallback ?: return
        animationFinishedCallback = null
        callback()
    }

    private inner class AnimationCompletionBridge {
        @JavascriptInterface
        fun completed(runId: String) {
            val parsedRunId = runId.toLongOrNull() ?: return
            runOnUiThread { finishStratagemAnimation(parsedRunId) }
        }
    }

    fun exitTerminal() {
        finish()
    }

    private fun enterImmersiveMode() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.decorView.windowInsetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )
        }
    }
}
