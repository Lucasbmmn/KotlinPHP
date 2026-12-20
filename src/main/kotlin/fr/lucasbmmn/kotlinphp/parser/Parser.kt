package fr.lucasbmmn.kotlinphp.parser

import fr.lucasbmmn.kotlinphp.ast.decl.ClassDecl
import fr.lucasbmmn.kotlinphp.ast.decl.ClassMemberNode
import fr.lucasbmmn.kotlinphp.ast.decl.ConstructorDecl
import fr.lucasbmmn.kotlinphp.ast.decl.FunctionDecl
import fr.lucasbmmn.kotlinphp.ast.decl.MethodDecl
import fr.lucasbmmn.kotlinphp.ast.decl.ParameterNode
import fr.lucasbmmn.kotlinphp.ast.decl.PropertyDecl
import fr.lucasbmmn.kotlinphp.ast.decl.TopLevelNode
import fr.lucasbmmn.kotlinphp.ast.decl.Visibility
import fr.lucasbmmn.kotlinphp.ast.expr.AssignExpr
import fr.lucasbmmn.kotlinphp.ast.expr.BinaryExpr
import fr.lucasbmmn.kotlinphp.ast.expr.BinaryOperator
import fr.lucasbmmn.kotlinphp.ast.expr.BooleanLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.ExprNode
import fr.lucasbmmn.kotlinphp.ast.expr.FloatLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.FunctionCallExpr
import fr.lucasbmmn.kotlinphp.ast.expr.IntegerLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.MemberAccessExpr
import fr.lucasbmmn.kotlinphp.ast.expr.MethodCallExpr
import fr.lucasbmmn.kotlinphp.ast.expr.NewExpr
import fr.lucasbmmn.kotlinphp.ast.expr.NullLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.PropertyAccessExpr
import fr.lucasbmmn.kotlinphp.ast.expr.StringLiteralExpr
import fr.lucasbmmn.kotlinphp.ast.expr.ThisExpr
import fr.lucasbmmn.kotlinphp.ast.expr.UnaryExpr
import fr.lucasbmmn.kotlinphp.ast.expr.UnaryOperator
import fr.lucasbmmn.kotlinphp.ast.expr.VariableExpr
import fr.lucasbmmn.kotlinphp.ast.stmt.BlockStmt
import fr.lucasbmmn.kotlinphp.ast.stmt.EmptyStmt
import fr.lucasbmmn.kotlinphp.ast.stmt.ExprStmt
import fr.lucasbmmn.kotlinphp.ast.stmt.IfStmt
import fr.lucasbmmn.kotlinphp.ast.stmt.ReturnStmt
import fr.lucasbmmn.kotlinphp.ast.stmt.StmtNode
import fr.lucasbmmn.kotlinphp.ast.stmt.WhileStmt
import fr.lucasbmmn.kotlinphp.ast.type.BuiltinTypeNode
import fr.lucasbmmn.kotlinphp.ast.type.NamedTypeNode
import fr.lucasbmmn.kotlinphp.ast.type.NullableTypeNode
import fr.lucasbmmn.kotlinphp.ast.type.TypeNode
import fr.lucasbmmn.kotlinphp.lexer.Token
import fr.lucasbmmn.kotlinphp.lexer.TokenType

class Parser(private val tokens: List<Token>) {
    private var current: Int = 0

    init {
        require(tokens.isNotEmpty()) { "Expected at least one token" }
        require(tokens.lastOrNull()?.type == TokenType.EOF) { "Expected EOF token at end of file" }
    }

    fun parse(): List<TopLevelNode> {
        consume(TokenType.OPEN_TAG, "Expected open tag")
        val topLevelNodes = mutableListOf<TopLevelNode>()
        while (!isAtEnd()) {
            topLevelNodes.add(parseTopLevelNode())
        }
        return topLevelNodes
    }

    private fun parseTopLevelNode(): TopLevelNode = when (peek().type) {
        TokenType.FUNCTION -> parseFunctionDecl()
        TokenType.CLASS -> parseClassDecl()
        else -> parseStatement()
    }

    private fun parseClassDecl(): ClassDecl {
        val classToken = consume(TokenType.CLASS, "Expected 'class' keyword")
        val name = consume(TokenType.IDENTIFIER, "Expected class name after 'class' keyword")
        if (check(TokenType.IMPLEMENTS, TokenType.EXTENDS)) throw ParseException("Inheritance is not supported yet", peek().location)
        val memberDecls = parseMemberDecls()
        return ClassDecl(
            name.lexeme,
            memberDecls,
            classToken.location,
        )
    }

