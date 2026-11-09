package fr.lucasbmmn.kotlinphp.lexer

/**
 * Represents a lexical error encountered during the tokenization of PHP source code.
 *
 * @property message A descriptive message explaining the lexical error.
 * @property location The [SourceLocation] in the source code where the error occurred.
 */
data class LexerError(
    val message: String,
    val location: SourceLocation,
)
