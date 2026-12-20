package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class StringLiteralExpr(
    val value: String,
    override val location: SourceLocation,
) : ExprNode
