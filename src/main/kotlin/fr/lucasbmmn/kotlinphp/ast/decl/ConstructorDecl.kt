package fr.lucasbmmn.kotlinphp.ast.decl

import fr.lucasbmmn.kotlinphp.ast.stmt.BlockStmt
import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class ConstructorDecl(
    val visibility: Visibility,
    val parameters: List<ParameterNode>,
    val body: BlockStmt,
    override val location: SourceLocation,
) : ClassMemberNode
