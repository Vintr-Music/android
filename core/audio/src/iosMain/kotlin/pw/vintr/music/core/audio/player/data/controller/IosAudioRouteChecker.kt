package pw.vintr.music.core.audio.player.data.controller

import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionPortDescription
import platform.AVFAudio.AVAudioSessionPortBluetoothA2DP
import platform.AVFAudio.AVAudioSessionPortBluetoothHFP
import platform.AVFAudio.AVAudioSessionPortBluetoothLE
import platform.AVFAudio.AVAudioSessionPortHeadphones
import platform.AVFAudio.AVAudioSessionPortUSBAudio
import pw.vintr.music.core.audio.player.domain.controller.AudioRouteChecker

class IosAudioRouteChecker : AudioRouteChecker {

    override fun hasExternalAudioOutput(): Boolean {
        val outputs = AVAudioSession.sharedInstance().currentRoute.outputs
        for (index in 0 until outputs.size.toInt()) {
            val port = outputs[index] as? AVAudioSessionPortDescription ?: continue
            when (port.portType) {
                AVAudioSessionPortHeadphones,
                AVAudioSessionPortBluetoothA2DP,
                AVAudioSessionPortBluetoothHFP,
                AVAudioSessionPortBluetoothLE,
                AVAudioSessionPortUSBAudio,
                -> return true
            }
        }
        return false
    }
}