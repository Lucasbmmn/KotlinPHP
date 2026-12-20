package fr.lucasbmmn.kotlinphp.parser

import fr.lucasbmmn.kotlinphp.ast.decl.ClassDecl
import fr.lucasbmmn.kotlinphp.ast.decl.ClassMemberNode
import fr.lucasbmmn.kotlinphp.ast.decl.ParameterNode
import fr.lucasbmmn.kotlinphp.ast.expr.ExprNode
import fr.lucasbmmn.kotlinphp.ast.expr.IntegerLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.VariableExpr
import fr.lucasbmmn.kotlinphp.ast.stmt.BlockStmt
import fr.lucasbmmn.kotlinphp.ast.stmt.StmtNode
import fr.lucasbmmn.kotlinphp.ast.type.BuiltinTypeNode
import fr.lucasbmmn.kotlinphp.ast.type.NamedTypeNode
import fr.lucasbmmn.kotlinphp.ast.type.NullableTypeNode
import fr.lucasbmmn.kotlinphp.ast.type.TypeNode
import fr.lucasbmmn.kotlinphp.lexer.SourceLocation
import fr.lucasbmmn.kotlinphp.lexer.Token
import fr.lucasbmmn.kotlinphp.lexer.TokenType
import kotlin.test.assertContains
import kotlin.test.assertFailsWith
import kotlin.test.assertIs


// General parsing tests helpers

internal fun parser(vararg tokens: Token): Parser {
    val fileTokens = mutableListOf(token(TokenType.OPEN_TAG))
    fileTokens.addAll(tokens)
    fileTokens.add(token(TokenType.EOF))
    return Parser(fileTokens)
}

internal fun token(type: TokenType, lexeme: String = "", literal: Any? = null): Token =
    Token(type, lexeme, literal, defaultLocation)

internal fun identifierToken(name: String = "foo") = token(TokenType.IDENTIFIER, name)

internal fun intToken(value: Long = 42L) = token(TokenType.INT_LITERAL, value.toString(), value)

internal fun varToken(name: String = "foo") = token(TokenType.VARIABLE, "$$name", null)

internal fun intKeywordToken() = token(TokenType.INT, "int")

internal fun functionToken() = token(TokenType.FUNCTION, "function")

internal fun semicolonToken() = token(TokenType.SEMICOLON, ";")

internal fun colonToken() = token(TokenType.COLON, ":")

internal fun commaToken() = token(TokenType.COMMA, ",")

internal fun assignToken() = token(TokenType.ASSIGN, "=")

internal fun questionToken() = token(TokenType.QUESTION, "?")

internal fun parenthesizedTokens(vararg tokens: Token) = arrayOf(token(TokenType.LPAREN, "(", null), *tokens, token(
    TokenType.RPAREN, ")", null))

internal fun bracedTokens(vararg tokens: Token) = arrayOf(token(TokenType.LBRACE, "{", null), *tokens, token(TokenType.RBRACE, "}", null))

internal fun intExpr(value: Long = 42L) = IntegerLiteralExpr(value, defaultLocation)

internal fun varExpr(name: String = "foo") = VariableExpr(name, defaultLocation)

internal fun blockStmt(vararg stmts: StmtNode) = BlockStmt(stmts.toList(), defaultLocation)

internal fun builtinTypeNode(type: BuiltinTypeNode.Kind) = BuiltinTypeNode(type, defaultLocation)

internal fun namedTypeNode(name: String = "Foo") = NamedTypeNode(name, defaultLocation)

internal fun nullableTypeNode(type: TypeNode) = NullableTypeNode(type, defaultLocation)

internal fun parameterNode(type: TypeNode, name: String = "foo", defaultValue: ExprNode? = null) = ParameterNode(type, name, defaultValue, defaultLocation)

internal inline fun <reified T : Throwable> assertFailsWithMessage(messageContains: String = "", block: () -> Any?): T {
    val exception = assertFailsWith<T> { block() }
    assertContains(exception.message ?: "", messageContains, true)
    return exception
}

internal val defaultLocation = SourceLocation(1, 1)

// Class parsing tests helpers

internal fun parseClassDecl(vararg tokens: Token): ClassDecl {
    val parsed = parser(classToken(), identifierToken("Foo"), *bracedTokens(*tokens)).parse()
    return assertIs<ClassDecl>(parsed.single())
}

internal fun classToken() = token(TokenType.CLASS, "class")

internal fun publicToken() = token(TokenType.PUBLIC, "public")

internal fun privateToken() = token(TokenType.PRIVATE, "private")

internal fun classDecl(vararg members: ClassMemberNode) = ClassDecl("Foo", members.toList(), defaultLocation)