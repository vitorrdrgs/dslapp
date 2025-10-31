
package com.dslapp.parser.ast;

public class Literal implements Expr {
    public final Object value;
    public Literal(Object value) { this.value = value; }
}
