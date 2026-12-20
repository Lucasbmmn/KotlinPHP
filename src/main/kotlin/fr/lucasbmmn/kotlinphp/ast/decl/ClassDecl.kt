package fr.lucasbmmn.kotlinphp.ast.decl

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class ClassDecl(
    val name: String,
    val members: List<ClassMemberNode>,
    override val location: SourceLocation,
) : TopLevelNode {
    val properties: List<PropertyDecl> = members.filterIsInstance<PropertyDecl>()
    val methods: List<MethodDecl> = members.filterIsInstance<MethodDecl>()
}
