package fr.lucasbmmn.kotlinphp.lexer

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Test suite for [Lexer], validating token recognition, source location tracking,
 * literal parsing, comment handling, and lexical error reporting.
 */
class LexerTest {

    // ==========================================
    // Integration / Smoke Test
    // ==========================================

    @Test
    fun `scan complete valid php snippet covering all core tokens`() {
        val source = """
            <?php
            // Single-line comment
            # Another comment
            /* Multi-line
               comment */
            class Calculator extends AbstractCalculator implements CalculatorInterface {
                private int ${'$'}total = 0;
                private ?string ${'$'}label;

                public function __construct(int ${'$'}initial, ?string ${'$'}label) {
                    ${'$'}this->total = ${'$'}initial;
                    ${'$'}this->label = ${'$'}label;
                }

                public function compute(int ${'$'}a, float ${'$'}b): float {
                    if (${'$'}a > 0 && ${'$'}b <= 10.5) {
                        return ${'$'}a * ${'$'}b + (${'$'}this->total % 2) - 1.0;
                    } elseif (${'$'}a === 0 || !false) {
                        return 0.0;
                    } else {
                        return -1.0;
                    }
                }
            }
        """.trimIndent()

        val lexer = Lexer(source)
        val tokens = lexer.scanTokens()

        assertTrue(lexer.errors.isEmpty(), "Lexer should not produce errors on valid source: ${lexer.errors}")

        val expectedTypes = listOf(
            TokenType.OPEN_TAG,
            TokenType.CLASS, TokenType.IDENTIFIER, TokenType.EXTENDS, TokenType.IDENTIFIER, TokenType.IMPLEMENTS, TokenType.IDENTIFIER, TokenType.LBRACE,
            TokenType.PRIVATE, TokenType.INT, TokenType.VARIABLE, TokenType.ASSIGN, TokenType.INT_LITERAL, TokenType.SEMICOLON,
            TokenType.PRIVATE, TokenType.QUESTION, TokenType.STRING, TokenType.VARIABLE, TokenType.SEMICOLON,

            TokenType.PUBLIC, TokenType.FUNCTION, TokenType.IDENTIFIER, TokenType.LPAREN,
            TokenType.INT, TokenType.VARIABLE, TokenType.COMMA,
            TokenType.QUESTION, TokenType.STRING, TokenType.VARIABLE,
            TokenType.RPAREN, TokenType.LBRACE,
            TokenType.VARIABLE, TokenType.ARROW, TokenType.IDENTIFIER, TokenType.ASSIGN, TokenType.VARIABLE, TokenType.SEMICOLON,
            TokenType.VARIABLE, TokenType.ARROW, TokenType.IDENTIFIER, TokenType.ASSIGN, TokenType.VARIABLE, TokenType.SEMICOLON,
            TokenType.RBRACE,

            TokenType.PUBLIC, TokenType.FUNCTION, TokenType.IDENTIFIER, TokenType.LPAREN,
            TokenType.INT, TokenType.VARIABLE, TokenType.COMMA,
            TokenType.FLOAT, TokenType.VARIABLE,
            TokenType.RPAREN, TokenType.COLON, TokenType.FLOAT, TokenType.LBRACE,

            TokenType.IF, TokenType.LPAREN,
            TokenType.VARIABLE, TokenType.GREATER, TokenType.INT_LITERAL,
            TokenType.AMPERSAND_AMPERSAND,
            TokenType.VARIABLE, TokenType.LESS_EQUAL, TokenType.FLOAT_LITERAL,
            TokenType.RPAREN, TokenType.LBRACE,
            TokenType.RETURN, TokenType.VARIABLE, TokenType.STAR, TokenType.VARIABLE, TokenType.PLUS,
            TokenType.LPAREN, TokenType.VARIABLE, TokenType.ARROW, TokenType.IDENTIFIER, TokenType.PERCENT, TokenType.INT_LITERAL, TokenType.RPAREN,
            TokenType.MINUS, TokenType.FLOAT_LITERAL, TokenType.SEMICOLON,
            TokenType.RBRACE,

            TokenType.ELSEIF, TokenType.LPAREN,
            TokenType.VARIABLE, TokenType.EQUAL_STRICT, TokenType.INT_LITERAL,
            TokenType.PIPE_PIPE,
            TokenType.BANG, TokenType.FALSE,
            TokenType.RPAREN, TokenType.LBRACE,
            TokenType.RETURN, TokenType.FLOAT_LITERAL, TokenType.SEMICOLON,
            TokenType.RBRACE,

            TokenType.ELSE, TokenType.LBRACE,
            TokenType.RETURN, TokenType.MINUS, TokenType.FLOAT_LITERAL, TokenType.SEMICOLON,
            TokenType.RBRACE,
            TokenType.RBRACE,
            TokenType.RBRACE,
            TokenType.EOF
        )

        assertEquals(expectedTypes, tokens.map { it.type })
    }

