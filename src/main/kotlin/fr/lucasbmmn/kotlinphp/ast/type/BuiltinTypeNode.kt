package fr.lucasbmmn.kotlinphp.ast.type

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class BuiltinTypeNode(
    val kind: Kind,
    override val location: SourceLocation,
) : TypeNode {
    enum class Kind {
        INT,
        FLOAT,
        STRING,
        BOOL,
        VOID,
    }
}