    private fun parseMemberDecls(): List<ClassMemberNode> {
        val members = mutableListOf<ClassMemberNode>()
        consume(TokenType.LBRACE, "Expected '{' after class name")
        while (!check(TokenType.RBRACE) && !isAtEnd()) {
            members.add(parseMemberDecl())
        }
        consume(TokenType.RBRACE, "Expected '}' after class members")
        return members
    }

    private fun parseMemberDecl(): ClassMemberNode {
        val visibility = if (check(TokenType.PUBLIC, TokenType.PRIVATE, TokenType.PROTECTED)) advance() else null
        val token = peek()
        return if (token.type == TokenType.FUNCTION) {
            parseClassFunctionMemberDecl(visibility)
        } else if (visibility != null && isTypeStart(token, true)) {
            parsePropertyDecl(visibility)
        } else {
            throw ParseException("Expected method or property declaration", visibility?.location ?: peek().location)
        }
    }

    private fun parseClassFunctionMemberDecl(visibility: Token?): ClassMemberNode {
        val functionToken = consume(TokenType.FUNCTION, "Expected 'function' keyword")
        val name = consume(TokenType.IDENTIFIER, "Expected method name after 'function' keyword")
        return if (name.lexeme.equals("__construct", ignoreCase = true)) parseConstructorDecl(visibility, functionToken) else parseMethodDecl(visibility, functionToken, name)
    }

    private fun parseConstructorDecl(visibility: Token?, functionToken: Token): ConstructorDecl {
        val parameters = parseParameters()
        if (check(TokenType.COLON)) throw ParseException("Constructor cannot have return type", peek().location)
        val body = parseBlockStmt()
        return ConstructorDecl(
            visibilityFromToken(visibility),
            parameters,
            body,
            visibility?.location ?: functionToken.location,
        )
    }

    private fun parseMethodDecl(visibility: Token?, functionToken: Token, nameToken: Token): MethodDecl {
        val parameters = parseParameters()
        consume(TokenType.COLON, "Expected ':' after function parameters")
        val returnType = parseType(true)
        val body = parseBlockStmt()
        return MethodDecl(
            visibilityFromToken(visibility),
            nameToken.lexeme,
            parameters,
            returnType,
            body,
            visibility?.location ?: functionToken.location,
        )
    }

    private fun parsePropertyDecl(visibility: Token): PropertyDecl {
        val type = parseType()
        val name = consume(TokenType.VARIABLE, "Expected property name after type")
        val initializer: ExprNode? = if (match(TokenType.ASSIGN)) parseExpression() else null
        consume(TokenType.SEMICOLON, "Expected ';' after property declaration")
        return PropertyDecl(
            visibilityFromToken(visibility),
            type,
            name.lexeme.removePrefix("$"),
            initializer,
            visibility.location,
        )
    }

    private fun parseFunctionDecl(): FunctionDecl {
        val functionToken = consume(TokenType.FUNCTION, "Expected 'function' keyword")
        val name = consume(TokenType.IDENTIFIER, "Expected function name after 'function' keyword")
        val parameters = parseParameters()
        consume(TokenType.COLON, "Expected ':' after function parameters")
        val returnType = parseType(true)
        val body = parseBlockStmt()
        return FunctionDecl(
            name.lexeme,
            parameters,
            returnType,
            body,
            functionToken.location,
        )
    }

    private fun parseParameters(): List<ParameterNode> {
        val params = mutableListOf<ParameterNode>()
        consume(TokenType.LPAREN, "Expected '(' after function name")
        if (!match(TokenType.RPAREN)) {
            do {
                val type = parseType()
                val name = consume(TokenType.VARIABLE, "Expected parameter name")
                val defaultValue: ExprNode? = if (match(TokenType.ASSIGN)) parseExpression() else null
                params.add(ParameterNode(
                    type,
                    name.lexeme.removePrefix("$"),
                    defaultValue,
                    type.location,
                ))
            } while (match(TokenType.COMMA) && !check(TokenType.RPAREN))
            consume(TokenType.RPAREN, "Expected ')' after parameters")
        }
        return params
    }

    private fun visibilityFromToken(token: Token?): Visibility = when (token?.type) {
        TokenType.PUBLIC -> Visibility.PUBLIC
        TokenType.PRIVATE -> Visibility.PRIVATE
        TokenType.PROTECTED -> Visibility.PROTECTED
        null -> Visibility.PUBLIC
        else -> throw ParseException("Unexpected token type: ${token.type}", token.location)
    }

