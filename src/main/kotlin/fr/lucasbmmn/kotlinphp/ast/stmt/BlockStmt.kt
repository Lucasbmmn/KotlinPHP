package fr.lucasbmmn.kotlinphp.ast.stmt

import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class BlockStmt(
    val statements: List<StmtNode>,
    override val location: SourceLocation,
) : StmtNode
