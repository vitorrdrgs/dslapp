
package com.dslapp.parser.ast;

public class Print implements Stmt {
    public final Expr value;
    public Print(Expr value) { this.value = value; }
}
