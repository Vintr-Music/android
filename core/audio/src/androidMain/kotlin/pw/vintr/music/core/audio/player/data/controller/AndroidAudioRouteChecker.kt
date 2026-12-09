package pw.vintr.music.core.audio.player.data.controller

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import pw.vintr.music.core.audio.player.domain.controller.AudioRouteChecker

class AndroidAudioRouteChecker(
    context: Context,
) : AudioRouteChecker {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    override fun hasExternalAudioOutput(): Boolean {
        audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).forEach { device ->
            if (
                device.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                device.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                device.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                device.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
            ) {
                return true
            }
        }
        return false
    }
}