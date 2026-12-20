package fr.lucasbmmn.kotlinphp.parser

import fr.lucasbmmn.kotlinphp.ast.decl.FunctionDecl
import fr.lucasbmmn.kotlinphp.ast.expr.BooleanLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.FloatLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.StringLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.stmt.ReturnStmt
import fr.lucasbmmn.kotlinphp.ast.type.BuiltinTypeNode
import fr.lucasbmmn.kotlinphp.lexer.Token
import fr.lucasbmmn.kotlinphp.lexer.TokenType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ParserFunctionsTest {
    private fun parseFuncDecl(vararg tokens: Token): FunctionDecl {
        val parsed = parser(*tokens).parse()
        return assertIs<FunctionDecl>(parsed.single())
    }

    @Test
    fun `parse function return type`() {
        assertEquals(
            FunctionDecl(
                "foo",
                emptyList(),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.INT, "int"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                emptyList(),
                builtinTypeNode(BuiltinTypeNode.Kind.FLOAT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.FLOAT, "float"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                emptyList(),
                builtinTypeNode(BuiltinTypeNode.Kind.STRING),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.STRING, "string"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                emptyList(),
                builtinTypeNode(BuiltinTypeNode.Kind.BOOL),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.BOOL, "bool"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                emptyList(),
                builtinTypeNode(BuiltinTypeNode.Kind.VOID),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.VOID, "void"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                emptyList(),
                namedTypeNode(),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), identifierToken("Foo"),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse function nullable return type`() {
        assertEquals(
            FunctionDecl(
                "foo",
                emptyList(),
                nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), questionToken(), token(TokenType.INT, "int"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                emptyList(),
                nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.FLOAT)),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), questionToken(), token(TokenType.FLOAT, "float"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                emptyList(),
                nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.STRING)),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), questionToken(), token(TokenType.STRING, "string"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                emptyList(),
                nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.BOOL)),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), questionToken(), token(TokenType.BOOL, "bool"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                emptyList(),
                nullableTypeNode(namedTypeNode()),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), questionToken(), identifierToken("Foo"),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse function body`() {
        assertEquals(
            FunctionDecl(
                "foo",
                emptyList(),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(ReturnStmt(varExpr(), defaultLocation)),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), intKeywordToken(),
                *bracedTokens(token(TokenType.RETURN, "return"), varToken(), semicolonToken()),
            ),
        )
    }

    @Test
    fun `parse function params types`() {
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(builtinTypeNode(BuiltinTypeNode.Kind.INT))),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(token(TokenType.INT, "int"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(builtinTypeNode(BuiltinTypeNode.Kind.FLOAT))),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(token(TokenType.FLOAT, "float"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(builtinTypeNode(BuiltinTypeNode.Kind.STRING))),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(token(TokenType.STRING, "string"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(builtinTypeNode(BuiltinTypeNode.Kind.BOOL))),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(token(TokenType.BOOL, "bool"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(namedTypeNode())),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(identifierToken("Foo"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse function params void type`() {
        assertFailsWithMessage<ParseException>("'void' is not allowed") {
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(token(TokenType.VOID, "void"), intKeywordToken(), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            )
        }
    }

    @Test
    fun `parse function params nullable types`() {
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)))),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(questionToken(), token(TokenType.INT, "int"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.FLOAT)))),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(questionToken(), token(TokenType.FLOAT, "float"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.STRING)))),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(questionToken(), token(TokenType.STRING, "string"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.BOOL)))),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(questionToken(), token(TokenType.BOOL, "bool"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse function params default value`() {
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)),
                    "foo",
                    intExpr(),
                )),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(
                    questionToken(), intKeywordToken(), varToken(),
                    assignToken(), intToken(),
                ),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.FLOAT)),
                    "foo",
                    FloatLiteralExpr(42.0, defaultLocation),
                )),
                builtinTypeNode(BuiltinTypeNode.Kind.FLOAT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(
                    questionToken(), token(TokenType.FLOAT, "float"), varToken(),
                    assignToken(), token(TokenType.FLOAT_LITERAL, "42.0", 42.0),
                ),
                colonToken(), token(TokenType.FLOAT, "float"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.STRING)),
                    "foo",
                    StringLiteralExpr("foo", defaultLocation),
                )),
                builtinTypeNode(BuiltinTypeNode.Kind.STRING),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(
                    questionToken(), token(TokenType.STRING, "string"), varToken(),
                    assignToken(), token(TokenType.STRING_LITERAL, "'foo'", "foo"),
                ),
                colonToken(), token(TokenType.STRING, "string"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.BOOL)),
                    "foo",
                    BooleanLiteralExpr(true, defaultLocation),
                )),
                builtinTypeNode(BuiltinTypeNode.Kind.BOOL),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(
                    questionToken(), token(TokenType.BOOL, "bool"), varToken(),
                    assignToken(), token(TokenType.TRUE, "true", true),
                ),
                colonToken(), token(TokenType.BOOL, "bool"),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse function multiple params`() {
        assertEquals(
            FunctionDecl(
                "foo",
                listOf(parameterNode(
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)),
                    "foo",
                ), parameterNode(
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)),
                    "bar",
                    intExpr(),
                )),
                builtinTypeNode(BuiltinTypeNode.Kind.INT),
                blockStmt(),
                defaultLocation,
            ),
            parseFuncDecl(
                functionToken(), identifierToken(),
                *parenthesizedTokens(
                    questionToken(), intKeywordToken(), varToken(), commaToken(),
                    questionToken(), intKeywordToken(), varToken("bar"),
                    assignToken(), intToken(), commaToken(),
                ),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse invalid function declaration throws parse exception`() {
        assertFailsWithMessage<ParseException>("Expected function name") {
            parseFuncDecl(functionToken(), varToken())
        }
        assertFailsWithMessage<ParseException>("Expected '('") {
            parseFuncDecl(functionToken(), identifierToken(), *bracedTokens())
        }
        assertFailsWithMessage<ParseException>("Expected type") {
            parseFuncDecl(functionToken(), identifierToken(), *parenthesizedTokens(varToken()))
        }
        assertFailsWithMessage<ParseException>("Expected parameter name") {
            parseFuncDecl(functionToken(), identifierToken(), *parenthesizedTokens(intKeywordToken(), commaToken()))
        }
        assertFailsWithMessage<ParseException>("Expected type") {
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(
                    intKeywordToken(), varToken(), commaToken(), commaToken(),
                ),
            )
        }
        assertFailsWithMessage<ParseException>("Expected ')'") {
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(
                    intKeywordToken(), varToken(), intKeywordToken(),
                ),
            )
        }
        assertFailsWithMessage<ParseException>("Unexpected token ')'") {
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(
                    intKeywordToken(), varToken(), assignToken(),
                ),
            )
        }
        assertFailsWithMessage<ParseException>("Expected ')'") {
            parseFuncDecl(
                functionToken(), identifierToken(), token(TokenType.LPAREN, "("),
                intKeywordToken(), varToken(), assignToken(), intToken(),
            )
        }
        assertFailsWithMessage<ParseException>("Expected ':'") {
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(), *bracedTokens(),
            )
        }
        assertFailsWithMessage<ParseException>("Expected type") {
            parseFuncDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(), colonToken(), *bracedTokens(),
            )
        }
        assertFailsWithMessage<ParseException>("Expected '{'") {
            parseFuncDecl(functionToken(), identifierToken(), *parenthesizedTokens(), colonToken(), intKeywordToken(), intKeywordToken())
        }
        assertFailsWithMessage<ParseException>("Expected '}'") {
            parseFuncDecl(functionToken(), identifierToken(), *parenthesizedTokens(), colonToken(), intKeywordToken(), token(TokenType.LBRACE, "{"))
        }
    }
}
