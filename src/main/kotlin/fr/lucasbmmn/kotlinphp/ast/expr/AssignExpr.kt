package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class AssignExpr(
    val leftExpr: ExprNode,
    val rightExpr: ExprNode,
    override val location: SourceLocation,
) : ExprNode
