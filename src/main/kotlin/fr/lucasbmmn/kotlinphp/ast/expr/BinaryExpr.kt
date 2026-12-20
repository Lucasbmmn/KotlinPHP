package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class BinaryExpr(
    val left: ExprNode,
    val operator: BinaryOperator,
    val right: ExprNode,
    override val location: SourceLocation,
) : ExprNode