    private fun parseType(allowVoid: Boolean = false): TypeNode {
        return if (check(TokenType.QUESTION)) {
            val question = advance()
            val innerType = parseBaseType(false)
            NullableTypeNode(innerType, question.location)
        } else {
            parseBaseType(allowVoid)
        }
    }

    private fun parseBaseType(allowVoid: Boolean = false): TypeNode {
        val token = advance()
        return when (token.type) {
            TokenType.INT -> BuiltinTypeNode(BuiltinTypeNode.Kind.INT, token.location)
            TokenType.FLOAT -> BuiltinTypeNode(BuiltinTypeNode.Kind.FLOAT, token.location)
            TokenType.STRING -> BuiltinTypeNode(BuiltinTypeNode.Kind.STRING, token.location)
            TokenType.BOOL -> BuiltinTypeNode(BuiltinTypeNode.Kind.BOOL, token.location)
            TokenType.VOID -> if (allowVoid) BuiltinTypeNode(BuiltinTypeNode.Kind.VOID, token.location) else throw ParseException("Type 'void' is not allowed here", token.location)
            TokenType.IDENTIFIER -> NamedTypeNode(token.lexeme, token.location)
            else -> throw ParseException("Expected type", token.location)
        }
    }

    private fun isTypeStart(token: Token, allowVoid: Boolean = false): Boolean = when (token.type) {
        TokenType.INT,
        TokenType.FLOAT,
        TokenType.STRING,
        TokenType.BOOL,
        TokenType.QUESTION,
        TokenType.IDENTIFIER -> true
        TokenType.VOID -> allowVoid
        else -> false
    }

    private fun parseStatement(): StmtNode = when (peek().type) {
        TokenType.IF -> parseIfStmt()
        TokenType.WHILE -> parseWhileStmt()
        TokenType.RETURN -> parseReturnStmt()
        TokenType.LBRACE -> parseBlockStmt()
        TokenType.SEMICOLON -> parseEmptyStmt()
        else -> parseExpressionStatement()
    }

    private fun parseBlockStmt(): BlockStmt {
        val leftBrace = consume(TokenType.LBRACE, "Expected '{'")
        val statements = mutableListOf<StmtNode>()
        while (!check(TokenType.RBRACE) && !isAtEnd()) {
            statements.add(parseStatement())
        }
        consume(TokenType.RBRACE, "Expected '}'")
        return BlockStmt(statements, leftBrace.location)
    }

    private fun parseEmptyStmt(): EmptyStmt {
        val semicolon = consume(TokenType.SEMICOLON, "Expected ';'")
        return EmptyStmt(semicolon.location)
    }

    private fun parseIfStmt(): IfStmt {
        val ifToken = if (check(TokenType.IF, TokenType.ELSEIF)) advance() else throw ParseException("Expected 'if' or 'elseif' keyword", peek().location)
        consume(TokenType.LPAREN, "Expected '(' after 'if' keyword")
        val condition = parseExpression()
        consume(TokenType.RPAREN, "Expected ')' after condition")
        val thenBranch = parseStatement()
        var elseBranch: StmtNode? = null
        if (match(TokenType.ELSE)) {
            elseBranch = parseStatement()
        } else if (check(TokenType.ELSEIF)) {
            elseBranch = parseIfStmt()
        }
        return IfStmt(
            condition,
            thenBranch,
            elseBranch,
            ifToken.location,
        )
    }

    private fun parseWhileStmt(): WhileStmt {
        val whileToken = consume(TokenType.WHILE, "Expected 'while' keyword")
        consume(TokenType.LPAREN, "Expected '(' after 'while' keyword")
        val condition = parseExpression()
        consume(TokenType.RPAREN, "Expected ')' after condition")
        val body = parseStatement()
        return WhileStmt(
            condition,
            body,
            whileToken.location,
        )
    }

    private fun parseReturnStmt(): ReturnStmt {
        val returnToken = consume(TokenType.RETURN, "Expected 'return' keyword")
        val value = if (!check(TokenType.SEMICOLON)) parseExpression() else null
        consume(TokenType.SEMICOLON, "Expected ';' after return value")
        return ReturnStmt(
            value,
            returnToken.location,
        )
    }

    private fun parseExpressionStatement(): StmtNode {
        val expr = parseExpression()
        consume(TokenType.SEMICOLON, "Expected ';' after expression")
        return ExprStmt(expr, expr.location)
    }

    private fun parseExpression(precedence: Precedence = Precedence.NONE): ExprNode {
        var left = parsePrefix()
        while (precedence < infixPrecedenceFromToken(peek())) {
            left = parseInfix(left)
        }
        return left
    }

