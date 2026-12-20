package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class FunctionCallExpr(
    val functionName: String,
    val arguments: List<ExprNode>,
    override val location: SourceLocation,
) : ExprNode
