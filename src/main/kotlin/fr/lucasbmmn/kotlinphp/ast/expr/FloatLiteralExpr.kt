package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class FloatLiteralExpr(
    val value: Double,
    override val location: SourceLocation,
) : ExprNode
