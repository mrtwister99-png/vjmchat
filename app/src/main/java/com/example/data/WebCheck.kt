package com.example.data

/**
 * Kontrola webu - posílá se jako obyčejná chatová zpráva s pevným formátem,
 * takže se synchronizuje přes stávající server bez úprav.
 * Odpověď se na žádost váže přes ID v textu (#123...).
 */
object WebCheck {
    private const val REQUEST_HEAD = "🌐 KONTROLA WEBU #"
    private const val OK_HEAD = "✅ ZKONTROLOVÁNO – vše OK #"
    private const val FIX_HEAD = "❌ ŠPATNĚ – doplnit #"

    data class Request(val id: Long, val name: String, val url: String)
    data class Reply(val requestId: Long, val ok: Boolean, val name: String, val comment: String)

    fun buildRequest(id: Long, name: String, url: String): String =
        "$REQUEST_HEAD$id\n${name.oneLine()}\n${url.oneLine()}"

    fun buildReply(request: Request, ok: Boolean, comment: String): String {
        val head = if (ok) OK_HEAD else FIX_HEAD
        val base = "$head${request.id}\n${request.name}"
        return if (comment.isBlank()) base else "$base\n${comment.trim()}"
    }

    fun parseRequest(content: String): Request? {
        if (!content.startsWith(REQUEST_HEAD)) return null
        val lines = content.removePrefix(REQUEST_HEAD).split("\n")
        val id = lines.getOrNull(0)?.trim()?.toLongOrNull() ?: return null
        val name = lines.getOrNull(1) ?: return null
        val url = lines.getOrNull(2) ?: return null
        return Request(id, name, url)
    }

    fun parseReply(content: String): Reply? {
        val ok = content.startsWith(OK_HEAD)
        if (!ok && !content.startsWith(FIX_HEAD)) return null
        val lines = content.removePrefix(if (ok) OK_HEAD else FIX_HEAD).split("\n")
        val id = lines.getOrNull(0)?.trim()?.toLongOrNull() ?: return null
        val name = lines.getOrNull(1) ?: return null
        return Reply(id, ok, name, lines.drop(2).joinToString("\n"))
    }

    /** Titulek události pro nástěnku a spodní lištu, nebo null pro běžnou zprávu. */
    fun activityTitle(content: String): String? {
        parseRequest(content)?.let { return "Kontrola webu: ${it.name}" }
        parseReply(content)?.let {
            val state = if (it.ok) "✅ vše OK" else "❌ doplnit"
            val comment = if (it.comment.isBlank()) "" else " – ${it.comment.oneLine()}"
            return "$state: ${it.name}$comment"
        }
        return null
    }

    private fun String.oneLine() = replace("\n", " ").trim()
}
