package fr.lucasbmmn.kotlinphp.ast.expr

enum class BinaryOperator {
    ADD, SUBTRACT, MULTIPLY, DIVIDE, MODULO,
    CONCAT,
    EQUAL, NOT_EQUAL,
    LESS_THAN, GREATER_THAN, LESS_EQUAL, GREATER_EQUAL,
    AND, OR,
}
