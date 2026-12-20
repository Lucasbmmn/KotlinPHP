package fr.lucasbmmn.kotlinphp.parser

import fr.lucasbmmn.kotlinphp.lexer.TokenType
import kotlin.test.Test
import kotlin.test.assertTrue

class ParserInitializationTest {
    @Test
    fun `parse empty file with open tag and EOF`() {
        val parser = parser()
        val result = parser.parse()
        assertTrue(result.isEmpty())
    }

    @Test
    fun `parse empty file without open tag throws parse exception`() {
        val parser = Parser(listOf(token(TokenType.EOF)))
        assertFailsWithMessage<ParseException>("open tag") { parser.parse() }
    }

    @Test
    fun `parse empty file without EOF throws invalid argument exception`() {
        assertFailsWithMessage<IllegalArgumentException>("EOF") {
            Parser(listOf(token(TokenType.OPEN_TAG)))
        }
    }

    @Test
    fun `parse empty file without tokens invalid argument exception`() {
        assertFailsWithMessage<IllegalArgumentException>("at least one token") {
            Parser(listOf())
        }
    }

    @Test
    fun `parse file without EOF at end throws invalid argument exception`() {
        assertFailsWithMessage<IllegalArgumentException>("EOF") {
            Parser(listOf(
                token(TokenType.OPEN_TAG),
                token(TokenType.EOF),
                token(TokenType.VARIABLE),
            ))
        }
    }
}
