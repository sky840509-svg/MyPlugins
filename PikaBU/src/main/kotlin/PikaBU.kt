package com.cloudstream.providers.pikahd

import org.cloudstream.models.*
import org.cloudstream.plugin.MainPlugin
import org.cloudstream.utils.app
import org.cloudstream.utils.parse.parseJsoup

class PikaBU : MainPlugin() {
    override val name = "PikaHD"
    override val id = 999
    override val mainUrl = "https://new.pikahd.co"
    override val lang = listOf("en")
    override val requiresDownload = true

    override suspend fun search(query: String, page: Int, loadMore: Boolean): List<MovieResponse> {
        val url = "$mainUrl/?s=${query.replace(" ", "+")}"
        val doc = app.get(url).parseJsoup()
        val results = mutableListOf<MovieResponse>()
        doc.select("a").forEach { a ->
            val name = a.text()
            val href = a.attr("href")
            if (name.isNotBlank() && href.isNotBlank() && !href.contains("search")) {
                val poster = a.selectFirst("img")?.attr("src") ?: ""
                results.add(MovieResponse(name = name, url = href, posterUrl = poster))
            }
        }
        return results
    }

    override suspend fun load(url: String): LoadResponse {
        val doc = app.get(url).parseJsoup()
        val name = doc.selectFirst("h1")?.text() ?: "Unknown"
        val poster = doc.selectFirst("img")?.attr("src") ?: ""
        return LoadResponse(
            name = name,
            url = url,
            posterUrl = poster,
            type = MovieType.TV
        )
    }

    override suspend fun getStream(url: String, quality: String): StreamExtractor? {
        val doc = app.get(url).parseJsoup()
        val videoUrl = doc.select("a").firstNotNullOfOrNull { a ->
            val href = a.attr("href")
            if (href.contains("googleusercontent") || href.contains("video-downloads")) href else null
        }
        return if (videoUrl != null) {
            StreamExtractor(
                name = "PikaHD",
                url = videoUrl,
                quality = quality
            )
        } else null
    }
}   
