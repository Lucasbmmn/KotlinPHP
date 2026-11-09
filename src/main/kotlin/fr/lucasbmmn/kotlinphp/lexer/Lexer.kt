package fr.lucasbmmn.kotlinphp.lexer

private const val EOF = '\u0000'

private val KEYWORDS = mapOf(
    "class" to TokenType.CLASS,
    "interface" to TokenType.INTERFACE,
    "function" to TokenType.FUNCTION,
    "new" to TokenType.NEW,
    "extends" to TokenType.EXTENDS,
    "implements" to TokenType.IMPLEMENTS,
    "public" to TokenType.PUBLIC,
    "protected" to TokenType.PROTECTED,
    "private" to TokenType.PRIVATE,
    "if" to TokenType.IF,
    "else" to TokenType.ELSE,
    "elseif" to TokenType.ELSEIF,
    "while" to TokenType.WHILE,
    "return" to TokenType.RETURN,
    "int" to TokenType.INT,
    "float" to TokenType.FLOAT,
    "string" to TokenType.STRING,
    "bool" to TokenType.BOOL,
    "void" to TokenType.VOID,
    "true" to TokenType.TRUE,
    "false" to TokenType.FALSE,
    "null" to TokenType.NULL,
)

/**
 * Lexical analyzer (tokenizer) for PHP source code.
 *
 * Scans a PHP source string character by character and converts it into a list of [Token]s.
 * Tracks source positions using [SourceLocation], recording 1-based line and column information
 * for every token. Syntax or character errors encountered during lexical analysis are collected
 * in [errors] rather than terminating tokenization prematurely.
 *
 * @property source The raw PHP source code to tokenize.
 */
class Lexer(private val source: String) {
    private var start: Int = 0
    private var current: Int = 0
    private var line: Int = 1
    private var column: Int = 1
    private var startLine: Int = 1
    private var startColumn: Int = 1

    private val tokens = mutableListOf<Token>()
    private val _errors = mutableListOf<LexerError>()

    /**
     * The list of [LexerError]s encountered during tokenization.
     */
    val errors: List<LexerError>
        get() = _errors

    /**
     * Scans the entire source code and returns the complete list of produced [Token]s.
     *
     * Iterates through the input until all characters are consumed, then appends a terminating
     * [TokenType.EOF] token. Any lexical errors encountered during scanning are recorded in [errors].
     *
     * @return The ordered list of scanned [Token] instances ending with a [TokenType.EOF] token.
     */
    fun scanTokens(): List<Token> {
        while (!isAtEnd()) {
            scanToken()
        }

        tokens.add(
            Token(TokenType.EOF, "", null, SourceLocation(line, column))
        )

        return tokens
    }

    /**
     * Dispatches scanning for the next token based on the current character.
     */
    private fun scanToken() {
        start = current
        startLine = line
        startColumn = column
        when (val char = advance()) {
            // Delimiters & Single-character operators
            '(' -> addToken(TokenType.LPAREN)
            ')' -> addToken(TokenType.RPAREN)
            '{' -> addToken(TokenType.LBRACE)
            '}' -> addToken(TokenType.RBRACE)
            '[' -> addToken(TokenType.LBRACKET)
            ']' -> addToken(TokenType.RBRACKET)
            ';' -> addToken(TokenType.SEMICOLON)
            ',' -> addToken(TokenType.COMMA)
            ':' -> addToken(TokenType.COLON)
            '+' -> addToken(TokenType.PLUS)
            '*' -> addToken(TokenType.STAR)
            '%' -> addToken(TokenType.PERCENT)
            '.' -> addToken(TokenType.DOT)
            '?' -> addToken(TokenType.QUESTION)

            // Lookahead operators
            '-' -> if (match('>')) addToken(TokenType.ARROW) else addToken(TokenType.MINUS)
            '>' -> if (match('=')) addToken(TokenType.GREATER_EQUAL) else addToken(TokenType.GREATER)
            '<' -> handleLess() // <, <=, or <?php

            // Multi-level operators
            '=' -> handleEquals()
            '!' -> handleExclamation()

            // Logic & Comments
            '&' -> if (match('&')) addToken(TokenType.AMPERSAND_AMPERSAND) else error("Single '&' is not supported.")
            '|' -> if (match('|')) addToken(TokenType.PIPE_PIPE) else error("Single '|' is not supported.")
            '/' -> handleSlash()
            '#' -> skipLineComment()

            // Whitespace (no tokens emitted)
            ' ', '\r', '\t', '\n' -> Unit

            // Multi-character routines
            '"', '\'' -> scanString(quoteChar = char)
            '$' -> scanVariable()
            in '0'..'9' -> scanNumber()
            in 'a'..'z', in 'A'..'Z', '_' -> scanIdentifier()

            else -> error("Unexpected character: '$char'")
        }
    }

    /**
     * Scans an identifier or keyword, matching against [KEYWORDS] case-insensitively.
     */
    private fun scanIdentifier() {
        while (peek().isLetterOrDigit() || peek() == '_') {
            advance()
        }

        val lexeme = source.substring(start, current)
        val tokenType = KEYWORDS[lexeme.lowercase()] ?: TokenType.IDENTIFIER
        addToken(tokenType)
    }

    /**
     * Scans a PHP variable name starting with `$` followed by an identifier.
     */
    private fun scanVariable() {
        if (peek().isLetter() || peek() == '_') {
            while (peek().isLetterOrDigit() || peek() == '_') {
                advance()
            }
            addToken(TokenType.VARIABLE)
        } else {
            error("Invalid variable name: must start with a letter or underscore")
        }
    }

