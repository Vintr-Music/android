package pw.vintr.music.search.data.mapper

import pw.vintr.music.core.database.cacheDomain.search.entity.SearchHistoryCacheObject

fun SearchHistoryCacheObject.toQueries(): List<String> = queries