    private fun infixPrecedenceFromToken(token: Token): Precedence = when (token.type) {
        TokenType.ASSIGN -> Precedence.ASSIGN
        TokenType.PIPE_PIPE -> Precedence.OR
        TokenType.AMPERSAND_AMPERSAND -> Precedence.AND
        TokenType.EQUAL_STRICT, TokenType.NOT_EQUAL_STRICT -> Precedence.EQUALITY
        TokenType.LESS, TokenType.LESS_EQUAL, TokenType.GREATER, TokenType.GREATER_EQUAL -> Precedence.COMPARISON
        TokenType.PLUS, TokenType.MINUS, TokenType.DOT -> Precedence.TERM
        TokenType.STAR, TokenType.SLASH, TokenType.PERCENT -> Precedence.FACTOR
        TokenType.ARROW -> Precedence.CALL
        else -> Precedence.NONE
    }

    private fun parsePrefix(): ExprNode = when (peek().type) {
        TokenType.INT_LITERAL,
        TokenType.FLOAT_LITERAL,
        TokenType.STRING_LITERAL,
        TokenType.TRUE,
        TokenType.FALSE,
        TokenType.NULL -> parseLiteral()
        TokenType.VARIABLE -> parseVariable()
        TokenType.LPAREN -> parseGrouping()
        TokenType.MINUS,
        TokenType.BANG -> parseUnary()
        TokenType.NEW -> parseNew()
        TokenType.IDENTIFIER -> parseIdentifier()
        else -> throw ParseException("Unexpected token '${peek().lexeme}', expected expression", peek().location)
    }

    private fun parseLiteral(): ExprNode {
        val token = advance()
        return when (token.type) {
            TokenType.INT_LITERAL -> IntegerLiteralExpr(
                requireNotNull(token.literal as? Long) { "Expected Long literal for INT_LITERAL at line ${token.location.line}, column ${token.location.column}, got ${token.literal}" },
                token.location,
            )
            TokenType.FLOAT_LITERAL -> FloatLiteralExpr(
                requireNotNull(token.literal as? Double) { "Expected Double literal for FLOAT_LITERAL at line ${token.location.line}, column ${token.location.column}, got ${token.literal}" },
                token.location,
            )
            TokenType.STRING_LITERAL -> StringLiteralExpr(
                requireNotNull(token.literal as? String) { "Expected String literal for STRING_LITERAL at line ${token.location.line}, column ${token.location.column}, got ${token.literal}" },
                token.location,
            )
            TokenType.TRUE -> BooleanLiteralExpr(true, token.location)
            TokenType.FALSE -> BooleanLiteralExpr(false, token.location)
            TokenType.NULL -> NullLiteralExpr(token.location)
            else -> throw ParseException("Expected literal", token.location)
        }
    }

    private fun parseVariable(): ExprNode {
        val token = if (check(TokenType.VARIABLE)) advance() else throw ParseException("Expected variable", peek().location)
        return if (token.lexeme == "\$this") ThisExpr(token.location) else VariableExpr(token.lexeme.removePrefix("$"), token.location)
    }

    private fun parseGrouping(): ExprNode {
        consume(TokenType.LPAREN, "Expected '(' after grouping expression")
        val innerExpr = parseExpression()
        consume(TokenType.RPAREN, "Expected ')' after grouping expression")
        return innerExpr
    }

    private fun parseUnary(): ExprNode {
        val operator = if (check(TokenType.MINUS, TokenType.BANG)) advance() else throw ParseException("Expected unary operator", peek().location)
        val right = parseExpression(Precedence.UNARY)
        return UnaryExpr(
            unaryOperatorFromToken(operator),
            right,
            operator.location,
        )
    }

    private fun parseNew(): ExprNode {
        val newToken = consume(TokenType.NEW, "Expected 'new' keyword")
        val className = consume(TokenType.IDENTIFIER, "Expected class name after 'new' keyword")
        val arguments = parseArguments()
        return NewExpr(
            className.lexeme,
            arguments,
            newToken.location,
        )
    }

    private fun parseIdentifier(): FunctionCallExpr {
        val identifier = consume(TokenType.IDENTIFIER, "Expected identifier")
        val arguments = parseArguments()
        return FunctionCallExpr(
            identifier.lexeme,
            arguments,
            identifier.location,
        )
    }

