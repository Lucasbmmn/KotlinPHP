package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class NullLiteralExpr(
    override val location: SourceLocation,
) : ExprNode
