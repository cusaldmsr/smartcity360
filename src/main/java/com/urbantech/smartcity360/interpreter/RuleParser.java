package com.urbantech.smartcity360.interpreter;

import com.urbantech.smartcity360.interpreter.Tokenizer.Token;
import com.urbantech.smartcity360.interpreter.Tokenizer.Type;

import java.util.List;

/**
 * Step 2 of parsing: a recursive descent parser. One method per grammar rule,
 * so the shape of the code mirrors the grammar. Precedence: NOT > AND > OR.
 *
 *   rule       := orExpr
 *   orExpr     := andExpr ( "OR" andExpr )*
 *   andExpr    := notExpr ( "AND" notExpr )*
 *   notExpr    := "NOT" notExpr | primary
 *   primary    := "(" orExpr ")" | comparison
 *   comparison := VARIABLE operator value
 *   operator   := ">" | ">=" | "<" | "<=" | "==" | "!="
 *   value      := NUMBER | WORD | "text"
 */
public final class RuleParser {
    private final List<Token> tokens;
    private int p = 0;

    private RuleParser(List<Token> tokens) { this.tokens = tokens; }

    public static Expression parse(String text) {
        if (text == null || text.isBlank()) throw new ParseException("The rule is empty", 0);
        RuleParser parser = new RuleParser(Tokenizer.tokenize(text));
        Expression e = parser.orExpr();
        Token t = parser.peek();
        if (t.type != Type.EOF) {
            String what = t.type == Type.RPAREN ? "')' has no matching '('" : "Unexpected '" + t.text + "'; expected AND, OR or the end of the rule";
            throw new ParseException(what, t.pos);
        }
        return e;
    }

    private Token peek() { return tokens.get(p); }

    private Expression orExpr() {
        Expression left = andExpr();
        while (peek().isKeyword("OR")) { p++; left = new OrExpression(left, andExpr()); }
        return left;
    }

    private Expression andExpr() {
        Expression left = notExpr();
        while (peek().isKeyword("AND")) { p++; left = new AndExpression(left, notExpr()); }
        return left;
    }

    private Expression notExpr() {
        if (peek().isKeyword("NOT")) { p++; return new NotExpression(notExpr()); }
        return primary();
    }

    private Expression primary() {
        if (peek().type == Type.LPAREN) {
            Token open = peek(); p++;
            Expression inner = orExpr();
            if (peek().type != Type.RPAREN) throw new ParseException("Missing ')' to close the '(' opened here", open.pos);
            p++;
            return inner;
        }
        return comparison();
    }

    private Expression comparison() {
        Token name = peek();
        if (name.type != Type.WORD || name.isReserved())
            throw new ParseException("Expected a variable name such as noise, but found '" + name.text + "'", name.pos);
        p++;
        Token op = peek();
        if (op.type != Type.OP)
            throw new ParseException("Expected an operator (> >= < <= == !=) after '" + name.text + "'", op.pos);
        p++;
        Token value = peek();
        boolean ok = value.type == Type.NUMBER || value.type == Type.STRING
                || (value.type == Type.WORD && !value.isReserved());
        if (!ok) throw new ParseException("Expected a value after '" + op.text + "', but found '" + value.text + "'", value.pos);
        p++;

        Double number = value.type == Type.NUMBER ? Double.valueOf(value.text) : null;
        String lit = value.text;
        return switch (op.text) {
            case ">"  -> new GreaterThanExpression(name.text, lit, number);
            case ">=" -> new GreaterOrEqualExpression(name.text, lit, number);
            case "<"  -> new LessThanExpression(name.text, lit, number);
            case "<=" -> new LessOrEqualExpression(name.text, lit, number);
            case "==" -> new EqualsExpression(name.text, lit, number);
            default   -> new NotEqualsExpression(name.text, lit, number);
        };
    }
}
