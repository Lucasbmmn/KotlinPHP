package fr.lucasbmmn.kotlinphp.ast.stmt

import fr.lucasbmmn.kotlinphp.ast.expr.ExprNode
import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class WhileStmt(
    val condition: ExprNode,
    val body: StmtNode,
    override val location: SourceLocation,
) : StmtNode