    /**
     * Scans an integer or floating-point numeric literal.
     */
    private fun scanNumber() {
        while (peek().isDigit()) {
            advance()
        }

        val isFloat = peek() == '.' && peekNext().isDigit()
        if (isFloat) {
            advance()
            while (peek().isDigit()) {
                advance()
            }
        }

        val lexeme = source.substring(start, current)

        if (isFloat) {
            val value = lexeme.toDoubleOrNull()
            if (value != null) {
                addToken(TokenType.FLOAT_LITERAL, value)
            } else {
                error("Invalid floating-point literal: $lexeme")
            }
        } else {
            val value = lexeme.toLongOrNull()
            if (value != null) {
                addToken(TokenType.INT_LITERAL, value)
            } else {
                error("Integer literal out of range: $lexeme")
            }
        }
    }

    /**
     * Scans a string literal enclosed by [quoteChar], processing supported escape sequences.
     */
    private fun scanString(quoteChar: Char) {
        val stringBuilder = StringBuilder()
        while (!isAtEnd() && peek() != quoteChar) {
            if (match('\\')) {
                if (!isAtEnd()) {
                    stringBuilder.append(resolveEscapeSequence(quoteChar, advance()))
                }
            } else {
                stringBuilder.append(advance())
            }
        }

        if (isAtEnd()) {
            error("Unterminated string")
        } else {
            advance()
            addToken(TokenType.STRING_LITERAL, stringBuilder.toString())
        }
    }

    /**
     * Resolves an escaped character following a backslash according to the enclosing [quoteChar].
     *
     * In single-quoted strings, only escaped single quotes and backslashes are resolved; all other
     * escape combinations retain their backslash. In double-quoted strings, common escape sequences
     * (`\n`, `\r`, `\t`, `\"`, `\$`, `\\`) are resolved.
     */
    private fun resolveEscapeSequence(quoteChar: Char, char: Char): String =
        if (quoteChar == '\'') {
            when (char) {
                '\'', '\\' -> "$char"
                else -> "\\$char"
            }
        } else {
            when (char) {
                'n' -> "\n"
                'r' -> "\r"
                't' -> "\t"
                '\\', '"', '$' -> "$char"
                else -> "\\$char"
            }
        }

    /**
     * Handles tokens beginning with `<`: `<`, `<=`, or the opening tag `<?php`.
     */
    private fun handleLess() {
        when {
            match('?') -> {
                if (match('p') && match('h') && match('p')) {
                    addToken(TokenType.OPEN_TAG)
                } else {
                    error("Expected '<?php'")
                }
            }
            match('=') -> addToken(TokenType.LESS_EQUAL)
            else -> addToken(TokenType.LESS)
        }
    }

    /**
     * Handles tokens beginning with `=`: assignment `=` or strict equality `===`.
     * Loose equality `==` is disallowed.
     */
    private fun handleEquals() {
        if (match('=')) {
            if (match('=')) {
                addToken(TokenType.EQUAL_STRICT)
            } else {
                error("Loose equality '==' is not supported. Use strict equality '===' instead.")
            }
        } else {
            addToken(TokenType.ASSIGN)
        }
    }

    /**
     * Handles tokens beginning with `!`: logical not `!` or strict inequality `!==`.
     * Loose inequality `!=` is disallowed.
     */
    private fun handleExclamation() {
        if (match('=')) {
            if (match('=')) {
                addToken(TokenType.NOT_EQUAL_STRICT)
            } else {
                error("Loose inequality '!=' is not supported. Use strict inequality '!==' instead.")
            }
        } else {
            addToken(TokenType.BANG)
        }
    }

    /**
     * Handles tokens beginning with `/`: line comments (`//`), block comments, or division (`/`).
     */
    private fun handleSlash() {
        when {
            match('/') -> skipLineComment()
            match('*') -> skipBlockComment()
            else -> addToken(TokenType.SLASH)
        }
    }

    /**
     * Skips characters until a newline character or end of source is reached.
     */
    private fun skipLineComment() {
        while (peek() != '\n' && !isAtEnd()) {
            advance()
        }
    }

    /**
     * Skips characters until a closing block comment delimiter is reached.
     */
    private fun skipBlockComment() {
        while (!isAtEnd() && !(peek() == '*' && peekNext() == '/')) {
            advance()
        }

        if (isAtEnd()) {
            error("Unterminated block comment")
        } else {
            advance()
            advance()
        }
    }

    /**
     * Emits a token of the specified [type] and optional [literal] value using current token bounds.
     */
    private fun addToken(type: TokenType, literal: Any? = null) {
        val lexeme = source.substring(start, current)
        val location = SourceLocation(startLine, startColumn)
        tokens.add(Token(type, lexeme, literal, location))
    }

    /**
     * Returns true if all characters in the source have been consumed.
     */
    private fun isAtEnd(): Boolean = current >= source.length

    /**
     * Returns the character at [current] position without advancing, or [EOF] if at the end.
     */
    private fun peek(): Char = if (isAtEnd()) EOF else source[current]

    /**
     * Returns the character after [current] position without advancing, or [EOF] if past the end.
     */
    private fun peekNext(): Char = if (current + 1 >= source.length) EOF else source[current + 1]

    /**
     * Consumes and returns the character at [current], updating the line and column counters.
     */
    private fun advance(): Char {
        if (isAtEnd()) return EOF
        val char = source[current++]
        if (char == '\n') {
            line++
            column = 1
        } else {
            column++
        }
        return char
    }

    /**
     * Consumes the character at [current] if it matches [expected].
     */
    private fun match(expected: Char): Boolean {
        if (isAtEnd() || source[current] != expected) return false
        advance()
        return true
    }

    /**
     * Appends a new [LexerError] at the start position of the current token.
     */
    private fun error(message: String) {
        _errors.add(LexerError(message, SourceLocation(startLine, startColumn)))
    }
}
