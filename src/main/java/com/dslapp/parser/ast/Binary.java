
package com.dslapp.parser.ast;

import com.dslapp.model.TokenType;

public class Binary implements Expr {
    public final Expr left;
    public final TokenType op;
    public final Expr right;

    public Binary(Expr left, TokenType op, Expr right) {
        this.left = left;
        this.op = op;
        this.right = right;
    }
}
