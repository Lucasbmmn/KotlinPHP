package fr.lucasbmmn.kotlinphp.ast.expr

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class PropertyAccessExpr(
    override val objectExpr: ExprNode,
    val propertyName: String,
    override val location: SourceLocation,
) : MemberAccessExpr