    // ==========================================
    // Granular Token & Keyword Tests
    // ==========================================

    @Test
    fun `scan empty source and whitespace-only source`() {
        val emptyTokens = Lexer("").scanTokens()
        assertEquals(listOf(TokenType.EOF), emptyTokens.map { it.type })
        assertEquals(SourceLocation(1, 1), emptyTokens.first().location)

        val whitespaceTokens = Lexer("   \t \r\n   ").scanTokens()
        assertEquals(listOf(TokenType.EOF), whitespaceTokens.map { it.type })
    }

    @Test
    fun `scan all keywords and verify case insensitivity`() {
        val lowercaseKeywords = listOf(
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

        for ((word, expectedType) in lowercaseKeywords) {
            val lexerLower = Lexer(word)
            val tokensLower = lexerLower.scanTokens()
            assertTrue(lexerLower.errors.isEmpty(), "Error scanning keyword: $word")
            assertEquals(expectedType, tokensLower.first().type)

            // Verify case insensitivity (PHP keywords are case-insensitive)
            val uppercase = word.uppercase()
            val lexerUpper = Lexer(uppercase)
            val tokensUpper = lexerUpper.scanTokens()
            assertTrue(lexerUpper.errors.isEmpty(), "Error scanning uppercase keyword: $uppercase")
            assertEquals(expectedType, tokensUpper.first().type)
        }
    }

    @Test
    fun `scan all single-character punctuation and delimiters including brackets`() {
        val source = "( ) { } [ ] ; , : ? ."
        val lexer = Lexer(source)
        val tokens = lexer.scanTokens()

        assertEquals(
            listOf(
                TokenType.LPAREN,
                TokenType.RPAREN,
                TokenType.LBRACE,
                TokenType.RBRACE,
                TokenType.LBRACKET,
                TokenType.RBRACKET,
                TokenType.SEMICOLON,
                TokenType.COMMA,
                TokenType.COLON,
                TokenType.QUESTION,
                TokenType.DOT,
                TokenType.EOF
            ),
            tokens.map { it.type }
        )
    }

    @Test
    fun `scan relational and equality operators including strict inequality`() {
        val source = "=== !== < <= > >= = !"
        val lexer = Lexer(source)
        val tokens = lexer.scanTokens()

        assertTrue(lexer.errors.isEmpty())
        assertEquals(
            listOf(
                TokenType.EQUAL_STRICT,
                TokenType.NOT_EQUAL_STRICT,
                TokenType.LESS,
                TokenType.LESS_EQUAL,
                TokenType.GREATER,
                TokenType.GREATER_EQUAL,
                TokenType.ASSIGN,
                TokenType.BANG,
                TokenType.EOF
            ),
            tokens.map { it.type }
        )
    }

    @Test
    fun `scan arithmetic operators and distinguish division from comments`() {
        val source = "10 / 2 + 3 - 4 * 5 % 6 ->"
        val lexer = Lexer(source)
        val tokens = lexer.scanTokens()

        assertTrue(lexer.errors.isEmpty())
        assertEquals(
            listOf(
                TokenType.INT_LITERAL,
                TokenType.SLASH,
                TokenType.INT_LITERAL,
                TokenType.PLUS,
                TokenType.INT_LITERAL,
                TokenType.MINUS,
                TokenType.INT_LITERAL,
                TokenType.STAR,
                TokenType.INT_LITERAL,
                TokenType.PERCENT,
                TokenType.INT_LITERAL,
                TokenType.ARROW,
                TokenType.EOF
            ),
            tokens.map { it.type }
        )
        assertEquals(10L, tokens[0].literal)
        assertEquals(2L, tokens[2].literal)
    }

    @Test
    fun `scan line comments ending at EOF without trailing newline`() {
        val slashComment = "123 // trailing comment"
        val lexer1 = Lexer(slashComment)
        val tokens1 = lexer1.scanTokens()
        assertTrue(lexer1.errors.isEmpty())
        assertEquals(listOf(TokenType.INT_LITERAL, TokenType.EOF), tokens1.map { it.type })

        val hashComment = "456 # trailing hash comment"
        val lexer2 = Lexer(hashComment)
        val tokens2 = lexer2.scanTokens()
        assertTrue(lexer2.errors.isEmpty())
        assertEquals(listOf(TokenType.INT_LITERAL, TokenType.EOF), tokens2.map { it.type })
    }

    @Test
    fun `scan variable names and identifiers with underscores and digits`() {
        val source = "\$x \$_test \$var_123 my_func _internal Class2"
        val lexer = Lexer(source)
        val tokens = lexer.scanTokens()

        assertTrue(lexer.errors.isEmpty())
        assertEquals(
            listOf(
                TokenType.VARIABLE,
                TokenType.VARIABLE,
                TokenType.VARIABLE,
                TokenType.IDENTIFIER,
                TokenType.IDENTIFIER,
                TokenType.IDENTIFIER,
                TokenType.EOF
            ),
            tokens.map { it.type }
        )
        assertEquals("\$x", tokens[0].lexeme)
        assertEquals("\$_test", tokens[1].lexeme)
        assertEquals("\$var_123", tokens[2].lexeme)
        assertEquals("my_func", tokens[3].lexeme)
        assertEquals("_internal", tokens[4].lexeme)
        assertEquals("Class2", tokens[5].lexeme)
    }

    // ==========================================
    // Literals & Locations
    // ==========================================

    @Test
    fun `distinguish float literals from integer and dot concatenation`() {
        val source = "123 . 456 3.14159 123.456 789.foo"
        val lexer = Lexer(source)
        val tokens = lexer.scanTokens()

        assertEquals(
            listOf(
                TokenType.INT_LITERAL,   // 123
                TokenType.DOT,           // .
                TokenType.INT_LITERAL,   // 456
                TokenType.FLOAT_LITERAL, // 3.14159
                TokenType.FLOAT_LITERAL, // 123.456
                TokenType.INT_LITERAL,   // 789
                TokenType.DOT,           // .
                TokenType.IDENTIFIER,    // foo
                TokenType.EOF
            ),
            tokens.map { it.type }
        )
        assertEquals(3.14159, tokens[3].literal)
        assertEquals(123.456, tokens[4].literal)
    }

    @Test
    fun `scan empty strings and escape sequences for single and double quotes`() {
        val source = """ "" '' 'simple \' string \\ test \n' "line\nbreak\ttab\"quote\\dollar\$" """
        val lexer = Lexer(source)
        val tokens = lexer.scanTokens()

        assertTrue(lexer.errors.isEmpty())
        assertEquals(TokenType.STRING_LITERAL, tokens[0].type)
        assertEquals("", tokens[0].literal)

        assertEquals(TokenType.STRING_LITERAL, tokens[1].type)
        assertEquals("", tokens[1].literal)

        // Single quotes: only \' and \\ are escaped; \n stays literal '\' and 'n'
        assertEquals(TokenType.STRING_LITERAL, tokens[2].type)
        assertEquals("simple ' string \\ test \\n", tokens[2].literal)

        // Double quotes: full escape evaluation
        assertEquals(TokenType.STRING_LITERAL, tokens[3].type)
        assertEquals("line\nbreak\ttab\"quote\\dollar$", tokens[3].literal)
    }

    @Test
    fun `verify token locations across multiple lines and CRLF`() {
        val source = "line1;\r\n  line2 = 42;\n    line3;"
        val lexer = Lexer(source)
        val tokens = lexer.scanTokens()

        // line 1
        assertEquals(TokenType.IDENTIFIER, tokens[0].type)
        assertEquals(SourceLocation(1, 1), tokens[0].location)

        assertEquals(TokenType.SEMICOLON, tokens[1].type)
        assertEquals(SourceLocation(1, 6), tokens[1].location)

        // line 2 (CRLF handled)
        val line2Ident = tokens[2]
        assertEquals("line2", line2Ident.lexeme)
        assertEquals(SourceLocation(2, 3), line2Ident.location)

        val intToken = tokens[4]
        assertEquals(42L, intToken.literal)
        assertEquals(SourceLocation(2, 11), intToken.location)

        // line 3 (LF)
        val line3Ident = tokens[6]
        assertEquals("line3", line3Ident.lexeme)
        assertEquals(SourceLocation(3, 5), line3Ident.location)
    }

    // ==========================================
    // Error Handling Tests
    // ==========================================

    @Test
    fun `report errors for forbidden loose equality and lone logical operators`() {
        val source = "== != & |"
        val lexer = Lexer(source)
        lexer.scanTokens()

        assertEquals(4, lexer.errors.size)
        assertTrue(lexer.errors[0].message.contains("Loose equality '==' is not supported"))
        assertTrue(lexer.errors[1].message.contains("Loose inequality '!=' is not supported"))
        assertTrue(lexer.errors[2].message.contains("Single '&' is not supported"))
        assertTrue(lexer.errors[3].message.contains("Single '|' is not supported"))
    }

    @Test
    fun `report error on malformed php open tag`() {
        val lexerXml = Lexer("<?xml")
        lexerXml.scanTokens()
        assertEquals(1, lexerXml.errors.size)
        assertTrue(lexerXml.errors[0].message.contains("Expected '<?php'"))

        val lexerBare = Lexer("<?")
        lexerBare.scanTokens()
        assertEquals(1, lexerBare.errors.size)
        assertTrue(lexerBare.errors[0].message.contains("Expected '<?php'"))
    }

    @Test
    fun `report error on invalid variable name`() {
        val source = "\$123 \$"
        val lexer = Lexer(source)
        lexer.scanTokens()

        assertEquals(2, lexer.errors.size)
        assertTrue(lexer.errors[0].message.contains("Invalid variable name"))
        assertTrue(lexer.errors[1].message.contains("Invalid variable name"))
    }

    @Test
    fun `report error on unexpected characters`() {
        val source = "@ ^ ~ `"
        val lexer = Lexer(source)
        lexer.scanTokens()

        assertEquals(4, lexer.errors.size)
        assertTrue(lexer.errors[0].message.contains("Unexpected character: '@'"))
        assertTrue(lexer.errors[1].message.contains("Unexpected character: '^'"))
        assertTrue(lexer.errors[2].message.contains("Unexpected character: '~'"))
        assertTrue(lexer.errors[3].message.contains("Unexpected character: '`'"))
    }

    @Test
    fun `report errors for unterminated constructs`() {
        val unclosedComment = "/* this comment never ends"
        val lexerComment = Lexer(unclosedComment)
        lexerComment.scanTokens()
        assertEquals(1, lexerComment.errors.size)
        assertTrue(lexerComment.errors[0].message.contains("Unterminated block comment"))

        val unclosedString = "\"this string has no end"
        val lexerString = Lexer(unclosedString)
        lexerString.scanTokens()
        assertEquals(1, lexerString.errors.size)
        assertTrue(lexerString.errors[0].message.contains("Unterminated string"))

        val unclosedEscaped = "\"string with escape at end\\"
        val lexerEscaped = Lexer(unclosedEscaped)
        lexerEscaped.scanTokens()
        assertEquals(1, lexerEscaped.errors.size)
        assertTrue(lexerEscaped.errors[0].message.contains("Unterminated string"))
    }

    @Test
    fun `report error on integer literal overflow`() {
        val source = "99999999999999999999999999999999999999"
        val lexer = Lexer(source)
        lexer.scanTokens()

        assertEquals(1, lexer.errors.size)
        assertTrue(lexer.errors[0].message.contains("out of range"))
    }
}
