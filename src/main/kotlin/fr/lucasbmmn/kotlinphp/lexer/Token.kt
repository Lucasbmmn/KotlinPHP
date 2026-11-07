package fr.lucasbmmn.kotlinphp.lexer

/**
 * Represents a lexical token produced by the PHP lexer.
 *
 * @property type The classification of the token defined by [TokenType].
 * @property lexeme The raw textual representation of the token as it appears in the source code.
 * @property literal The parsed runtime value for literal tokens (e.g., [Int], [Double], [String]), or `null` if none.
 * @property location The starting [SourceLocation] of the token in the source code.
 */
data class Token(
    val type: TokenType,
    val lexeme: String,
    val literal: Any?,
    val location: SourceLocation,
)
