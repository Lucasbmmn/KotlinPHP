package fr.lucasbmmn.kotlinphp.parser

import fr.lucasbmmn.kotlinphp.ast.expr.AssignExpr
import fr.lucasbmmn.kotlinphp.ast.expr.BinaryExpr
import fr.lucasbmmn.kotlinphp.ast.expr.BinaryOperator
import fr.lucasbmmn.kotlinphp.ast.expr.BooleanLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.ExprNode
import fr.lucasbmmn.kotlinphp.ast.expr.FloatLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.FunctionCallExpr
import fr.lucasbmmn.kotlinphp.ast.expr.IntegerLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.MethodCallExpr
import fr.lucasbmmn.kotlinphp.ast.expr.NewExpr
import fr.lucasbmmn.kotlinphp.ast.expr.NullLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.PropertyAccessExpr
import fr.lucasbmmn.kotlinphp.ast.expr.StringLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.ThisExpr
import fr.lucasbmmn.kotlinphp.ast.expr.UnaryExpr
import fr.lucasbmmn.kotlinphp.ast.expr.UnaryOperator
import fr.lucasbmmn.kotlinphp.ast.stmt.ExprStmt
import fr.lucasbmmn.kotlinphp.lexer.Token
import fr.lucasbmmn.kotlinphp.lexer.TokenType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ParserExpressionsTest {
    private fun parseExpr(vararg tokens: Token): ExprNode {
        val parsed = parser(*tokens, semicolonToken()).parse()
        return assertIs<ExprStmt>(parsed.single()).expr
    }

    private fun newToken() = token(TokenType.NEW, "new", null)

    private fun binExpr(left: ExprNode, op: BinaryOperator, right: ExprNode) = BinaryExpr(left, op, right, defaultLocation)

    private fun unaryExpr(op: UnaryOperator, expr: ExprNode) = UnaryExpr(op, expr, defaultLocation)

    @Test
    fun `parse literals`() {
        assertEquals(IntegerLiteralExpr(42L, defaultLocation), parseExpr(token(TokenType.INT_LITERAL, "42", 42L)))
        assertEquals(FloatLiteralExpr(42.42, defaultLocation), parseExpr(token(TokenType.FLOAT_LITERAL, "42.42", 42.42)))
        assertEquals(StringLiteralExpr("some string", defaultLocation), parseExpr(token(TokenType.STRING_LITERAL, "some string", "some string")))
        assertEquals(BooleanLiteralExpr(true, defaultLocation), parseExpr(token(TokenType.TRUE)))
        assertEquals(BooleanLiteralExpr(false, defaultLocation), parseExpr(token(TokenType.FALSE)))
        assertEquals(NullLiteralExpr(defaultLocation), parseExpr(token(TokenType.NULL)))
    }

    @Test
    fun `parse invalid literals`() {
        assertFailsWithMessage<IllegalArgumentException>("Expected Long literal") {
            parser(token(TokenType.INT_LITERAL, "42", null), semicolonToken()).parse()
        }
        assertFailsWithMessage<IllegalArgumentException>("Expected Long literal") {
            parser(token(TokenType.INT_LITERAL, "42.42", 42.42), semicolonToken()).parse()
        }
        assertFailsWithMessage<IllegalArgumentException>("Expected Double literal") {
            parser(token(TokenType.FLOAT_LITERAL, "42..42", null), semicolonToken()).parse()
        }
        assertFailsWithMessage<IllegalArgumentException>("Expected Double literal") {
            parser(token(TokenType.FLOAT_LITERAL, "42..42", 42L), semicolonToken()).parse()
        }
        assertFailsWithMessage<IllegalArgumentException>("Expected String literal") {
            parser(token(TokenType.STRING_LITERAL, "some string", null), semicolonToken()).parse()
        }
        assertFailsWithMessage<IllegalArgumentException>("Expected String literal") {
            parser(token(TokenType.STRING_LITERAL, "some string", 42), semicolonToken()).parse()
        }
    }

    @Test
    fun `parse comparisons`() {
        listOf(
            Triple(TokenType.EQUAL_STRICT, "===", BinaryOperator.EQUAL),
            Triple(TokenType.NOT_EQUAL_STRICT, "!==", BinaryOperator.NOT_EQUAL),
            Triple(TokenType.LESS, "<", BinaryOperator.LESS_THAN),
            Triple(TokenType.LESS_EQUAL, "<=", BinaryOperator.LESS_EQUAL),
            Triple(TokenType.GREATER, ">", BinaryOperator.GREATER_THAN),
            Triple(TokenType.GREATER_EQUAL, ">=", BinaryOperator.GREATER_EQUAL),
        ).forEach { (type, lexeme, expectedOperator) ->
            assertEquals(
                binExpr(intExpr(), expectedOperator, intExpr()),
                parseExpr(intToken(), token(type, lexeme), intToken())
            )
        }
    }

    @Test
    fun `parse operations`() {
        listOf(
            Triple(TokenType.PLUS, "+", BinaryOperator.ADD),
            Triple(TokenType.MINUS, "-", BinaryOperator.SUBTRACT),
            Triple(TokenType.STAR, "*", BinaryOperator.MULTIPLY),
            Triple(TokenType.SLASH, "/", BinaryOperator.DIVIDE),
            Triple(TokenType.PERCENT, "%", BinaryOperator.MODULO),
            Triple(TokenType.DOT, ".", BinaryOperator.CONCAT),
            Triple(TokenType.AMPERSAND_AMPERSAND, "&&", BinaryOperator.AND),
            Triple(TokenType.PIPE_PIPE, "||", BinaryOperator.OR),
        ).forEach { (type, lexeme, expectedOperator) ->
            assertEquals(binExpr(
                intExpr(), expectedOperator, intExpr()),
                parseExpr(intToken(), token(type, lexeme), intToken()),
            )
        }
    }

    @Test
    fun `parse unary operator`() {
        listOf(
            Triple(TokenType.BANG, "!", UnaryOperator.NOT),
            Triple(TokenType.MINUS, "-", UnaryOperator.NEGATE),
        ).forEach { (type, lexeme, expectedOperator) ->
            assertEquals(
                unaryExpr(expectedOperator, intExpr()),
                parseExpr(token(type, lexeme), intToken()),
            )
        }
    }

    @Test
    fun `parse assignment`() {
        assertEquals(
            AssignExpr(
                varExpr("foo"),
                intExpr(),
                defaultLocation,
            ),
            parseExpr(varToken("foo"), assignToken(), intToken())
        )
        assertEquals(
            AssignExpr(
                PropertyAccessExpr(varExpr("foo"), "bar", defaultLocation),
                intExpr(),
                defaultLocation,
            ),
            parseExpr(varToken("foo"), token(TokenType.ARROW, "->"), identifierToken("bar"), assignToken(), intToken())
        )
    }

    @Test
    fun `parse this assignment throws parse exception`() {
        assertFailsWithMessage<ParseException>("Invalid assignment target") {
            parseExpr(varToken("this"), assignToken(), intToken())
        }
    }

    @Test
    fun `parse assign precedence invalid target throws parse exception`() {
        assertFailsWithMessage<ParseException>("Invalid assignment target") {
            parseExpr(varToken("foo"), token(TokenType.PIPE_PIPE, "||"), varToken("bar"), assignToken(), intToken())
        }
    }

    @Test
    fun `parse assign precedence`() {
        assertEquals(
            AssignExpr(
                varExpr("foo"),
                AssignExpr(
                    varExpr("bar"),
                    intExpr(),
                    defaultLocation,
                ),
                defaultLocation,
            ),
            parseExpr(varToken("foo"), assignToken(), varToken("bar"), assignToken(), intToken())
        )
        assertEquals(
            AssignExpr(
                varExpr("foo"),
                BinaryExpr(
                    varExpr("bar"),
                    BinaryOperator.OR,
                    intExpr(),
                    defaultLocation,
                ),
                defaultLocation,
            ),
            parseExpr(varToken("foo"), assignToken(), varToken("bar"), token(TokenType.PIPE_PIPE, "||"), intToken())
        )
    }

    @Test
    fun `parse or precedence`() {
        assertEquals(
            binExpr(
                binExpr(
                    varExpr("foo"),
                    BinaryOperator.OR,
                    varExpr("bar"),
                ),
                BinaryOperator.OR,
                intExpr(),
            ),
            parseExpr(varToken("foo"), token(TokenType.PIPE_PIPE, "||"), varToken("bar"), token(TokenType.PIPE_PIPE, "||"), intToken())
        )
        assertEquals(
            binExpr(
                varExpr("foo"),
                BinaryOperator.OR,
                binExpr(
                    varExpr("bar"),
                    BinaryOperator.AND,
                    intExpr(),
                ),
            ),
            parseExpr(varToken("foo"), token(TokenType.PIPE_PIPE, "||"), varToken("bar"), token(TokenType.AMPERSAND_AMPERSAND, "&&"), intToken())
        )
    }

    @Test
    fun `parse and precedence`() {
        assertEquals(
            binExpr(
                binExpr(
                    varExpr("foo"),
                    BinaryOperator.AND,
                    varExpr("bar"),
                ),
                BinaryOperator.AND,
                intExpr(),
            ),
            parseExpr(varToken("foo"), token(TokenType.AMPERSAND_AMPERSAND, "&&"), varToken("bar"), token(TokenType.AMPERSAND_AMPERSAND, "&&"), intToken())
        )
        assertEquals(
            binExpr(
                varExpr("foo"),
                BinaryOperator.AND,
                binExpr(
                    varExpr("bar"),
                    BinaryOperator.EQUAL,
                    intExpr(),
                ),
            ),
            parseExpr(varToken("foo"), token(TokenType.AMPERSAND_AMPERSAND, "&&"), varToken("bar"), token(TokenType.EQUAL_STRICT, "==="), intToken())
        )
    }

    @Test
    fun `parse equality precedence`() {
        assertEquals(
            binExpr(
                binExpr(
                    varExpr("foo"),
                    BinaryOperator.EQUAL,
                    varExpr("bar"),
                ),
                BinaryOperator.EQUAL,
                intExpr(),
            ),
            parseExpr(varToken("foo"), token(TokenType.EQUAL_STRICT, "==="), varToken("bar"), token(TokenType.EQUAL_STRICT, "==="), intToken())
        )
        assertEquals(
            binExpr(
                varExpr("foo"),
                BinaryOperator.EQUAL,
                binExpr(
                    varExpr("bar"),
                    BinaryOperator.LESS_THAN,
                    intExpr(),
                ),
            ),
            parseExpr(varToken("foo"), token(TokenType.EQUAL_STRICT, "==="), varToken("bar"), token(TokenType.LESS, "<"), intToken())
        )
    }

    @Test
    fun `parse comparison precedence`() {
        assertEquals(
            binExpr(
                binExpr(
                    varExpr("foo"),
                    BinaryOperator.LESS_THAN,
                    varExpr("bar"),
                ),
                BinaryOperator.LESS_THAN,
                intExpr(),
            ),
            parseExpr(varToken("foo"), token(TokenType.LESS, "<"), varToken("bar"), token(TokenType.LESS, "<"), intToken())
        )
        assertEquals(
            binExpr(
                varExpr("foo"),
                BinaryOperator.LESS_THAN,
                binExpr(
                    intExpr(),
                    BinaryOperator.ADD,
                    intExpr(),
                ),
            ),
            parseExpr(varToken("foo"), token(TokenType.LESS, "<"), intToken(), token(TokenType.PLUS, "+"), intToken())
        )
    }

    @Test
    fun `parse term precedence`() {
        assertEquals(
            binExpr(
                binExpr(
                    varExpr("foo"),
                    BinaryOperator.ADD,
                    intExpr(),
                ),
                BinaryOperator.ADD,
                intExpr(),
            ),
            parseExpr(varToken("foo"), token(TokenType.PLUS, "+"), intToken(), token(TokenType.PLUS, "+"), intToken())
        )
        assertEquals(
            binExpr(
                varExpr("foo"),
                BinaryOperator.ADD,
                binExpr(
                    intExpr(),
                    BinaryOperator.MULTIPLY,
                    intExpr(),
                ),
            ),
            parseExpr(varToken("foo"), token(TokenType.PLUS, "+"), intToken(), token(TokenType.STAR, "*"), intToken())
        )
    }

    @Test
    fun `parse factor precedence`() {
        assertEquals(
            binExpr(
                binExpr(
                    varExpr("foo"),
                    BinaryOperator.MULTIPLY,
                    intExpr(),
                ),
                BinaryOperator.MULTIPLY,
                intExpr(),
            ),
            parseExpr(varToken("foo"), token(TokenType.STAR, "*"), intToken(), token(TokenType.STAR, "*"), intToken())
        )
        assertEquals(
            binExpr(
                varExpr("foo"),
                BinaryOperator.MULTIPLY,
                unaryExpr(
                    UnaryOperator.NEGATE,
                    intExpr(),
                ),
            ),
            parseExpr(varToken("foo"), token(TokenType.STAR, "*"), token(TokenType.MINUS, "-"), intToken())
        )
    }

    @Test
    fun `parse unary precedence`() {
        assertEquals(
            unaryExpr(
                UnaryOperator.NEGATE,
                unaryExpr(
                    UnaryOperator.NEGATE,
                    intExpr(),
                ),
            ),
            parseExpr(token(TokenType.MINUS, "-"), token(TokenType.MINUS, "-"), intToken())
        )
        assertEquals(
            unaryExpr(
                UnaryOperator.NEGATE,
                PropertyAccessExpr(
                    varExpr("foo"),
                    "bar",
                    defaultLocation,
                ),
            ),
            parseExpr(token(TokenType.MINUS, "-"), varToken("foo"), token(TokenType.ARROW, "->"), identifierToken("bar"))
        )
    }

    @Test
    fun `parse call precedence`() {
        assertEquals(
            PropertyAccessExpr(
                PropertyAccessExpr(
                    varExpr("foo"),
                    "bar",
                    defaultLocation,
                ),
                "baz",
                defaultLocation,
            ),
            parseExpr(varToken("foo"), token(TokenType.ARROW, "->"), identifierToken("bar"), token(TokenType.ARROW, "->"), identifierToken("baz"))
        )
    }

    @Test
    fun `parse parenthesis`() {
        assertEquals(
            intExpr(),
            parseExpr(*parenthesizedTokens(intToken())),
        )
    }

    @Test
    fun `parse parenthesis priority`() {
        assertEquals(
            BinaryExpr(
                BinaryExpr(
                    intExpr(),
                    BinaryOperator.ADD,
                    intExpr(),
                    defaultLocation,
                ),
                BinaryOperator.MULTIPLY,
                intExpr(),
                defaultLocation,
            ),
            parseExpr(
                *parenthesizedTokens(intToken(), token(TokenType.PLUS, "+"), intToken()),
                token(TokenType.STAR, "*"), intToken(),
            ),
        )
    }

    @Test
    fun `parse invalid parenthesis throws parse exception`() {
        assertFailsWithMessage<ParseException>("Expected ')'") {
            parseExpr(token(TokenType.LPAREN, "("), intToken())
        }
        assertFailsWithMessage<ParseException>("Unexpected token ')'") {
            parseExpr(token(TokenType.RPAREN, ")"))
        }
        assertFailsWithMessage<ParseException>("Unexpected token ')'") {
            parseExpr(*parenthesizedTokens(intToken(), token(TokenType.PLUS, "+")))
        }
    }

    @Test
    fun `parse function call`() {
        assertEquals(
            FunctionCallExpr("foo", emptyList(), defaultLocation),
            parseExpr(identifierToken("foo"), *parenthesizedTokens())
        )
        assertEquals(
            FunctionCallExpr("foo", listOf(intExpr()), defaultLocation),
            parseExpr(identifierToken("foo"), *parenthesizedTokens(intToken()))
        )
        assertEquals(
            FunctionCallExpr("foo", listOf(intExpr(), intExpr()), defaultLocation),
            parseExpr(identifierToken("foo"), *parenthesizedTokens(intToken(), commaToken(), intToken()))
        )
    }

    @Test
    fun `parse invalid function call`() {
        assertFailsWithMessage<ParseException>("Unexpected token ','") {
            parseExpr(identifierToken("foo"), *parenthesizedTokens(commaToken(), intToken()))
        }
        assertFailsWithMessage<ParseException>("Unexpected token ','") {
            parseExpr(identifierToken("foo"), *parenthesizedTokens(intToken(), commaToken(), commaToken()))
        }
        assertFailsWithMessage<ParseException>("Expected ','") {
            parseExpr(identifierToken("foo"), *parenthesizedTokens(intToken(), intToken()))
        }
        assertFailsWithMessage<ParseException>("Expected '('") {
            parseExpr(identifierToken("foo"), intToken(), token(TokenType.RPAREN, ")"))
        }
        assertFailsWithMessage<ParseException>("Expected ','") {
            parseExpr(identifierToken("foo"), token(TokenType.LPAREN, "("), intToken())
        }
    }

    @Test
    fun `parse method call`() {
        assertEquals(
            MethodCallExpr(ThisExpr(defaultLocation), "foo", emptyList(), defaultLocation),
            parseExpr(varToken("this"), token(TokenType.ARROW, "->"), identifierToken("foo"), *parenthesizedTokens())
        )
        assertEquals(
            MethodCallExpr(ThisExpr(defaultLocation), "foo", listOf(intExpr()), defaultLocation),
            parseExpr(varToken("this"), token(TokenType.ARROW, "->"), identifierToken("foo"), *parenthesizedTokens(intToken()))
        )
        assertEquals(
            MethodCallExpr(ThisExpr(defaultLocation), "foo", listOf(intExpr(), intExpr()), defaultLocation),
            parseExpr(varToken("this"), token(TokenType.ARROW, "->"), identifierToken("foo"), *parenthesizedTokens(intToken(), commaToken(), intToken(), commaToken()))
        )
    }

    @Test
    fun `parse invalid method call`() {
        assertFailsWithMessage<ParseException>("Unexpected token ','") {
            parseExpr(varToken("this"), token(TokenType.ARROW, "->"), identifierToken("foo"), *parenthesizedTokens(commaToken(), intToken()))
        }
        assertFailsWithMessage<ParseException>("Unexpected token ','") {
            parseExpr(varToken("this"), token(TokenType.ARROW, "->"), identifierToken("foo"), *parenthesizedTokens(intToken(), commaToken(), commaToken()))
        }
        assertFailsWithMessage<ParseException>("Expected ','") {
            parseExpr(varToken("this"), token(TokenType.ARROW, "->"), identifierToken("foo"), *parenthesizedTokens(intToken(), intToken()))
        }
        assertFailsWithMessage<ParseException>("Expected ';'") {
            parseExpr(varToken("this"), token(TokenType.ARROW, "->"), identifierToken("foo"), intToken(), token(TokenType.RPAREN, ")"))
        }
        assertFailsWithMessage<ParseException>("Expected ','") {
            parseExpr(varToken("this"), token(TokenType.ARROW, "->"), identifierToken("foo"), token(TokenType.LPAREN, "("), intToken())
        }
    }

    @Test
    fun `parse new call`() {
        assertEquals(
            NewExpr("Foo", emptyList(), defaultLocation),
            parseExpr(newToken(), identifierToken("Foo"), *parenthesizedTokens())
        )
        assertEquals(
            NewExpr("Foo", listOf(intExpr()), defaultLocation),
            parseExpr(newToken(), identifierToken("Foo"), *parenthesizedTokens(intToken()))
        )
        assertEquals(
            NewExpr("Foo", listOf(intExpr(), intExpr()), defaultLocation),
            parseExpr(newToken(), identifierToken("Foo"), *parenthesizedTokens(intToken(), commaToken(), intToken(), commaToken()))
        )
    }

    @Test
    fun `parse invalid new call`() {
        assertFailsWithMessage<ParseException>("Unexpected token ','") {
            parseExpr(newToken(), identifierToken("Foo"), *parenthesizedTokens(commaToken(), intToken()))
        }
        assertFailsWithMessage<ParseException>("Unexpected token ','") {
            parseExpr(newToken(), identifierToken("Foo"), *parenthesizedTokens(intToken(), commaToken(), commaToken()))
        }
        assertFailsWithMessage<ParseException>("Expected ','") {
            parseExpr(newToken(), identifierToken("Foo"), *parenthesizedTokens(intToken(), intToken()))
        }
        assertFailsWithMessage<ParseException>("Expected '('") {
            parseExpr(newToken(), identifierToken("Foo"), intToken(), token(TokenType.RPAREN, ")"))
        }
        assertFailsWithMessage<ParseException>("Expected ','") {
            parseExpr(newToken(), identifierToken("Foo"), token(TokenType.LPAREN, "("), intToken())
        }
    }

    @Test
    fun `parse member access on new call`() {
        assertEquals(
            PropertyAccessExpr(NewExpr("Foo", emptyList(), defaultLocation), "bar", defaultLocation),
            parseExpr(
                newToken(), identifierToken("Foo"), *parenthesizedTokens(),
                token(TokenType.ARROW, "->"), identifierToken("bar"),
            )
        )
        assertEquals(
            PropertyAccessExpr(NewExpr("Foo", emptyList(), defaultLocation), "bar", defaultLocation),
            parseExpr(
                *parenthesizedTokens(newToken(), identifierToken("Foo"), *parenthesizedTokens()),
                token(TokenType.ARROW, "->"), identifierToken("bar"),
            )
        )
    }

    @Test
    fun `parse member access chaining`() {
        assertEquals(
            PropertyAccessExpr(
                MethodCallExpr(
                    PropertyAccessExpr(
                        ThisExpr(defaultLocation),
                        "foo",
                        defaultLocation,
                    ),
                    "bar",
                    emptyList(),
                    defaultLocation,
                ),
                "baz",
                defaultLocation,
            ),
            parseExpr(
                varToken("this"), token(TokenType.ARROW, "->"),
                identifierToken("foo"), token(TokenType.ARROW, "->"),
                identifierToken("bar"), *parenthesizedTokens(), token(TokenType.ARROW, "->"),
                identifierToken("baz"),
            )
        )
    }
}
