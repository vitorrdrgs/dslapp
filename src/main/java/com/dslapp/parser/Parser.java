
package com.dslapp.parser;

import com.dslapp.model.Token;
import com.dslapp.model.TokenType;
import com.dslapp.parser.ast.*;

import java.util.ArrayList;
import java.util.List;

public class Parser {
    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public List<Stmt> parse() {
        List<Stmt> stmts = new ArrayList<>();
        while (!isAtEnd()) {
            stmts.add(declarationOrStatement());
        }
        return stmts;
    }

    private Stmt declarationOrStatement() {
        if (match(TokenType.NUMBER)) return varDecl("number");
        if (match(TokenType.TEXT))   return varDecl("text");
        if (match(TokenType.BOOLEAN))return varDecl("boolean");
        if (match(TokenType.LIST))   return varDecl("list");
        if (match(TokenType.IDENTIFIER)) {
            Token ident = previous();
            if (check(TokenType.ASSIGN)) {
                advance();
                Expr value = expression();
                consume(TokenType.SEMICOLON, "Expected ';' after assignment.");
                return new Assign(ident.getValue(), value);
            } else if ("print".equals(ident.getValue())) {
                Expr value = expression();
                consume(TokenType.SEMICOLON, "Expected ';' after print.");
                return new Print(value);
            } else {
                throw error("Unexpected identifier '" + ident.getValue() + "'. Use assignment with '='.");
            }
        }
        throw error("Unexpected token: " + peek());
    }

    private Stmt varDecl(String typeName) {
        Token name = consume(TokenType.IDENTIFIER, "Expected variable name.");
        Expr init = null;
        if (match(TokenType.ASSIGN)) {
            init = expression();
        }
        consume(TokenType.SEMICOLON, "Expected ';' after declaration.");
        return new VarDecl(typeName, name.getValue(), init);
    }

    private Expr expression() {
        return additive();
    }

    private Expr additive() {
        Expr expr = multiplicative();
        while (match(TokenType.PLUS, TokenType.MINUS)) {
            TokenType op = previous().getType();
            Expr right = multiplicative();
            expr = new Binary(expr, op, right);
        }
        return expr;
    }

    private Expr multiplicative() {
        Expr expr = unary();
        while (match(TokenType.STAR, TokenType.SLASH)) {
            TokenType op = previous().getType();
            Expr right = unary();
            expr = new Binary(expr, op, right);
        }
        return expr;
    }

    private Expr unary() {
        return primary();
    }

    private Expr primary() {
        if (match(TokenType.NUMBER)) {
            return new Literal(Double.valueOf(previous().getValue()));
        }
        if (match(TokenType.STRING)) {
            return new Literal(previous().getValue());
        }
        if (match(TokenType.TRUE))  return new Literal(Boolean.TRUE);
        if (match(TokenType.FALSE)) return new Literal(Boolean.FALSE);
        if (match(TokenType.LBRACKET)) {
            List<Expr> elements = new ArrayList<>();
            if (!check(TokenType.RBRACKET)) {
                do {
                    elements.add(expression());
                } while (match(TokenType.COMMA));
            }
            consume(TokenType.RBRACKET, "Expected ']' after list elements.");
            return new ListLiteral(elements);
        }
        if (match(TokenType.IDENTIFIER)) {
            return new Variable(previous().getValue());
        }
        throw error("Expected expression, got: " + peek());
    }

    private boolean match(TokenType... types) {
        for (TokenType t : types) {
            if (check(t)) { advance(); return true; }
        }
        return false;
    }

    private Token consume(TokenType type, String message) {
        if (check(type)) return advance();
        throw error(message + " Found: " + peek());
    }

    private boolean check(TokenType type) {
        if (isAtEnd()) return false;
        return peek().getType() == type;
    }

    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    private boolean isAtEnd() {
        return peek().getType() == TokenType.EOF;
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    private ParseException error(String message) {
        return new ParseException(message + " at token index " + current);
    }
}
