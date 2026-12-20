package fr.lucasbmmn.kotlinphp.ast.stmt

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class EmptyStmt(
    override val location: SourceLocation,
) : StmtNode
