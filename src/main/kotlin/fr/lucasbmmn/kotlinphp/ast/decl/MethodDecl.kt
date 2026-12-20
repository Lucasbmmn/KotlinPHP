package fr.lucasbmmn.kotlinphp.ast.decl

import fr.lucasbmmn.kotlinphp.ast.stmt.BlockStmt
import fr.lucasbmmn.kotlinphp.ast.type.TypeNode
import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class MethodDecl(
    val visibility: Visibility,
    val name: String,
    val parameters: List<ParameterNode>,
    val returnType: TypeNode,
    val body: BlockStmt,
    override val location: SourceLocation,
) : ClassMemberNode
