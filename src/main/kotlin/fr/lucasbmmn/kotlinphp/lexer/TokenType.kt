package fr.lucasbmmn.kotlinphp.lexer

/**
 * Defines the classification of tokens recognized by the PHP lexer.
 */
enum class TokenType {
    OPEN_TAG,

    // Delimiters & Punctuation
    LPAREN, RPAREN,          // ( )
    LBRACE, RBRACE,          // { }
    LBRACKET, RBRACKET,      // [ ]
    SEMICOLON, COMMA, COLON, // ; , :
    QUESTION,                // ?

    // Member Access
    ARROW,                   // ->

    // Assignment & Operations
    ASSIGN,                  // =
    PLUS, MINUS, STAR, SLASH, PERCENT,
    DOT,                     // . (string concatenation)

    // Comparisons (Strict)
    EQUAL_STRICT, NOT_EQUAL_STRICT,           // === !==
    LESS, GREATER, LESS_EQUAL, GREATER_EQUAL, // < > <= >=

    // Logical
    BANG,                    // !
    AMPERSAND_AMPERSAND,     // &&
    PIPE_PIPE,               // ||

    // OOP Declarations
    CLASS, INTERFACE, FUNCTION, NEW,
    EXTENDS, IMPLEMENTS,
    PUBLIC, PROTECTED, PRIVATE,

    // Control Flow
    IF, ELSE, ELSEIF, WHILE, RETURN,

    // Built-in Types
    INT, FLOAT, STRING, BOOL, VOID,

    // Literals & Identifiers
    TRUE, FALSE, NULL,
    INT_LITERAL, FLOAT_LITERAL, STRING_LITERAL,
    IDENTIFIER,              // Class names, method names, property names
    VARIABLE,                // Dollar-prefixed variables ($foo, $this)

    // Sentinel
    EOF,
}
