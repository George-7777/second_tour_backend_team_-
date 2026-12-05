package ru.nto.team

// TODO: normalization, strict date parsing and collecting all available field errors.
object RequestValidation {
    val regexCode = Regex("""^[A-Za-z0-9]{4}$""")

    fun isValidCode(code: String?) : Boolean = code != null && regexCode.matches(code)
}
