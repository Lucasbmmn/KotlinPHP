package fr.lucasbmmn.kotlinphp.parser

import fr.lucasbmmn.kotlinphp.ast.decl.ClassDecl
import fr.lucasbmmn.kotlinphp.lexer.TokenType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ParserClassesTest {
    @Test
    fun `parse class declaration`() {
        val parsed = parser(classToken(), identifierToken("Foo"), *bracedTokens()).parse()
        val parsedClassDecl = assertIs<ClassDecl>(parsed.single())
        assertEquals(
            ClassDecl("Foo", emptyList(), defaultLocation),
            parsedClassDecl,
        )
    }

    @Test
    fun `parse multiple classes declaration`() {
        val parsed = parser(
            classToken(), identifierToken("Foo"), *bracedTokens(),
            classToken(), identifierToken("Bar"), *bracedTokens(),
        ).parse()
        assertEquals(2, parsed.size)
        assertEquals(
            ClassDecl("Foo", emptyList(), defaultLocation),
            assertIs<ClassDecl>(parsed.first()),
        )
        assertEquals(
            ClassDecl("Bar", emptyList(), defaultLocation),
            assertIs<ClassDecl>(parsed.last()),
        )
    }

    @Test
    fun `parse invalid class throws parse exception`() {
        assertFailsWithMessage<ParseException>("Expected class name") {
            parser(classToken()).parse()
        }
        assertFailsWithMessage<ParseException>("Expected '{'") {
            parser(classToken(), identifierToken("Foo")).parse()
        }
        assertFailsWithMessage<ParseException>("Expected '}'") {
            parser(classToken(), identifierToken("Foo"), token(TokenType.LBRACE, "{")).parse()
        }
    }

    @Test
    fun `parse inheritance throws parse exception`() {
        assertFailsWithMessage<ParseException>("Inheritance is not supported yet") {
            parser(classToken(), identifierToken("Foo"), token(TokenType.IMPLEMENTS, "implements")).parse()
        }
        assertFailsWithMessage<ParseException>("Inheritance is not supported yet") {
            parser(classToken(), identifierToken("Foo"), token(TokenType.EXTENDS, "extends")).parse()
        }
    }
}
