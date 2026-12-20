package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class VariableExpr(
    val variableName: String,
    override val location: SourceLocation,
) : ExprNode
