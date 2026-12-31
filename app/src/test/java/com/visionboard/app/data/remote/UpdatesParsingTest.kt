package com.visionboard.app.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.TimeZone

class UpdatesParsingTest {

    @Test
    fun storyKeepsItsLinkAndScore() {
        val item = parseStory("""{"id":1,"type":"story","title":"A story","url":"https://example.com/a","score":42}""")
        assertEquals(UpdateItem("A story", "42 points", "https://example.com/a"), item)
    }

    @Test
    fun storyWithoutALinkOpensItsDiscussion() {
        val item = parseStory("""{"id":7,"type":"story","title":"Ask HN: why?","score":1}""")
        assertEquals("https://news.ycombinator.com/item?id=7", item?.url)
        assertEquals("1 point", item?.detail)
    }

    @Test
    fun removedOrBrokenStoriesAreSkipped() {
        assertNull(parseStory("null"))
        assertNull(parseStory("""{"id":1,"deleted":true}"""))
        assertNull(parseStory("""{"id":1,"dead":true,"title":"x"}"""))
        assertNull(parseStory("<html>"))
    }

    @Test
    fun articlesShowPlainTitlesAndDates() {
        val items = parseArticles(
            """[{"date":"2026-12-31T11:28:34","link":"https://tech-ish.com/a/",
                "title":{"rendered":"Phones &#038; <em>tablets</em> &#8211; it&#x2019;s &quot;new&quot; &unknown;"}}]"""
        )
        assertEquals(
            listOf(UpdateItem("Phones & tablets – it’s \"new\" &unknown;", "31 Dec 2026", "https://tech-ish.com/a/")),
            items
        )
    }

    @Test
    fun articlesWithoutATitleOrWebLinkAreSkipped() {
        val items = parseArticles(
            """[{"link":"https://tech-ish.com/a/"},
                {"link":"javascript:alert(1)","title":{"rendered":"x"}},
                {"link":"https://tech-ish.com/b/","title":{"rendered":"No date"}}]"""
        )
        assertEquals(listOf(UpdateItem("No date", "tech-ish.com", "https://tech-ish.com/b/")), items)
    }

    @Test
    fun projectsShowStarsAndDescription() {
        val items = parseProjects(
            """{"items":[
                {"full_name":"a/b","description":"Does things","stargazers_count":10,"html_url":"https://github.com/a/b"},
                {"full_name":"c/d","description":null,"stargazers_count":3,"html_url":"https://github.com/c/d"}
            ]}"""
        )
        assertEquals(
            listOf(
                UpdateItem("a/b", "10 stars · Does things", "https://github.com/a/b"),
                UpdateItem("c/d", "3 stars", "https://github.com/c/d")
            ),
            items
        )
    }

    @Test
    fun onlyWebLinksAreKept() {
        assertEquals(
            "https://news.ycombinator.com/item?id=1",
            parseStory("""{"id":1,"title":"x","url":"javascript:alert(1)"}""")?.url
        )
        assertEquals(
            emptyList<UpdateItem>(),
            parseProjects("""{"items":[{"full_name":"a/b","html_url":"file:///etc"}]}""")
        )
    }

    @Test
    fun newProjectsMeansTheLastSevenDays() {
        val previous = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        try {
            // 2026-12-31T12:00:00Z
            assertEquals("2026-12-24", weekBefore(1798718400000L))
        } finally {
            TimeZone.setDefault(previous)
        }
    }
}
