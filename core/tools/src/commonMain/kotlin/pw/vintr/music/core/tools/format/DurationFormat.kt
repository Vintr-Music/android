package pw.vintr.music.core.tools.format

object DurationFormat {

    fun formatSeconds(seconds: Long): String {
        val secMilSec = 1000L
        val minMilSec = 60 * secMilSec
        val hourMilSec = 60 * minMilSec
        val dayMilSec = 24 * hourMilSec
        val millis = seconds * secMilSec

        val days = (millis / dayMilSec).toInt()
        val hours = (millis % dayMilSec / hourMilSec).toInt()
        val minutes = (millis % dayMilSec % hourMilSec / minMilSec).toInt()
        val secs = (millis % dayMilSec % hourMilSec % minMilSec / secMilSec).toInt()

        fun pad(value: Int) = value.toString().padStart(2, '0')

        return when {
            days > 0 -> "$days:${pad(hours)}:${pad(minutes)}:${pad(secs)}"
            hours > 0 -> "$hours:${pad(minutes)}:${pad(secs)}"
            minutes > 0 -> "$minutes:${pad(secs)}"
            else -> "0:${pad(secs)}"
        }
    }
}
