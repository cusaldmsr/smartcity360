package com.urbantech.smartcity360.interpreter;

import java.util.ArrayList;
import java.util.List;

/** Step 1 of parsing: turns the rule text into tokens, remembering each position for error messages. */
public final class Tokenizer {
    public enum Type { NUMBER, WORD, STRING, OP, LPAREN, RPAREN, EOF }

    public static final class Token {
        public final Type type; public final String text; public final int pos;
        Token(Type type, String text, int pos) { this.type = type; this.text = text; this.pos = pos; }
        public boolean isKeyword(String kw) { return type == Type.WORD && text.equalsIgnoreCase(kw); }
        public boolean isReserved() { return isKeyword("AND") || isKeyword("OR") || isKeyword("NOT"); }
    }

    private Tokenizer() { }

    public static List<Token> tokenize(String s) {
        List<Token> out = new ArrayList<>();
        int i = 0, n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c)) { i++; continue; }
            if (c == '(') { out.add(new Token(Type.LPAREN, "(", i++)); continue; }
            if (c == ')') { out.add(new Token(Type.RPAREN, ")", i++)); continue; }
            if (c == '"' || c == '\'') {
                int end = s.indexOf(c, i + 1);
                if (end < 0) throw new ParseException("Text value is never closed", i);
                out.add(new Token(Type.STRING, s.substring(i + 1, end), i));
                i = end + 1; continue;
            }
            if (c == '>' || c == '<' || c == '=' || c == '!') {
                if (i + 1 < n && s.charAt(i + 1) == '=') {
                    out.add(new Token(Type.OP, "" + c + "=", i)); i += 2; continue;
                }
                if (c == '>' || c == '<') { out.add(new Token(Type.OP, "" + c, i++)); continue; }
                throw new ParseException(c == '=' ? "Use '==' to compare values" : "Use '!=' for not-equal or NOT for negation", i);
            }
            if (Character.isDigit(c) || (c == '-' && i + 1 < n && Character.isDigit(s.charAt(i + 1)))) {
                int j = i + 1;
                while (j < n && (Character.isDigit(s.charAt(j)) || s.charAt(j) == '.')) j++;
                String num = s.substring(i, j);
                try { Double.parseDouble(num); }
                catch (NumberFormatException e) { throw new ParseException("'" + num + "' is not a valid number", i); }
                out.add(new Token(Type.NUMBER, num, i)); i = j; continue;
            }
            if (Character.isLetter(c) || c == '_') {
                int j = i + 1;
                while (j < n && (Character.isLetterOrDigit(s.charAt(j)) || s.charAt(j) == '_')) j++;
                out.add(new Token(Type.WORD, s.substring(i, j), i)); i = j; continue;
            }
            throw new ParseException("Unexpected character '" + c + "'", i);
        }
        out.add(new Token(Type.EOF, "end of rule", n));
        return out;
    }
}
