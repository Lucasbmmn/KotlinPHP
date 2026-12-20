package fr.lucasbmmn.kotlinphp.ast.type

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class NullableTypeNode(
    val type: TypeNode,
    override val location: SourceLocation,
) : TypeNode
