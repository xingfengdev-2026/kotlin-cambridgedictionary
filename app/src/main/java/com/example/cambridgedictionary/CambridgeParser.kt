package com.example.cambridgedictionary

import org.jsoup.Jsoup

class CambridgeParser {

    fun parse(html: String): DictionaryEntry? {
        val doc = Jsoup.parse(html, BASE_URL)

        val word = doc.selectFirst(".pos-header .headword .hw")?.text()?.trim().orEmpty()
        if (word.isBlank()) return null

        val ukIpa = doc.selectFirst(".pos-header .uk.dpron-i .ipa.dipa")?.text()?.trim()
        val usIpa = doc.selectFirst(".pos-header .us.dpron-i .ipa.dipa")?.text()?.trim()
        val ukAudio = absoluteUrl(doc.selectFirst(".pos-header .uk.dpron-i audio source[type=audio/mpeg]")?.attr("src"))
        val usAudio = absoluteUrl(doc.selectFirst(".pos-header .us.dpron-i audio source[type=audio/mpeg]")?.attr("src"))

        val senses = doc.select(".entry-body .entry-body__el .pos-body .pr.dsense").mapNotNull { sense ->
            val english = sense.selectFirst(
                ".sense-body.dsense_b > .def-block.ddef_block > .ddef_h > .def.ddef_d.db"
            )?.text()?.trim().orEmpty()
            if (english.isBlank()) return@mapNotNull null

            val chinese = sense.selectFirst(
                ".sense-body.dsense_b > .def-block.ddef_block > .def-body.ddef_b > span.trans.dtrans.dtrans-se.break-cj[lang=zh-Hant]:not(.hdb)"
            )?.text()?.trim()

            val examples = sense.select(
                ".sense-body.dsense_b > .def-block.ddef_block > .def-body.ddef_b > .examp.dexamp"
            ).mapNotNull { example ->
                val en = example.selectFirst(".eg.deg")?.text()?.trim().orEmpty()
                if (en.isBlank()) return@mapNotNull null
                val zh = example.selectFirst(".trans.dtrans.dtrans-se.hdb[lang=zh-Hant]")?.text()?.trim()
                DictionaryExample(en, zh)
            }

            DictionarySense(english, chinese, examples)
        }.distinctBy { "${it.englishDefinition}|${it.chineseDefinition}" }

        val corpusExamples = doc.select(".dataset[data-id=examples] .deg")
            .map { it.text().trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(6)

        return DictionaryEntry(
            word = word,
            ukIpa = ukIpa,
            usIpa = usIpa,
            ukAudioUrl = ukAudio,
            usAudioUrl = usAudio,
            senses = senses,
            examples = corpusExamples
        )
    }

    private fun absoluteUrl(url: String?): String? {
        if (url.isNullOrBlank()) return null
        return if (url.startsWith("http://") || url.startsWith("https://")) url else BASE_URL.removeSuffix("/") + url
    }

    companion object {
        private const val BASE_URL = "https://dictionary.cambridge.org"
    }
}
