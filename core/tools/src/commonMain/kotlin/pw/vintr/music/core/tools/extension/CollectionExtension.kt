package pw.vintr.music.core.tools.extension

fun <T : Any> List<T>.updateItem(
    index: Int,
    mutation: (T) -> T,
) = toMutableList().also { list ->
    if (index in list.indices) {
        list[index] = mutation(list[index])
    }
}

fun <T : Any> List<T>.reorder(from: Int, to: Int) = toMutableList()
    .apply { add(to, removeAt(from)) }
