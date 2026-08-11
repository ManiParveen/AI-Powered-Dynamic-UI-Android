fun main() {
    val texts = listOf(
        "Here is the JSON: ```json\n{\"key\": \"value\"}\n```",
        "```{\"key\": \"value\"}```",
        "Some text before { \"key\": \"value\" } some text after",
        "{\"key\": \"value\"}",
        "Markdown with text: \n```json\n{\n  \"a\": 1\n}\n```\nHope this helps!"
    )

    texts.forEach { text ->
        println("INPUT: $text")
        println("EXTRACTED: ${extractJson(text)}")
        println("---")
    }
}

fun extractJson(text: String): String {
    // 1. Try to find content within triple backticks
    val markdownRegex = Regex("```(?:json)?\\s*([\\s\\S]*?)\\s*```", RegexOption.IGNORE_CASE)
    val match = markdownRegex.find(text)
    if (match != null) {
        return match.groupValues[1].trim()
    }

    // 2. Fallback: Find the first { and last }
    val start = text.indexOf('{')
    val end = text.lastIndexOf('}')
    if (start != -1 && end != -1 && end > start) {
        return text.substring(start, end + 1).trim()
    }

    return text.trim()
}
