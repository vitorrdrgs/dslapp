
package com.dslapp.runtime;

import com.dslapp.parser.ast.*;
import com.dslapp.model.TokenType;
import com.dslapp.repository.MemoryRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Interpreter {
    private final MemoryRepository memory;
    private final List<String> output;

    public Interpreter(MemoryRepository memory) {
        this.memory = memory;
        this.output = new ArrayList<>();
    }

    public List<String> getOutput() { return output; }

    public void execute(List<Stmt> stmts) {
        for (Stmt s : stmts) {
            exec(s);
        }
    }

    private void exec(Stmt s) {
        if (s instanceof VarDecl vd) {
            Object value = vd.initializer == null ? defaultForType(vd.typeName) : eval(vd.initializer);
            memory.setVariable(vd.name, castToType(vd.typeName, value));
            return;
        }
        if (s instanceof Assign asg) {
            Object value = eval(asg.value);
            Object existing = memory.getVariable(asg.name);
            if (existing == null) {
                memory.setVariable(asg.name, value);
            } else {
                memory.setVariable(asg.name, castLike(existing, value));
            }
            return;
        }
        if (s instanceof Print p) {
            Object v = eval(p.value);
            output.add(stringify(v));
            return;
        }
        throw new DslRuntimeException("Unknown statement type: " + s.getClass().getSimpleName());
    }

    private Object eval(Expr e) {
        if (e instanceof Literal lit) return lit.value;
        if (e instanceof Variable v) {
            Object value = memory.getVariable(v.name);
            if (value == null) throw new DslRuntimeException("Undefined variable '" + v.name + "'");
            return value;
        }
        if (e instanceof ListLiteral ll) {
            List<Object> vals = new ArrayList<>();
            for (Expr sub : ll.elements) vals.add(eval(sub));
            return vals;
        }
        if (e instanceof Binary b) {
            Object l = eval(b.left);
            Object r = eval(b.right);
            return switch (b.op) {
                case PLUS -> plus(l, r);
                case MINUS -> num(l) - num(r);
                case STAR -> num(l) * num(r);
                case SLASH -> {
                    double denom = num(r);
                    if (denom == 0) throw new DslRuntimeException("Division by zero");
                    yield num(l) / denom;
                }
                default -> throw new DslRuntimeException("Unsupported operator: " + b.op);
            };
        }
        throw new DslRuntimeException("Unknown expression type: " + e.getClass().getSimpleName());
    }

    private Object plus(Object a, Object b) {
        if (a instanceof String || b instanceof String) return stringify(a) + stringify(b);
        if (a instanceof Double && b instanceof Double) return (Double)a + (Double)b;
        if (a instanceof List && b instanceof List) {
            List<Object> res = new ArrayList<>((List<?>) a);
            res.addAll((List<?>) b);
            return res;
        }
        throw new DslRuntimeException("Unsupported '+' operands: " + a.getClass() + " and " + b.getClass());
    }

    private double num(Object o) {
        if (o instanceof Double d) return d;
        if (o instanceof Integer i) return i.doubleValue();
        throw new DslRuntimeException("Expected number, got " + o.getClass());
    }

    private Object defaultForType(String type) {
        return switch (type) {
            case "number" -> 0.0;
            case "text" -> "";
            case "boolean" -> false;
            case "list" -> new ArrayList<>();
            default -> null;
        };
    }

    private Object castToType(String type, Object value) {
        try {
            return switch (type) {
                case "number" -> (value instanceof Double d) ? d : Double.valueOf(value.toString());
                case "text" -> stringify(value);
                case "boolean" -> (value instanceof Boolean b) ? b : Boolean.valueOf(value.toString());
                case "list" -> (value instanceof List<?>) ? value : List.of(value);
                default -> value;
            };
        } catch (Exception ex) {
            throw new DslRuntimeException("Cannot cast value '" + value + "' to " + type);
        }
    }

    private Object castLike(Object existing, Object value) {
        if (existing instanceof Double) return castToType("number", value);
        if (existing instanceof String) return castToType("text", value);
        if (existing instanceof Boolean) return castToType("boolean", value);
        if (existing instanceof List) return castToType("list", value);
        return value;
    }

    private String stringify(Object v) {
        if (v == null) return "null";
        if (v instanceof Double d) {
            if (d == Math.rint(d)) return String.valueOf(d.longValue());
        }
        return v.toString();
    }
}
