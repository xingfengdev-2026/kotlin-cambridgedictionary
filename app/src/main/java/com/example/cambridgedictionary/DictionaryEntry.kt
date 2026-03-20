package com.example.cambridgedictionary

data class DictionaryEntry(
    val word: String,
    val ukIpa: String?,
    val usIpa: String?,
    val ukAudioUrl: String?,
    val usAudioUrl: String?,
    val senses: List<DictionarySense>,
    val examples: List<String>
)

data class DictionarySense(
    val englishDefinition: String,
    val chineseDefinition: String?,
    val examples: List<DictionaryExample>
)

data class DictionaryExample(
    val english: String,
    val chinese: String?
)
