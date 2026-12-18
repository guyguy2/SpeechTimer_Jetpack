package com.happypuppy.toastmasterstimer

import androidx.compose.ui.window.ComposeUIViewController
import com.happypuppy.toastmasterstimer.di.initIosKoin
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initIosKoin()
    return ComposeUIViewController {
        SimpleSpeechTimerApp()
    }
}
