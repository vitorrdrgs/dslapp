
package com.dslapp.parser.ast;

public class VarDecl implements Stmt {
    public final String typeName; // "number" | "text" | "boolean" | "list"
    public final String name;
    public final Expr initializer;

    public VarDecl(String typeName, String name, Expr initializer) {
        this.typeName = typeName;
        this.name = name;
        this.initializer = initializer;
    }
}
