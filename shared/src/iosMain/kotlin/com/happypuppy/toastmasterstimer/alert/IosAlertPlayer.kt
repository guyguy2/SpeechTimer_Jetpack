package com.happypuppy.toastmasterstimer.alert

import com.happypuppy.toastmasterstimer.resources.Res
import com.happypuppy.toastmasterstimer.util.TimerPhase
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionDuckOthers
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation
import platform.AVFAudio.setActive
import platform.Foundation.NSURL
import platform.UIKit.UINotificationFeedbackGenerator
import platform.UIKit.UINotificationFeedbackType
import platform.darwin.NSObject
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/**
 * iOS alert player using bundled chime WAVs via [AVAudioPlayer] configured with
 * [AVAudioSessionCategoryPlayback] + [AVAudioSessionCategoryOptionDuckOthers] and
 * [UINotificationFeedbackGenerator] for phase-change haptics.
 */
@OptIn(ExperimentalForeignApi::class)
class IosAlertPlayer : AlertPlayer {

    private val _isSoundPlaying = MutableStateFlow(false)
    override val isSoundPlaying: StateFlow<Boolean> = _isSoundPlaying.asStateFlow()

    private var activePlayer: AVAudioPlayer? = null

    private val playerDelegate = object : NSObject(), AVAudioPlayerDelegateProtocol {
        override fun audioPlayerDidFinishPlaying(player: AVAudioPlayer, successfully: Boolean) {
            if (activePlayer === player) {
                activePlayer = null
                _isSoundPlaying.value = false
                deactivateSession()
            }
        }
    }

    override fun vibrate(vibration: AlertVibration) {
        dispatch_async(dispatch_get_main_queue()) {
            val generator = UINotificationFeedbackGenerator()
            generator.prepare()
            val feedbackType = when (vibration) {
                AlertVibration.PREVIEW -> UINotificationFeedbackType.UINotificationFeedbackTypeSuccess
                AlertVibration.PHASE_CHANGE -> UINotificationFeedbackType.UINotificationFeedbackTypeWarning
                AlertVibration.RED_PHASE -> UINotificationFeedbackType.UINotificationFeedbackTypeError
            }
            generator.notificationOccurred(feedbackType)
        }
    }

    override fun playSound() {
        playChime(PHASE_CHIME_RESOURCE)
    }

    override fun playPhaseSound(phase: TimerPhase) {
        val resource = if (phase == TimerPhase.RED) RED_CHIME_RESOURCE else PHASE_CHIME_RESOURCE
        playChime(resource)
    }

    private fun playChime(resourcePath: String) {
        dispatch_async(dispatch_get_main_queue()) {
            stopSoundInternal()
            runCatching {
                val uriString = Res.getUri(resourcePath)
                val url = NSURL.URLWithString(uriString) ?: return@runCatching
                val session = AVAudioSession.sharedInstance()
                session.setCategory(
                    category = AVAudioSessionCategoryPlayback,
                    withOptions = AVAudioSessionCategoryOptionDuckOthers,
                    error = null
                )
                session.setActive(true, error = null)

                val player = AVAudioPlayer(contentsOfURL = url, error = null)
                player.delegate = playerDelegate
                player.prepareToPlay()
                if (player.play()) {
                    activePlayer = player
                    _isSoundPlaying.value = true
                } else {
                    _isSoundPlaying.value = false
                    deactivateSession()
                }
            }.onFailure {
                activePlayer = null
                _isSoundPlaying.value = false
                deactivateSession()
            }
        }
    }

    override fun stopSound() {
        dispatch_async(dispatch_get_main_queue()) {
            stopSoundInternal()
        }
    }

    private fun stopSoundInternal() {
        val current = activePlayer
        activePlayer = null
        runCatching {
            current?.delegate = null
            current?.stop()
        }
        _isSoundPlaying.value = false
        deactivateSession()
    }

    private fun deactivateSession() {
        runCatching {
            AVAudioSession.sharedInstance().setActive(
                active = false,
                withOptions = AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation,
                error = null
            )
        }
    }

    private companion object {
        const val PHASE_CHIME_RESOURCE = "files/chime_phase.wav"
        const val RED_CHIME_RESOURCE = "files/chime_red.wav"
    }
}
