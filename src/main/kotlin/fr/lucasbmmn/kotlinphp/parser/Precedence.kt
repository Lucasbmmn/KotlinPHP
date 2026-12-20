package fr.lucasbmmn.kotlinphp.parser

enum class Precedence {
    NONE,
    ASSIGN,
    OR,
    AND,
    EQUALITY,
    COMPARISON,
    TERM,
    FACTOR,
    UNARY,
    CALL,
}
