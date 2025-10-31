
package com.dslapp.parser.ast;

import java.util.List;

public class ListLiteral implements Expr {
    public final java.util.List<Expr> elements;
    public ListLiteral(java.util.List<Expr> elements) { this.elements = elements; }
}
