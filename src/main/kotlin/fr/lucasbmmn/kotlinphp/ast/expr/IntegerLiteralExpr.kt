package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class IntegerLiteralExpr(
    val value: Long,
    override val location: SourceLocation,
) : ExprNode
