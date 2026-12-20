package fr.lucasbmmn.kotlinphp.ast.decl

import fr.lucasbmmn.kotlinphp.ast.AstNode
import fr.lucasbmmn.kotlinphp.ast.expr.ExprNode
import fr.lucasbmmn.kotlinphp.ast.type.TypeNode
import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class ParameterNode(
    val type: TypeNode,
    val name: String,
    val defaultValue: ExprNode?,
    override val location: SourceLocation,
) : AstNode
