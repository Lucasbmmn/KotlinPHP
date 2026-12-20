package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class ThisExpr(
    override val location: SourceLocation,
) : ExprNode
