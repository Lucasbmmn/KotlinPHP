package fr.lucasbmmn.kotlinphp.ast.type

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class NamedTypeNode(
    val name: String,
    override val location: SourceLocation,
) : TypeNode