    private fun parseInfix(left: ExprNode): ExprNode = when (peek().type) {
        TokenType.PLUS,
        TokenType.MINUS,
        TokenType.STAR,
        TokenType.SLASH,
        TokenType.PERCENT,
        TokenType.DOT,
        TokenType.EQUAL_STRICT,
        TokenType.NOT_EQUAL_STRICT,
        TokenType.LESS,
        TokenType.GREATER,
        TokenType.LESS_EQUAL,
        TokenType.GREATER_EQUAL,
        TokenType.AMPERSAND_AMPERSAND,
        TokenType.PIPE_PIPE -> parseBinaryExpression(left)
        TokenType.ASSIGN -> parseAssignment(left)
        TokenType.ARROW -> parseMemberAccess(left)
        else -> throw ParseException("Unexpected token", peek().location)
    }

    private fun parseBinaryExpression(left: ExprNode): BinaryExpr {
        val operatorToken = advance()
        val operator = binaryOperatorFromToken(operatorToken)
        val operatorPrecedence = infixPrecedenceFromToken(operatorToken)
        return BinaryExpr(left, operator, parseExpression(operatorPrecedence), left.location)
    }

    private fun parseAssignment(left: ExprNode): AssignExpr {
        if (left !is VariableExpr && left !is PropertyAccessExpr) {
            throw ParseException("Invalid assignment target", left.location)
        }
        consume(TokenType.ASSIGN, "Expected '=' after assignment target")
        return AssignExpr(left, parseExpression(Precedence.NONE), left.location)
    }

    private fun parseMemberAccess(left: ExprNode): MemberAccessExpr { // I've added sealed interface MemberAccessExpr : ExprNode { val objectExpr: ExprNode }
        consume(TokenType.ARROW, "Expected '->'")
        val identifier = consume(TokenType.IDENTIFIER, "Expected identifier")
        return if (check(TokenType.LPAREN)) {
            MethodCallExpr(
                left,
                identifier.lexeme,
                parseArguments(),
                left.location,
            )
        } else {
            PropertyAccessExpr(
                left,
                identifier.lexeme,
                left.location,
            )
        }
    }

    private fun parseArguments(): List<ExprNode> {
        consume(TokenType.LPAREN, "Expected '(' before arguments")
        val arguments = mutableListOf<ExprNode>()
        while (!check(TokenType.RPAREN) && !isAtEnd()) {
            arguments.add(parseExpression())
            if (!check(TokenType.RPAREN)) consume(TokenType.COMMA, "Expected ',' between arguments")
        }
        consume(TokenType.RPAREN, "Expected ')' after arguments")
        return arguments
    }

    private fun unaryOperatorFromToken(token: Token): UnaryOperator = when (token.type) {
        TokenType.MINUS -> UnaryOperator.NEGATE
        TokenType.BANG -> UnaryOperator.NOT
        else -> throw ParseException("Expected unary operator", token.location)
    }

    private fun binaryOperatorFromToken(token: Token): BinaryOperator = when (token.type) {
        TokenType.PLUS -> BinaryOperator.ADD
        TokenType.MINUS -> BinaryOperator.SUBTRACT
        TokenType.STAR -> BinaryOperator.MULTIPLY
        TokenType.SLASH -> BinaryOperator.DIVIDE
        TokenType.PERCENT -> BinaryOperator.MODULO
        TokenType.DOT -> BinaryOperator.CONCAT
        TokenType.EQUAL_STRICT -> BinaryOperator.EQUAL
        TokenType.NOT_EQUAL_STRICT -> BinaryOperator.NOT_EQUAL
        TokenType.LESS -> BinaryOperator.LESS_THAN
        TokenType.GREATER -> BinaryOperator.GREATER_THAN
        TokenType.LESS_EQUAL -> BinaryOperator.LESS_EQUAL
        TokenType.GREATER_EQUAL -> BinaryOperator.GREATER_EQUAL
        TokenType.AMPERSAND_AMPERSAND -> BinaryOperator.AND
        TokenType.PIPE_PIPE -> BinaryOperator.OR
        else -> throw ParseException("Invalid binary operator", token.location)
    }

    private fun peek(): Token = tokens[current]

    private fun isAtEnd(): Boolean = peek().type == TokenType.EOF

    private fun advance(): Token {
        val token = peek()
        if (!isAtEnd()) current++
        return token
    }

    private fun check(type: TokenType): Boolean = peek().type == type

    private fun check(vararg types: TokenType): Boolean = types.any { check(it) }

    private fun match(type: TokenType): Boolean {
        if (!check(type)) return false
        advance()
        return true
    }

    private fun consume(type: TokenType, errorMessage: String): Token {
        if (check(type)) return advance()
        throw ParseException(errorMessage, peek().location)
    }
}
