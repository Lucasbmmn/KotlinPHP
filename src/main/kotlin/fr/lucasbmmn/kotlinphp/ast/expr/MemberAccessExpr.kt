package fr.lucasbmmn.kotlinphp.ast.expr

sealed interface MemberAccessExpr : ExprNode {
    val objectExpr: ExprNode
}
