package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class BooleanLiteralExpr(
    val value: Boolean,
    override val location: SourceLocation,
) : ExprNode
