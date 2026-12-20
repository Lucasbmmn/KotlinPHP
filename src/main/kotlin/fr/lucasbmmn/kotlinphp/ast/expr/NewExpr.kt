package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class NewExpr(
    val className: String,
    val arguments: List<ExprNode>,
    override val location: SourceLocation,
) : ExprNode
