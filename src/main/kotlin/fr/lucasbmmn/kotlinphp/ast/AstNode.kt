package fr.lucasbmmn.kotlinphp.ast

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

interface AstNode {
    val location: SourceLocation
}
