package fr.lucasbmmn.kotlinphp.parser

import fr.lucasbmmn.kotlinphp.ast.decl.ClassDecl
import fr.lucasbmmn.kotlinphp.ast.decl.PropertyDecl
import fr.lucasbmmn.kotlinphp.ast.decl.Visibility
import fr.lucasbmmn.kotlinphp.ast.expr.BooleanLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.FloatLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.StringLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.type.BuiltinTypeNode
import fr.lucasbmmn.kotlinphp.lexer.TokenType
import kotlin.test.Test
import kotlin.test.assertEquals

class ParserPropertiesTest {
    @Test
    fun `parse property visibility`() {
        assertEquals(
            ClassDecl(
                "Foo",
                listOf(PropertyDecl(
                    Visibility.PUBLIC,
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    "foo",
                    null,
                    defaultLocation,
                )),
                defaultLocation,
            ),
            parseClassDecl(
                publicToken(), intKeywordToken(), varToken(), semicolonToken()
            ),
        )
        assertEquals(
            ClassDecl(
                "Foo",
                listOf(PropertyDecl(
                    Visibility.PRIVATE,
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    "foo",
                    null,
                    defaultLocation,
                )),
                defaultLocation,
            ),
            parseClassDecl(
                privateToken(), intKeywordToken(), varToken(), semicolonToken()
            ),
        )
        assertEquals(
            ClassDecl(
                "Foo",
                listOf(PropertyDecl(
                    Visibility.PROTECTED,
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    "foo",
                    null,
                    defaultLocation,
                )),
                defaultLocation,
            ),
            parseClassDecl(
                token(TokenType.PROTECTED, "protected"), intKeywordToken(), varToken(), semicolonToken()
            ),
        )
    }

    @Test
    fun `parse property type`() {
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    "foo",
                    null,
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), token(TokenType.INT, "int"), varToken(), semicolonToken()
            ),
        )
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    builtinTypeNode(BuiltinTypeNode.Kind.FLOAT),
                    "foo",
                    null,
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), token(TokenType.FLOAT, "float"), varToken(), semicolonToken()
            ),
        )
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    builtinTypeNode(BuiltinTypeNode.Kind.STRING),
                    "foo",
                    null,
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), token(TokenType.STRING, "string"), varToken(), semicolonToken()
            ),
        )
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    builtinTypeNode(BuiltinTypeNode.Kind.BOOL),
                    "foo",
                    null,
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), token(TokenType.BOOL, "bool"), varToken(), semicolonToken()
            ),
        )
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    namedTypeNode(),
                    "foo",
                    null,
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), identifierToken("Foo"), varToken(), semicolonToken()
            ),
        )
    }

    @Test
    fun `parse property nullable type`() {
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.INT)),
                    "foo",
                    null,
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), questionToken(), token(TokenType.INT, "int"), varToken(), semicolonToken()
            ),
        )
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.FLOAT)),
                    "foo",
                    null,
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), questionToken(), token(TokenType.FLOAT, "float"), varToken(), semicolonToken()
            ),
        )
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.STRING)),
                    "foo",
                    null,
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), questionToken(), token(TokenType.STRING, "string"), varToken(), semicolonToken()
            ),
        )
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    nullableTypeNode(builtinTypeNode(BuiltinTypeNode.Kind.BOOL)),
                    "foo",
                    null,
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), questionToken(), token(TokenType.BOOL, "bool"), varToken(), semicolonToken()
            ),
        )
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    nullableTypeNode(namedTypeNode()),
                    "foo",
                    null,
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), questionToken(), identifierToken("Foo"), varToken(), semicolonToken()
            ),
        )
    }

    @Test
    fun `parse property type void throws parse exception`() {
        assertFailsWithMessage<ParseException>("'void' is not allowed") {
            parseClassDecl(privateToken(), token(TokenType.VOID, "void"), varToken(), semicolonToken())
        }
    }

    @Test
    fun `parse property initializer`() {
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    builtinTypeNode(BuiltinTypeNode.Kind.INT),
                    "foo",
                    intExpr(),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), intKeywordToken(), varToken(), assignToken(), intToken(), semicolonToken()
            ),
        )
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    builtinTypeNode(BuiltinTypeNode.Kind.FLOAT),
                    "foo",
                    FloatLiteralExpr(42.0, defaultLocation),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), token(TokenType.FLOAT, "float"), varToken(), assignToken(), token(TokenType.FLOAT_LITERAL, "42.0", 42.0), semicolonToken()
            ),
        )
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    builtinTypeNode(BuiltinTypeNode.Kind.STRING),
                    "foo",
                    StringLiteralExpr("some string", defaultLocation),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), token(TokenType.STRING, "string"), varToken(), assignToken(), token(TokenType.STRING_LITERAL, "some string", "some string"), semicolonToken()
            ),
        )
        assertEquals(
            classDecl(
                PropertyDecl(
                    Visibility.PRIVATE,
                    builtinTypeNode(BuiltinTypeNode.Kind.BOOL),
                    "foo",
                    BooleanLiteralExpr(true, defaultLocation),
                    defaultLocation,
                )
            ),
            parseClassDecl(
                privateToken(), token(TokenType.BOOL, "bool"), varToken(), assignToken(), token(TokenType.TRUE, "true", true), semicolonToken()
            )
        )
    }

    @Test
    fun `parse invalid property throws parse exception`() {
        assertFailsWithMessage<ParseException>("Expected method or property declaration") {
            parseClassDecl(intKeywordToken(), varToken(), semicolonToken())
        }
        assertFailsWithMessage<ParseException>("Expected method or property declaration") {
            parseClassDecl(privateToken(), varToken(), semicolonToken())
        }
        assertFailsWithMessage<ParseException>("Expected property name") {
            parseClassDecl(privateToken(), intKeywordToken(), semicolonToken())
        }
        assertFailsWithMessage<ParseException>("Unexpected token ';'") {
            parseClassDecl(privateToken(), intKeywordToken(), varToken(), assignToken(), semicolonToken())
        }
        assertFailsWithMessage<ParseException>("Expected ';' after property declaration") {
            parseClassDecl(privateToken(), intKeywordToken(), varToken(), intToken(), semicolonToken())
        }
        assertFailsWithMessage<ParseException>("Expected ';' after property declaration") {
            parseClassDecl(privateToken(), intKeywordToken(), varToken())
        }
        assertFailsWithMessage<ParseException>("Expected ';' after property declaration") {
            parseClassDecl(privateToken(), intKeywordToken(), varToken(), assignToken(), intToken())
        }
    }
}
