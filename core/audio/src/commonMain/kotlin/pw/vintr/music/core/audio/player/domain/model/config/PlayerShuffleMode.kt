package pw.vintr.music.core.audio.player.domain.model.config

enum class PlayerShuffleMode(val code: Int) {
    OFF(code = 0),
    ON(code = 1);

    companion object {
        fun getByCode(code: Int) = entries.find { it.code == code } ?: OFF
    }
}