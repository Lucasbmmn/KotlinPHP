package fr.lucasbmmn.kotlinphp.ast.stmt

import fr.lucasbmmn.kotlinphp.ast.expr.ExprNode
import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class IfStmt(
    val condition: ExprNode,
    val thenStmt: StmtNode,
    val elseStmt: StmtNode?,
    override val location: SourceLocation,
) : StmtNode
