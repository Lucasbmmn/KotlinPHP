package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class MethodCallExpr(
    override val objectExpr: ExprNode,
    val methodName: String,
    val arguments: List<ExprNode>,
    override val location: SourceLocation,
) : MemberAccessExpr
