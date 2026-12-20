package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class UnaryExpr(
    val operator: UnaryOperator,
    val expr: ExprNode,
    override val location: SourceLocation,
) : ExprNode
