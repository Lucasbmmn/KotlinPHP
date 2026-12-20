package fr.lucasbmmn.kotlinphp.parser

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

class ParseException(
    message: String,
    val location: SourceLocation,
) : RuntimeException("$message at line ${location.line}, column ${location.column}")
