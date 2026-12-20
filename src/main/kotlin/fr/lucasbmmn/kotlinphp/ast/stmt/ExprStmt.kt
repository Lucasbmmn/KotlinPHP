package fr.lucasbmmn.kotlinphp.ast.stmt

import fr.lucasbmmn.kotlinphp.ast.expr.ExprNode
import fr.lucasbmmn.kotlinphp.lexer.SourceLocation

data class ExprStmt(
    val expr: ExprNode,
    override val location: SourceLocation,
) : StmtNode
