package fr.lucasbmmn.kotlinphp.parser

import fr.lucasbmmn.kotlinphp.ast.expr.IntegerLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.stmt.EmptyStmt
import fr.lucasbmmn.kotlinphp.ast.stmt.ExprStmt
import fr.lucasbmmn.kotlinphp.ast.stmt.IfStmt
import fr.lucasbmmn.kotlinphp.ast.stmt.ReturnStmt
import fr.lucasbmmn.kotlinphp.ast.stmt.StmtNode
import fr.lucasbmmn.kotlinphp.ast.stmt.WhileStmt
import fr.lucasbmmn.kotlinphp.lexer.Token
import fr.lucasbmmn.kotlinphp.lexer.TokenType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ParserStatementsTest {
    private fun parseStmt(vararg tokens: Token): StmtNode {
        val parsed = parser(*tokens).parse()
        return assertIs<StmtNode>(parsed.single())
    }

    private fun ifToken() = token(TokenType.IF, "if")

    private fun elseToken() = token(TokenType.ELSE, "else")

    private fun elseIfToken() = token(TokenType.ELSEIF, "elseif")

    private fun whileToken() = token(TokenType.WHILE, "while")

    private fun intExprStmt(value: Long = 42L) = ExprStmt(IntegerLiteralExpr(value, defaultLocation), defaultLocation)

    private fun varExprStmt(name: String = "foo") = ExprStmt(varExpr(name), defaultLocation)

    @Test
    fun `parse empty statement`() {
        assertEquals(
            EmptyStmt(defaultLocation),
            parseStmt(Token(TokenType.SEMICOLON, ";", null, defaultLocation)),
        )
    }

    @Test
    fun `parse empty block`() {
        assertEquals(
            blockStmt(),
            parseStmt(*bracedTokens())
        )
        assertEquals(
            blockStmt(EmptyStmt(defaultLocation)),
            parseStmt(*bracedTokens(Token(TokenType.SEMICOLON, ";", null, defaultLocation)))
        )
    }

    @Test
    fun `parse block statement`() {
        assertEquals(
            blockStmt(intExprStmt(), varExprStmt()),
            parseStmt(*bracedTokens(
                intToken(), semicolonToken(),
                varToken(), semicolonToken(),
            ))
        )
        assertEquals(
            blockStmt(blockStmt(intExprStmt(), varExprStmt())),
            parseStmt(*bracedTokens(*bracedTokens(
                intToken(), semicolonToken(),
                varToken(), semicolonToken(),
            )))
        )
    }

    @Test
    fun `parse invalid block statement throws parse exception`() {
        assertFailsWithMessage<ParseException>("Expected '}'") {
            parseStmt(token(TokenType.LBRACE, "{"))
        }
    }

    @Test
    fun `parse if statement`() {
        assertEquals(
            IfStmt(
                varExpr(),
                intExprStmt(),
                null,
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                intToken(), semicolonToken(),
            ),
        )
        assertEquals(
            IfStmt(
                varExpr(),
                blockStmt(intExprStmt()),
                null,
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                *bracedTokens(intToken(), semicolonToken()),
            ),
        )
        assertEquals(
            IfStmt(
                varExpr(),
                intExprStmt(),
                intExprStmt(),
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                intToken(), semicolonToken(),
                elseToken(),
                intToken(), semicolonToken(),
            ),
        )
        assertEquals(
            IfStmt(
                varExpr(),
                blockStmt(intExprStmt()),
                blockStmt(intExprStmt()),
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                *bracedTokens(intToken(), semicolonToken()),
                elseToken(),
                *bracedTokens(intToken(), semicolonToken()),
            ),
        )
        assertEquals(
            IfStmt(
                varExpr(),
                IfStmt(
                    varExpr(),
                    intExprStmt(),
                    EmptyStmt(defaultLocation),
                    defaultLocation,
                ),
                null,
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                ifToken(), *parenthesizedTokens(varToken()),
                intToken(), semicolonToken(),
                elseToken(), semicolonToken(),
            ),
        )
    }

    @Test
    fun `parse if else if statement`() {
        assertEquals(
            IfStmt(
                varExpr(),
                EmptyStmt(defaultLocation),
                IfStmt(
                    varExpr(),
                    intExprStmt(),
                    null,
                    defaultLocation,
                ),
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                semicolonToken(),
                elseToken(), ifToken(), *parenthesizedTokens(varToken()),
                intToken(), semicolonToken(),
            ),
        )
        assertEquals(
            IfStmt(
                varExpr(),
                EmptyStmt(defaultLocation),
                IfStmt(
                    varExpr(),
                    blockStmt(intExprStmt()),
                    null,
                    defaultLocation,
                ),
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                semicolonToken(),
                elseToken(), ifToken(), *parenthesizedTokens(varToken()),
                *bracedTokens(intToken(), semicolonToken()),
            ),
        )
        assertEquals(
            IfStmt(
                varExpr(),
                EmptyStmt(defaultLocation),
                IfStmt(
                    varExpr(),
                    intExprStmt(),
                    intExprStmt(),
                    defaultLocation,
                ),
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                semicolonToken(),
                elseToken(), ifToken(), *parenthesizedTokens(varToken()),
                intToken(), semicolonToken(),
                elseToken(),
                intToken(), semicolonToken(),
            ),
        )
        assertEquals(
            IfStmt(
                varExpr(),
                EmptyStmt(defaultLocation),
                IfStmt(
                    varExpr(),
                    blockStmt(intExprStmt()),
                    blockStmt(intExprStmt()),
                    defaultLocation,
                ),
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                semicolonToken(),
                elseToken(), ifToken(), *parenthesizedTokens(varToken()),
                *bracedTokens(intToken(), semicolonToken()),
                elseToken(),
                *bracedTokens(intToken(), semicolonToken()),
            ),
        )
    }

    @Test
    fun `parse if elseif statement`() {
        assertEquals(
            IfStmt(
                varExpr(),
                EmptyStmt(defaultLocation),
                IfStmt(
                    varExpr(),
                    intExprStmt(),
                    null,
                    defaultLocation,
                ),
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                semicolonToken(),
                elseIfToken(), *parenthesizedTokens(varToken()),
                intToken(), semicolonToken(),
            ),
        )
        assertEquals(
            IfStmt(
                varExpr(),
                EmptyStmt(defaultLocation),
                IfStmt(
                    varExpr(),
                    blockStmt(intExprStmt()),
                    null,
                    defaultLocation,
                ),
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                semicolonToken(),
                elseIfToken(), *parenthesizedTokens(varToken()),
                *bracedTokens(intToken(), semicolonToken()),
            ),
        )
        assertEquals(
            IfStmt(
                varExpr(),
                EmptyStmt(defaultLocation),
                IfStmt(
                    varExpr(),
                    intExprStmt(),
                    intExprStmt(),
                    defaultLocation,
                ),
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                semicolonToken(),
                elseIfToken(), *parenthesizedTokens(varToken()),
                intToken(), semicolonToken(),
                elseToken(),
                intToken(), semicolonToken(),
            ),
        )
        assertEquals(
            IfStmt(
                varExpr(),
                EmptyStmt(defaultLocation),
                IfStmt(
                    varExpr(),
                    blockStmt(intExprStmt()),
                    blockStmt(intExprStmt()),
                    defaultLocation,
                ),
                defaultLocation,
            ),
            parseStmt(
                ifToken(), *parenthesizedTokens(varToken()),
                semicolonToken(),
                elseIfToken(), *parenthesizedTokens(varToken()),
                *bracedTokens(intToken(), semicolonToken()),
                elseToken(),
                *bracedTokens(intToken(), semicolonToken()),
            ),
        )
    }

    @Test
    fun `parse invalid if statement throws parse exception`() {
        assertFailsWithMessage<ParseException>("Expected '('") {
            parseStmt(ifToken(), varToken(), semicolonToken())
        }
        assertFailsWithMessage<ParseException>("Expected ')'") {
            parseStmt(ifToken(), token(TokenType.LPAREN, "("), varToken(), semicolonToken())
        }
        assertFailsWithMessage<ParseException>("Unexpected token 'else'") {
            parseStmt(elseToken(), varToken(), semicolonToken())
        }
        assertFailsWithMessage<ParseException>("Unexpected token 'elseif'") {
            parseStmt(elseIfToken(), *parenthesizedTokens(varToken()), semicolonToken())
        }
    }

    @Test
    fun `parse while statement`() {
        assertEquals(
            WhileStmt(
                varExpr(),
                intExprStmt(),
                defaultLocation,
            ),
            parseStmt(
                whileToken(), *parenthesizedTokens(varToken()),
                intToken(), semicolonToken(),
            ),
        )
        assertEquals(
            WhileStmt(
                varExpr(),
                blockStmt(intExprStmt()),
                defaultLocation,
            ),
            parseStmt(
                whileToken(), *parenthesizedTokens(varToken()),
                *bracedTokens(intToken(), semicolonToken()),
            ),
        )
    }

    @Test
    fun `parse invalid while statement throws parse exception`() {
        assertFailsWithMessage<ParseException>("Expected '('") {
            parseStmt(whileToken(), varToken(), semicolonToken())
        }
        assertFailsWithMessage<ParseException>("Expected ')'") {
            parseStmt(whileToken(), token(TokenType.LPAREN, "("), varToken(), semicolonToken())
        }
    }

    @Test
    fun `parse return statement`() {
        assertEquals(
            ReturnStmt(
                varExpr(),
                defaultLocation,
            ),
            parseStmt(
                token(TokenType.RETURN, "return"), varToken(), semicolonToken(),
            ),
        )
        assertEquals(
            ReturnStmt(
                null,
                defaultLocation,
            ),
            parseStmt(
                token(TokenType.RETURN, "return"), semicolonToken(),
            ),
        )
    }

    @Test
    fun `parse invalid return statement throws parse exception`() {
        assertFailsWithMessage<ParseException>("Expected ';'") {
            parseStmt(token(TokenType.RETURN, "return"), varToken())
        }
        assertFailsWithMessage<ParseException>("Expected ';'") {
            parseStmt(token(TokenType.RETURN, "return"), intToken())
        }
    }
}
