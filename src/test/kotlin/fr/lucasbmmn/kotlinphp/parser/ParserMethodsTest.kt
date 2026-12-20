package fr.lucasbmmn.kotlinphp.parser

import fr.lucasbmmn.kotlinphp.ast.decl.ClassDecl
import fr.lucasbmmn.kotlinphp.ast.decl.MethodDecl
import fr.lucasbmmn.kotlinphp.ast.decl.Visibility
import fr.lucasbmmn.kotlinphp.ast.expr.BooleanLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.FloatLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.StringLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.stmt.ReturnStmt
import fr.lucasbmmn.kotlinphp.ast.type.BuiltinTypeNode
import fr.lucasbmmn.kotlinphp.lexer.TokenType
import kotlin.test.Test
import kotlin.test.assertEquals

class ParserMethodsTest {
    @Test
    fun `parse method visibility`() {
        assertEquals(
            ClassDecl(
                "Foo",
                listOf(MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )),
                defaultLocation,
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.INT, "int"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            ClassDecl(
                "Foo",
                listOf(MethodDecl(
                    Visibility.PRIVATE,
                    "foo",
                    emptyList(),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )),
                defaultLocation,
            ),
            parseClassDecl(
                privateToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.INT, "int"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            ClassDecl(
                "Foo",
                listOf(MethodDecl(
                    Visibility.PROTECTED,
                    "foo",
                    emptyList(),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )),
                defaultLocation,
            ),
            parseClassDecl(
                token(TokenType.PROTECTED, "protected"), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.INT, "int"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            ClassDecl(
                "Foo",
                listOf(MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )),
                defaultLocation,
            ),
            parseClassDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.INT, "int"),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse method return type`() {
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.INT, "int"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    builtinTypeNode(BuiltinTypeNode.Kind.FLOAT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.FLOAT, "float"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    builtinTypeNode(BuiltinTypeNode.Kind.STRING),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.STRING, "string"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    builtinTypeNode(BuiltinTypeNode.Kind.BOOL),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.BOOL, "bool"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    builtinTypeNode(BuiltinTypeNode.Kind.VOID),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), token(TokenType.VOID, "void"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    namedTypeNode(),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), identifierToken("Foo"),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse method nullable return type`() {
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), questionToken(), token(TokenType.INT, "int"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.FLOAT)),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), questionToken(), token(TokenType.FLOAT, "float"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.STRING)),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), questionToken(), token(TokenType.STRING, "string"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.BOOL)),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), questionToken(), token(TokenType.BOOL, "bool"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    nullableTypeNode(namedTypeNode()),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), questionToken(), identifierToken("Foo"),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse method body`() {
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    emptyList(),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(ReturnStmt(varExpr(), defaultLocation)),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(), *parenthesizedTokens(),
                colonToken(), intKeywordToken(),
                *bracedTokens(token(TokenType.RETURN, "return"), varToken(), semicolonToken()),
            ),
        )
    }

    @Test
    fun `parse method params types`() {
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(builtinTypeNode(BuiltinTypeNode.Kind.INT))),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(token(TokenType.INT, "int"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(builtinTypeNode(BuiltinTypeNode.Kind.FLOAT))),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(token(TokenType.FLOAT, "float"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(builtinTypeNode(BuiltinTypeNode.Kind.STRING))),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(token(TokenType.STRING, "string"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(builtinTypeNode(BuiltinTypeNode.Kind.BOOL))),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(token(TokenType.BOOL, "bool"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(namedTypeNode())),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(identifierToken("Foo"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse method params void type throws parse exception`() {
        assertFailsWithMessage<ParseException>("'void' is not allowed") {
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(token(TokenType.VOID, "void"), intKeywordToken(), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            )
        }
    }

    @Test
    fun `parse method params nullable types`() {
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)))),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(questionToken(), token(TokenType.INT, "int"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.FLOAT)))),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(questionToken(), token(TokenType.FLOAT, "float"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.STRING)))),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(questionToken(), token(TokenType.STRING, "string"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.BOOL)))),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(questionToken(), token(TokenType.BOOL, "bool"), varToken()),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse method params default value`() {
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(
                        nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)),
                        "foo",
                        intExpr(),
                    )),
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(
                    questionToken(), intKeywordToken(), varToken(),
                    assignToken(), intToken(),
                ),
                colonToken(), intKeywordToken(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(
                        nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.FLOAT)),
                        "foo",
                        FloatLiteralExpr(42.0, defaultLocation),
                    )),
                    builtinTypeNode(BuiltinTypeNode.Kind.FLOAT),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(
                    questionToken(), token(TokenType.FLOAT, "float"), varToken(),
                    assignToken(), token(TokenType.FLOAT_LITERAL, "42.0", 42.0),
                ),
                colonToken(), token(TokenType.FLOAT, "float"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(
                        nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.STRING)),
                        "foo",
                        StringLiteralExpr("foo", defaultLocation),
                    )),
                    builtinTypeNode(BuiltinTypeNode.Kind.STRING),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
                *parenthesizedTokens(
                    questionToken(), token(TokenType.STRING, "string"), varToken(),
                    assignToken(), token(TokenType.STRING_LITERAL, "'foo'", "foo"),
                ),
                colonToken(), token(TokenType.STRING, "string"),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
                    "foo",
                    listOf(parameterNode(
                        nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.BOOL)),
                        "foo",
                        BooleanLiteralExpr(true, defaultLocation),
                    )),
                    builtinTypeNode(BuiltinTypeNode.Kind.BOOL),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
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
    fun `parse method multiple params`() {
        assertEquals(
            classDecl(
                MethodDecl(
                    Visibility.PUBLIC,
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
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), identifierToken(),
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
    fun `parse invalid method declaration throws parse exception`() {
        assertFailsWithMessage<ParseException>("Expected method or property declaration") {
            parseClassDecl(publicToken())
        }
        assertFailsWithMessage<ParseException>("Expected method name") {
            parseClassDecl(functionToken(), varToken())
        }
        assertFailsWithMessage<ParseException>("Expected '('") {
            parseClassDecl(functionToken(), identifierToken(), *bracedTokens())
        }
        assertFailsWithMessage<ParseException>("Expected type") {
            parseClassDecl(functionToken(), identifierToken(), *parenthesizedTokens(varToken()))
        }
        assertFailsWithMessage<ParseException>("Expected parameter name") {
            parseClassDecl(functionToken(), identifierToken(), *parenthesizedTokens(intKeywordToken(), commaToken()))
        }
        assertFailsWithMessage<ParseException>("Expected type") {
            parseClassDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(
                    intKeywordToken(), varToken(), commaToken(), commaToken(),
                ),
            )
        }
        assertFailsWithMessage<ParseException>("Expected ')'") {
            parseClassDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(
                    intKeywordToken(), varToken(), intKeywordToken(),
                ),
            )
        }
        assertFailsWithMessage<ParseException>("Unexpected token ')'") {
            parseClassDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(
                    intKeywordToken(), varToken(), assignToken(),
                ),
            )
        }
        assertFailsWithMessage<ParseException>("Expected ')'") {
            parseClassDecl(
                functionToken(), identifierToken(), token(TokenType.LPAREN, "("),
                intKeywordToken(), varToken(), assignToken(), intToken(),
            )
        }
        assertFailsWithMessage<ParseException>("Expected ':'") {
            parseClassDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(), *bracedTokens(),
            )
        }
        assertFailsWithMessage<ParseException>("Expected type") {
            parseClassDecl(
                functionToken(), identifierToken(), *parenthesizedTokens(), colonToken(), *bracedTokens(),
            )
        }
        assertFailsWithMessage<ParseException>("Expected '{'") {
            parseClassDecl(functionToken(), identifierToken(), *parenthesizedTokens(), colonToken(), intKeywordToken(), intKeywordToken())
        }
        assertFailsWithMessage<ParseException>("Expected '}'") {
            parseClassDecl(functionToken(), identifierToken(), *parenthesizedTokens(), colonToken(), intKeywordToken(), token(TokenType.LBRACE, "{"))
        }
    }
}
