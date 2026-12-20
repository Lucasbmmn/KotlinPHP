package fr.lucasbmmn.kotlinphp.ast

import fr.lucasbmmn.kotlinphp.ast.decl.TopLevelNode
import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class FileNode(
    val fileName: String,
    val items: List<TopLevelNode>,
    override val location: SourceLocation = SourceLocation(1, 1),
) : AstNode
