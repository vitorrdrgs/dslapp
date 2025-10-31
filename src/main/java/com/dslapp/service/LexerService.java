/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.dslapp.service;
import com.dslapp.model.Token;
import com.dslapp.model.TokenType;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Vitor Rodrigues
 */

public class LexerService {

    private final String input;
    private int pos = 0;
    private final int length;

    public LexerService(String input) {
        this.input = input;
        this.length = input.length();
    }

    private char peek() {
        return pos < length ? input.charAt(pos) : '\0';
    }

    private char advance() {
        return pos < length ? input.charAt(pos++) : '\0';
    }

    private void skipWhitespace() {
        while (Character.isWhitespace(peek())) advance();
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while (pos < length) {
            skipWhitespace();
            char c = peek();

            if (c == '\0') break;

            if (Character.isLetter(c)) {
                String word = readWord();
                tokens.add(keywordOrIdentifier(word));
                continue;
            } else if (Character.isDigit(c)) {
                tokens.add(new Token(TokenType.NUMBER, readNumber()));
                continue;
            } else if (c == '"') {
                tokens.add(new Token(TokenType.STRING, readString()));
                continue;
            } else {
                switch (c) {
                    case '=' -> { advance(); tokens.add(new Token(TokenType.ASSIGN, "=")); }
                    case '+' -> { advance(); tokens.add(new Token(TokenType.PLUS, "+")); }
                    case '-' -> { advance(); tokens.add(new Token(TokenType.MINUS, "-")); }
                    case '*' -> { advance(); tokens.add(new Token(TokenType.STAR, "*")); }
                    case '/' -> { advance(); tokens.add(new Token(TokenType.SLASH, "/")); }
                    case ';' -> { advance(); tokens.add(new Token(TokenType.SEMICOLON, ";")); }
                    case ',' -> { advance(); tokens.add(new Token(TokenType.COMMA, ",")); }
                    case '[' -> { advance(); tokens.add(new Token(TokenType.LBRACKET, "[")); }
                    case ']' -> { advance(); tokens.add(new Token(TokenType.RBRACKET, "]")); }
                    default -> throw new RuntimeException(
                        "Unexpected character: '" + c + "' (code=" + (int)c + ")"
                    );
                }
            }
        }

        tokens.add(new Token(TokenType.EOF, ""));
        return tokens;
    }


    private String readWord() {
        StringBuilder sb = new StringBuilder();
        while (Character.isLetterOrDigit(peek())) {
            sb.append(advance());
        }
        return sb.toString();
    }

    private String readNumber() {
        StringBuilder sb = new StringBuilder();
        while (Character.isDigit(peek())) {
            sb.append(advance());
        }
        return sb.toString();
    }

    private String readString() {
        advance();
        StringBuilder sb = new StringBuilder();
        while (peek() != '"' && peek() != '\0') {
            sb.append(advance());
        }
        advance();
        return sb.toString();
    }

    private Token keywordOrIdentifier(String word) {
        return switch (word) {
            case "number" -> new Token(TokenType.NUMBER, word);
            case "text"   -> new Token(TokenType.TEXT, word);
            case "boolean"-> new Token(TokenType.BOOLEAN, word);
            case "list"   -> new Token(TokenType.LIST, word);
            case "true"   -> new Token(TokenType.TRUE, word);
            case "false"  -> new Token(TokenType.FALSE, word);
            default       -> new Token(TokenType.IDENTIFIER, word);
        };
    }
}

