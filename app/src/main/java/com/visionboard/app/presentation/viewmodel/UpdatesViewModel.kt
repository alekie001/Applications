package com.visionboard.app.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.visionboard.app.data.local.UpdatesCache
import com.visionboard.app.data.remote.UpdateItem
import com.visionboard.app.data.remote.UpdatesRemote
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import javax.inject.Inject

data class Feed(
    val items: List<UpdateItem> = emptyList(),
    val loading: Boolean = false,
    val failed: Boolean = false
)

@HiltViewModel
class UpdatesViewModel @Inject constructor(
    private val remote: UpdatesRemote,
    private val cache: UpdatesCache
) : ViewModel() {

    var articles by mutableStateOf(Feed(cache.load(ARTICLES)))
        private set
    var stories by mutableStateOf(Feed(cache.load(STORIES)))
        private set
    var projects by mutableStateOf(Feed(cache.load(PROJECTS)))
        private set

    init {
        refresh()
    }

    /** Fetches every feed. Each one succeeds or fails on its own. */
    fun refresh() {
        if (!articles.loading) load(ARTICLES, remote::techIshArticles, { articles }, { articles = it })
        if (!stories.loading) load(STORIES, remote::topStories, { stories }, { stories = it })
        if (!projects.loading) load(PROJECTS, remote::newProjects, { projects }, { projects = it })
    }

    private fun load(
        name: String,
        fetch: suspend () -> List<UpdateItem>,
        current: () -> Feed,
        show: (Feed) -> Unit
    ) {
        show(current().copy(loading = true, failed = false))
        viewModelScope.launch {
            try {
                val items = fetch()
                cache.save(name, items)
                show(Feed(items))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Keep showing what was saved last time.
                show(current().copy(loading = false, failed = true))
            }
        }
    }

    private companion object {
        const val ARTICLES = "articles"
        const val STORIES = "stories"
        const val PROJECTS = "projects"
    }
}
