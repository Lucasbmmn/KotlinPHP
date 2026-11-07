package fr.lucasbmmn.kotlinphp.lexer

/**
 * Represents a position within a PHP source code file.
 *
 * @property line The 1-based line number in the source file.
 * @property column The 1-based column number on the line.
 */
data class SourceLocation(
    val line: Int,
    val column: Int,
)
