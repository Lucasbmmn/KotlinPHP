package fr.lucasbmmn.kotlinphp.parser

import fr.lucasbmmn.kotlinphp.ast.decl.ClassDecl
import fr.lucasbmmn.kotlinphp.ast.decl.ConstructorDecl
import fr.lucasbmmn.kotlinphp.ast.decl.Visibility
import fr.lucasbmmn.kotlinphp.ast.expr.BooleanLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.FloatLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.StringLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.stmt.ReturnStmt
import fr.lucasbmmn.kotlinphp.ast.type.BuiltinTypeNode
import fr.lucasbmmn.kotlinphp.lexer.TokenType
import kotlin.test.Test
import kotlin.test.assertEquals

class ParserConstructorsTest {
    private fun constructorToken() = identifierToken("__construct")

    @Test
    fun `parse constructor visibility`() {
        assertEquals(
            ClassDecl(
                "Foo",
                listOf(ConstructorDecl(
                    Visibility.PUBLIC,
                    emptyList(),
                    blockStmt(),
                    defaultLocation,
                )),
                defaultLocation,
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(), *parenthesizedTokens(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            ClassDecl(
                "Foo",
                listOf(ConstructorDecl(
                    Visibility.PRIVATE,
                    emptyList(),
                    blockStmt(),
                    defaultLocation,
                )),
                defaultLocation,
            ),
            parseClassDecl(
                privateToken(), functionToken(), constructorToken(), *parenthesizedTokens(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            ClassDecl(
                "Foo",
                listOf(ConstructorDecl(
                    Visibility.PROTECTED,
                    emptyList(),
                    blockStmt(),
                    defaultLocation,
                )),
                defaultLocation,
            ),
            parseClassDecl(
                token(TokenType.PROTECTED, "protected"), functionToken(), constructorToken(), *parenthesizedTokens(),
                *bracedTokens(),
            ),
        )
        assertEquals(
            ClassDecl(
                "Foo",
                listOf(ConstructorDecl(
                    Visibility.PUBLIC,
                    emptyList(),
                    blockStmt(),
                    defaultLocation,
                )),
                defaultLocation,
            ),
            parseClassDecl(
                functionToken(), constructorToken(), *parenthesizedTokens(),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse constructor body`() {
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    emptyList(),
                    blockStmt(ReturnStmt(varExpr(), defaultLocation)),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(), *parenthesizedTokens(),
                *bracedTokens(token(TokenType.RETURN, "return"), varToken(), semicolonToken()),
            ),
        )
    }

    @Test
    fun `parse constructor params types`() {
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(builtinTypeNode(BuiltinTypeNode.Kind.INT))),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(token(TokenType.INT, "int"), varToken()),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(builtinTypeNode(BuiltinTypeNode.Kind.FLOAT))),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(token(TokenType.FLOAT, "float"), varToken()),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(builtinTypeNode(BuiltinTypeNode.Kind.STRING))),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(token(TokenType.STRING, "string"), varToken()),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(builtinTypeNode(BuiltinTypeNode.Kind.BOOL))),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(token(TokenType.BOOL, "bool"), varToken()),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(namedTypeNode())),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(identifierToken("Foo"), varToken()),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse constructor params void type throws parse exception`() {
        assertFailsWithMessage<ParseException>("'void' is not allowed") {
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(token(TokenType.VOID, "void"), intKeywordToken(), varToken()),
                *bracedTokens(),
            )
        }
    }

    @Test
    fun `parse constructor params nullable types`() {
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)))),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(questionToken(), token(TokenType.INT, "int"), varToken()),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.FLOAT)))),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(questionToken(), token(TokenType.FLOAT, "float"), varToken()),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.STRING)))),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(questionToken(), token(TokenType.STRING, "string"), varToken()),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.BOOL)))),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(questionToken(), token(TokenType.BOOL, "bool"), varToken()),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse constructor params default value`() {
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(
                        nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)),
                        "foo",
                        intExpr(),
                    )),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(
                    questionToken(), intKeywordToken(), varToken(),
                    assignToken(), intToken(),
                ),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(
                        nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.FLOAT)),
                        "foo",
                        FloatLiteralExpr(42.0, defaultLocation),
                    )),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(
                    questionToken(), token(TokenType.FLOAT, "float"), varToken(),
                    assignToken(), token(TokenType.FLOAT_LITERAL, "42.0", 42.0),
                ),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(
                        nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.STRING)),
                        "foo",
                        StringLiteralExpr("foo", defaultLocation),
                    )),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(
                    questionToken(), token(TokenType.STRING, "string"), varToken(),
                    assignToken(), token(TokenType.STRING_LITERAL, "'foo'", "foo"),
                ),
                *bracedTokens(),
            ),
        )
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(
                        nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.BOOL)),
                        "foo",
                        BooleanLiteralExpr(true, defaultLocation),
                    )),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(
                    questionToken(), token(TokenType.BOOL, "bool"), varToken(),
                    assignToken(), token(TokenType.TRUE, "true", true),
                ),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse constructor multiple params`() {
        assertEquals(
            classDecl(
                ConstructorDecl(
                    Visibility.PUBLIC,
                    listOf(parameterNode(
                        nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)),
                        "foo",
                    ), parameterNode(
                        nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)),
                        "bar",
                        intExpr(),
                    )),
                    blockStmt(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                publicToken(), functionToken(), constructorToken(),
                *parenthesizedTokens(
                    questionToken(), intKeywordToken(), varToken(), commaToken(),
                    questionToken(), intKeywordToken(), varToken("bar"),
                    assignToken(), intToken(), commaToken(),
                ),
                *bracedTokens(),
            ),
        )
    }

    @Test
    fun `parse invalid constructor declaration throws parse exception`() {
        assertFailsWithMessage<ParseException>("Expected method or property declaration") {
            parseClassDecl(publicToken())
        }
        assertFailsWithMessage<ParseException>("Expected method name") {
            parseClassDecl(functionToken(), varToken())
        }
        assertFailsWithMessage<ParseException>("Expected '('") {
            parseClassDecl(functionToken(), constructorToken(), *bracedTokens())
        }
        assertFailsWithMessage<ParseException>("Expected type") {
            parseClassDecl(functionToken(), constructorToken(), *parenthesizedTokens(varToken()))
        }
        assertFailsWithMessage<ParseException>("Expected parameter name") {
            parseClassDecl(functionToken(), constructorToken(), *parenthesizedTokens(intKeywordToken(), commaToken()))
        }
        assertFailsWithMessage<ParseException>("Expected type") {
            parseClassDecl(
                functionToken(), constructorToken(), *parenthesizedTokens(
                    intKeywordToken(), varToken(), commaToken(), commaToken(),
                ),
            )
        }
        assertFailsWithMessage<ParseException>("Expected ')'") {
            parseClassDecl(
                functionToken(), constructorToken(), *parenthesizedTokens(
                    intKeywordToken(), varToken(), intKeywordToken(),
                ),
            )
        }
        assertFailsWithMessage<ParseException>("Unexpected token ')'") {
            parseClassDecl(
                functionToken(), constructorToken(), *parenthesizedTokens(
                    intKeywordToken(), varToken(), assignToken(),
                ),
            )
        }
        assertFailsWithMessage<ParseException>("Expected ')'") {
            parseClassDecl(
                functionToken(), constructorToken(), token(TokenType.LPAREN, "("),
                intKeywordToken(), varToken(), assignToken(), intToken(),
            )
        }
        assertFailsWithMessage<ParseException>("Constructor cannot have return type") {
            parseClassDecl(
                functionToken(), constructorToken(), *parenthesizedTokens(), colonToken(), intToken(), *bracedTokens(),
            )
        }
        assertFailsWithMessage<ParseException>("Expected '{'") {
            parseClassDecl(functionToken(), constructorToken(), *parenthesizedTokens(), intKeywordToken())
        }
        assertFailsWithMessage<ParseException>("Expected '}'") {
            parseClassDecl(functionToken(), constructorToken(), *parenthesizedTokens(), token(TokenType.LBRACE, "{"))
        }
    }
}
