package fr.lucasbmmn.kotlinphp.ast.decl

import fr.lucasbmmn.kotlinphp.ast.expr.ExprNode
import fr.lucasbmmn.kotlinphp.ast.type.TypeNode
import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class PropertyDecl(
    val visibility: Visibility,
    val type: TypeNode,
    val name: String,
    val initializer: ExprNode?,
    override val location: SourceLocation,
) : ClassMemberNode
