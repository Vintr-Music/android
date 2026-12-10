package pw.vintr.music.search.presentation.model

import pw.vintr.music.core.domain.library.model.search.SearchContent
import pw.vintr.music.core.presentation.base.BaseScreenState

sealed interface SearchContentState : BaseScreenState<SearchContent> {
    data class QueryHistory(val queries: List<String>) : SearchContentState
}
