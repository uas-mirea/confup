
package conflang;

import java.io.InputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Parser {

    public static class ParseException extends RuntimeException {

        public ParseException(String message) {
            super(message);
        }
    }

    private String input;
    private int pos;
    private int line;
    private int column;

    private ConfDictionary root;

    private final Map<String, Integer> constants = new HashMap<>();

    static final String NAME_REGEX = "[a-z][a-z0-9_]*";
    static final String INTEGER_REGEX = "0[xX][0-9a-fA-F]+";

    public Parser() {
    }

    public void fromInputStream(InputStream inputStream) {
        try {
            fromString(new String(
                    inputStream.readAllBytes(),
                    StandardCharsets.UTF_8
            ));
        } catch (IOException e) {
            throw new ParseException("Cannot read input: " + e.getMessage());
        }
    }

    public void fromString(String source) {
        input = source;
        pos = 0;
        line = 1;
        column = 1;
        constants.clear();
        skipWhitespaceAndComments();
        while (peek() == '(') {
            parseDefinition();
            skipWhitespaceAndComments();
        }
        root = new ConfDictionary(null);
        parseDictionaryBody(root, '\0');
        skipWhitespaceAndComments();
        if (!isEOF()) {
            error("Unexpected characters after root dictionary");
        }
    }

    public ConfDictionary getRoot() {
        return root;
    }

    public ConfDictionary popRoot() {
        ConfDictionary result = root;
        root = null;
        return result;
    }

    private void parseDictionaryBody(
            ConfDictionary dictionary,
            char closingCharacter
    ) {
        skipWhitespaceAndComments();
        while (!isEOF() && peek() != closingCharacter) {
            String key = parseName();
            skipWhitespaceAndComments();
            expect(':');
            skipWhitespaceAndComments();
            if (dictionary.children.containsKey(key)) {
                error("Duplicate dictionary key: " + key);
            }
            ConfObject value = parseValue(dictionary);
            dictionary.children.put(key, value);
            skipWhitespaceAndComments();
            if (peek() == ',') {
                consume();
                skipWhitespaceAndComments();
                continue;
            }
            if (peek() == closingCharacter || isEOF()) {
                break;
            }
            error("Expected ',' or dictionary closing character");
        }
        if (closingCharacter != '\0') {
            expect(closingCharacter);
        }
    }

    private ConfObject parseValue(ConfParent parent) {
        skipWhitespaceAndComments();
        if (startsWith("$[")) {
            consume();
            consume();
            ConfDictionary dictionary = new ConfDictionary(parent);
            parseDictionaryBody(dictionary, ']');
            return dictionary;
        }
        if (startsWith("#(")) {
            int value = parseExpression();
            return new ConfInteger(parent, value);
        }
        if (startsWith("0x") || startsWith("0X")) {
            return new ConfInteger(parent, parseInteger());
        }
        error("Expected an integer or dictionary");
        return null;
    }

    private int parseInteger() {
        StringBuilder number = new StringBuilder();
        expect('0');
        if (peek() != 'x' && peek() != 'X') {
            error("Expected hexadecimal integer");
        }
        number.append('0');
        number.append(consume());
        if (!isHexDigit(peek())) {
            error("Expected at least one hexadecimal digit");
        }
        while (isHexDigit(peek())) {
            number.append(consume());
        }
        try {
            return (int) Long.parseLong(
                    number.substring(2),
                    16
            );
        } catch (NumberFormatException e) {
            error("Integer is outside the 32-bit range");
            return 0;
        }
    }

    private void parseDefinition() {
        expect('(');
        skipWhitespaceAndComments();
        String keyword = parseName();
        if (!keyword.equals("def")) {
            error("Expected 'def'");
        }
        skipWhitespaceAndComments();
        String name = parseName();
        if (constants.containsKey(name)) {
            error("Constant already defined: " + name);
        }
        skipWhitespaceAndComments();
        int value;
        if (startsWith("#(")) {
            value = parseExpression();
        } else if (startsWith("0x") || startsWith("0X")) {
            value = parseInteger();
        } else {
            error("A constant must have an integer value");
            return;
        }
        skipWhitespaceAndComments();
        expect(')');
        constants.put(name, value);
    }

    private int parseExpression() {
        expect('#');
        expect('(');
        skipWhitespaceAndComments();
        String operator;
        if (peek() == '+' || peek() == '-' || peek() == '*') {
            operator = String.valueOf(consume());
        } else {
            operator = parseName();
        }
        skipWhitespaceAndComments();
        int first = parseExpressionOperand();
        int result = getOperatorResult(first, operator);

        skipWhitespaceAndComments();
        expect(')');
        return result;
    }

    private int getOperatorResult(int first, String operator) {
        switch (operator) {
            case "+" -> {
                return first + parseExpressionOperand();
            }
            case "-" -> {
                return first - parseExpressionOperand();
            }
            case "*" -> {
                return first * parseExpressionOperand();
            }
            case "sqrt" -> {
                if (first < 0) {
                    error("sqrt() argument cannot be negative");
                }
                return (int) Math.sqrt(first);
            }
            case "mod" -> {
                int second = parseExpressionOperand();
                if (second == 0) {
                    error("Modulo by zero");
                }
                return first % second;
            }
            default -> {
                error("Unknown operation: " + operator);
                return 0;
            }
        }
    }

    private int parseExpressionOperand() {
        skipWhitespaceAndComments();
        if (startsWith("#(")) {
            return parseExpression();
        }
        if (startsWith("0x") || startsWith("0X")) {
            return parseInteger();
        }
        String name = parseName();
        Integer value = constants.get(name);
        if (value == null) {
            error("Undefined constant: " + name);
        }
        return value;
    }

    private String parseName() {
        skipWhitespaceAndComments();
        if (!Character.isLowerCase(peek())) {
            error("Expected identifier");
        }
        StringBuilder result = new StringBuilder();
        do {
            result.append(consume());
        } while (
                Character.isLowerCase(peek())
                        || Character.isDigit(peek())
                        || peek() == '_'
        );
        return result.toString();
    }

    private void skipWhitespaceAndComments() {
        while (!isEOF()) {
            if (Character.isWhitespace(peek())) {
                consume();
                continue;
            }
            if (peek() == 'C' && isCommentPosition()) {
                while (!isEOF() && peek() != '\n') {
                    consume();
                }
                continue;
            }
            break;
        }
    }

    private boolean isCommentPosition() {
        int i = pos - 1;
        while (i >= 0 && input.charAt(i) != '\n') {
            if (!Character.isWhitespace(input.charAt(i))) {
                return false;
            }
            i--;
        }
        return true;
    }

    private char peek() {
        if (isEOF()) {
            return '\0';
        }
        return input.charAt(pos);
    }

    private char consume() {
        char result = peek();
        if (result == '\0') {
            error("Unexpected end of input");
        }
        pos++;
        if (result == '\n') {
            line++;
            column = 1;
        } else {
            column++;
        }
        return result;
    }

    private void expect(char expected) {
        if (peek() != expected) {
            error("Expected '" + expected + "', got '" + peek() + "'");
        }
        consume();
    }

    private boolean startsWith(String value) {
        return input.startsWith(value, pos);
    }

    private boolean isEOF() {
        return pos >= input.length();
    }

    private boolean isHexDigit(char c) {
        return Character.isDigit(c)
                || (c >= 'a' && c <= 'f')
                || (c >= 'A' && c <= 'F');
    }

    private void error(String message) {
        throw new ParseException(
                "Line " + line + ", column " + column + ": " + message
        );
    }
}
