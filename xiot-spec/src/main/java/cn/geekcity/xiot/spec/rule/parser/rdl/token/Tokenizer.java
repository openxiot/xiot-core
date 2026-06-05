package cn.geekcity.xiot.spec.rule.parser.rdl.token;

import java.util.LinkedList;
import java.util.Queue;

public class Tokenizer {

    private Queue<Token> tokens;
    private byte[] bytes;
    private int current = 0;

    public Queue<Token> parse(String expression) {
        tokens = new LinkedList<>();
        bytes = expression.getBytes();

        while (current < bytes.length) {
            parseToken();
        }

        return tokens;
    }

    private void parseToken() {
        switch (bytes[current]) {
            case ' ':
            case '\r':
            case '\n':
            case '\t':
                current++;
                break;

            case '(':
                parseTokenMonocase(Token.Type.LEFT_PARENTHESES);
                break;

            case ')':
                parseTokenMonocase(Token.Type.RIGHT_PARENTHESES);
                break;

            case '{':
                parseTokenMonocase(Token.Type.LEFT_BRACE);
                break;

            case '}':
                parseTokenMonocase(Token.Type.RIGHT_BRACE);
                break;

            case '#':
                parseTokenMonocase(Token.Type.HASH);
                break;

            case ',':
                parseTokenMonocase(Token.Type.COMMA);
                break;

            case ';':
                parseTokenMonocase(Token.Type.SEMICOLON);
                break;

            case '@':
                parseTokenExternalID();
                break;

            case 't':
                parseTokenTrue();
                break;

            case 'f':
                parseTokenFalse();
                break;

            case 'I':
                parseTokenIF();
                break;

            case 'T':
                parseTokenTHEN();
                break;

            case 'E':
                parseTokenENDIF();
                break;

            case 'S':
                parseTokenSLEEP();
                break;

            case 'R':
                parseTokenREMIND_or_REVERSE();
                break;

            case 'A':
                parseTokenAND_or_ANY_AUTOSCALING();
                break;

            case '"':
                parseTokenString();
                break;

            case '-':
            case '0':
            case '1':
            case '2':
            case '3':
            case '4':
            case '5':
            case '6':
            case '7':
            case '8':
            case '9':
                parseTokenNumber();
                break;

            case '&':
                parseTokeAnd();                  // &&
                break;

            case '|':
                parseTokenOR();                  // ||
                break;

            case '!':
                parseTokenNOT_or_NOT_EQUAL();    // ! or !=
                break;

            case '=':
                parseTokenEQUAL_or_ASSIGNMENT_or_OPERATE(); // ==, =>, =
                break;

            case '>':
                parseTokenGreater_or_GE();       // > or >=
                break;

            case '<':
                parseTokenLess_or_LE();          // < or <=
                break;

            default:
                parseTokenID3();
                break;
        }
    }

    private void parseTokenMonocase(Token.Type type) {
        tokens.offer(new Token(type, bytes, current, 1));
        current++;
    }

    private void parseTokenTrue() {
        if (bytes[current] != 't' || bytes[current + 1] != 'r' || bytes[current + 2] != 'u' || bytes[current + 3] != 'e') {
            parseTokenID3();
            return;
        }

        tokens.offer(new Token(Token.Type.TRUE, bytes, current, 4));
        current += 4;
    }

    private void parseTokenFalse() {
        if (bytes[current] != 'f' || bytes[current + 1] != 'a' || bytes[current + 2] != 'l' || bytes[current + 3] != 's' || bytes[current + 4] != 'e') {
            parseTokenID3();
            return;
        }

        tokens.offer(new Token(Token.Type.FALSE, bytes, current, 5));
        current += 5;
    }

    private void parseTokenIF() {
        if (bytes[current] != 'I' || bytes[current + 1] != 'F') {
            parseTokenID3();
            return;
        }

        tokens.offer(new Token(Token.Type.KEY_IF, bytes, current, 2));
        current += 2;
    }

    private void parseTokenTHEN() {
        if (bytes[current] != 'T' || bytes[current + 1] != 'H' || bytes[current + 2] != 'E' || bytes[current + 3] != 'N') {
            parseTokenID3();
            return;
        }

        tokens.offer(new Token(Token.Type.KEY_THEN, bytes, current, 4));
        current += 4;
    }

    private void parseTokenENDIF() {
        if (bytes[current] != 'E' || bytes[current + 1] != 'N' || bytes[current + 2] != 'D' || bytes[current + 3] != 'I' || bytes[current + 4] != 'F') {
            parseTokenID3();
            return;
        }

        tokens.offer(new Token(Token.Type.KEY_ENDIF, bytes, current, 5));
        current += 5;
    }

    private void parseTokenSLEEP() {
        if (bytes[current] != 'S' || bytes[current + 1] != 'L' || bytes[current + 2] != 'E' || bytes[current + 3] != 'E' || bytes[current + 4] != 'P') {
            parseTokenID3();
            return;
        }

        tokens.offer(new Token(Token.Type.KEY_SLEEP, bytes, current, 5));
        current += 5;
    }

    private void parseTokenREMIND_or_REVERSE() {
        if (bytes[current] != 'R' || bytes[current + 1] != 'E') {
            System.out.println("bytes[current]: " + bytes[current]);
            parseTokenID3();
            return;
        }

        // RE + MIND
        if (bytes[current + 2] == 'M' && bytes[current + 3] == 'I' && bytes[current + 4] == 'N' && bytes[current + 5] == 'D') {
            tokens.offer(new Token(Token.Type.KEY_REMIND, bytes, current, 6));
            current += 6;
            return;
        }

        // RE + VERSE
        if (bytes[current + 2] == 'V' && bytes[current + 3] == 'E' && bytes[current + 4] == 'R' && bytes[current + 5] == 'S' && bytes[current + 6] == 'E') {
            tokens.offer(new Token(Token.Type.KEY_REVERSE, bytes, current, 7));
            current += 7;
            return;
        }

        parseTokenID3();
    }

    private void parseTokenAND_or_ANY_AUTOSCALING() {
        if (bytes[current] != 'A') {
            System.out.println("bytes[current]: " + bytes[current]);
            parseTokenID3();
            return;
        }

        // A + ND
        if (bytes[current + 1] == 'N' && bytes[current + 2] == 'D') {
            tokens.offer(new Token(Token.Type.KEY_AND, bytes, current, 3));
            current += 3;
            return;
        }

        // A + NY
        if (bytes[current + 1] == 'N' && bytes[current + 2] == 'Y') {
            tokens.offer(new Token(Token.Type.KEY_ANY, bytes, current, 3));
            current += 3;
            return;
        }

        // A + UTOSCALING
        if (bytes[current + 1] == 'U'
                && bytes[current + 2] == 'T'
                && bytes[current + 3] == 'O'
                && bytes[current + 4] == 'S'
                && bytes[current + 5] == 'C'
                && bytes[current + 6] == 'A'
                && bytes[current + 7] == 'L'
                && bytes[current + 8] == 'I'
                && bytes[current + 9] == 'N'
                && bytes[current + 10] == 'G') {
            tokens.offer(new Token(Token.Type.KEY_AUTOSCALING, bytes, current, 11));
            current += 11;
            return;
        }

        parseTokenID3();
    }

    private void parseTokenString() {
        do {
            // 去掉左引号"
            int offset = current + 1;

            current++;

            while (true) {
                byte c = bytes[current];

                if (c == '\\') {
                    c = bytes[current];
                    current++;

                    switch (c) {
                        case '"':
                        case '\\':
                        case '/':
                        case 'b':
                        case 'f':
                        case 'n':
                        case 'r':
                        case 't':
                            current++;
                            break;

                        case 'u':
                            current++;

                            if (is_hex(bytes[current]) &&
                                    is_hex(bytes[current + 1]) &&
                                    is_hex(bytes[current + 2]) &&
                                    is_hex(bytes[current + 3])) {
                                current += 4;
                            } else {
                                throw new IllegalArgumentException(String.format("String invalid, current: %d => %c%c%c%c", current, bytes[current], bytes[current + 1], bytes[current + 2], bytes[current + 3]));
                            }
                            break;

                        default:
                            throw new IllegalArgumentException(String.format("String invalid, current: %d => %c", current, c));
                    }
                } else if (c == '"') {
                    current++;
                    break;
                } else if (is_print(c)) {
                    current++;
                } else if (is_utf8(bytes[current], bytes[current + 1], bytes[current + 2])) {
                    // 中文常见3字节
                    current += 3;
                } else {
                    throw new IllegalArgumentException(String.format("String invalid, current: %d => %c", current, c));
                }
            }

            // 去掉右引号, length - 1
            tokens.offer(new Token(Token.Type.STRING, bytes, offset, current - offset - 1));
        } while (false);
    }

    private boolean is_utf8(byte c1, byte c2, byte c3) {
        return ((c1 & 0xF0) == 0xE0 && (c2 & 0xC0) == 0x80 && (c3 & 0xC0) == 0x80);
    }

    private void parseTokenNumber() {
        do {
            int offset = current;

            byte c = bytes[current];

            do {
                if (c == '-') {
                    current++;
                }

                if (current >= bytes.length) {
                    throw new IllegalArgumentException(String.format("Number invalid, current: %d => %c", current, c));
                }

                c = bytes[current];

                if (c == '0') {
                    current++;
                } else if (c >= '1' && c <= '9') {
                    current++;

                    while (current < bytes.length) {
                        c = bytes[current];

                        if (!Character.isDigit(c)) {
                            break;
                        }

                        current++;
                    }
                } else {
                    throw new IllegalArgumentException(String.format("Number invalid, current: %d => %c", current, c));
                }

                if (current >= bytes.length) {
                    break;
                }

                c = bytes[current];

                if (c == '.') {
                    current++;

                    while (current < bytes.length) {
                        c = bytes[current];

                        if (!Character.isDigit(c)) {
                            break;
                        }

                        current++;
                    }
                }

                if (current >= bytes.length) {
                    break;
                }

                if (c == ' ' || c == '\r' || c == '\n' || c == '\t' || c == '}' || c == ']' || c == ',' || c == ')' || c == '=' || c == ';') {
                    break;
                } else {
                    // 123456.1.1 结构，不应该识别为浮点数，应该尝试用ID的方式去识别
                    current = offset;
                    parseTokenID3();
                    return;
                }
            } while (false);

            tokens.offer(new Token(Token.Type.NUMBER, bytes, offset, current - offset));
        } while (false);
    }

    private void parseTokeAnd() {
        // &&
        if (bytes[current + 1] != '&') {
            throw new IllegalArgumentException(String.format("AND operator invalid: %c%c", bytes[current], bytes[current + 1]));
        }

        tokens.offer(new Token(Token.Type.OP_AND, bytes, current, 2));
        current += 2;
    }

    private void parseTokenOR() {
        // ||
        if (bytes[current + 1] != '|') {
            throw new IllegalArgumentException(String.format("OR operator invalid: %c%c", bytes[current], bytes[current + 1]));
        }

        tokens.offer(new Token(Token.Type.OP_OR, bytes, current, 2));
        current += 2;
    }

    private void parseTokenNOT_or_NOT_EQUAL() {
        // !=
        if (bytes[current + 1] != '=') {
            throw new IllegalArgumentException(String.format("!= operator invalid: %c%c", bytes[current], bytes[current + 1]));
        }

        tokens.offer(new Token(Token.Type.OP_NOT_EQUAL, bytes, current, 2));
        current += 2;
    }

    private void parseTokenEQUAL_or_ASSIGNMENT_or_OPERATE() {
        // ==
        if (bytes[current + 1] == '=') {
            tokens.offer(new Token(Token.Type.OP_EQUAL, bytes, current, 2));
            current += 2;
            return;
        }

        if (bytes[current + 1] == '>') {
            tokens.offer(new Token(Token.Type.OPERATE, bytes, current, 2));
            current += 2;
            return;
        }

        tokens.offer(new Token(Token.Type.ASSIGNMENT, bytes, current, 1));
        current += 1;
    }

    private void parseTokenGreater_or_GE() {
        // >=
        if (bytes[current + 1] == '=') {
            tokens.offer(new Token(Token.Type.OP_GREATER_OR_EQUAL, bytes, current, 2));
            current += 2;
        }

        // >
        else {
            tokens.offer(new Token(Token.Type.OP_GREATER, bytes, current, 1));
            current++;
        }
    }

    private void parseTokenLess_or_LE() {
        // <=
        if (bytes[current + 1] == '=') {
            tokens.offer(new Token(Token.Type.OP_LESS_OR_EQUAL, bytes, current, 2));
            current += 2;
        }

        // <
        else {
            tokens.offer(new Token(Token.Type.OP_LESS, bytes, current, 1));
            current++;
        }
    }

    private void parseTokenExternalID() {
        do {
            int offset = current;

            while (true) {
                byte c = bytes[current];

                if (c == ' ' || c == '=' || c == '<' || c == '>' || c == '!' || c == ')' || c == ';' || c == '\n') {
                    break;
                }

                if ((c >= 'a' && c <= 'z')
                        || (c >= 'A' && c <= 'Z')
                        || (c >= '0' && c <= '9')
                        || c == '@'
                        || c == '-'
                        || c == '.') {
                    current++;
                } else {
                    throw new IllegalArgumentException(String.format("external ID invalid, ID: %d => %c", current, c));
                }
            }

            // skip '@'
            if ((current - offset) > 0) {
                offset++;
            }

            tokens.offer(new Token(Token.Type.EXID, bytes, offset, current - offset));
        } while (false);
    }

    private void parseTokenID3() {
        do {
            int offset = current;

            while (true) {
                byte c = bytes[current];

                if (c == ' ' || c == '=' || c == '<' || c == '>' || c == '!' || c == ')' || c == ';') {
                    break;
                }

                if ((c >= 'a' && c <= 'z')
                        || (c >= 'A' && c <= 'Z')
                        || (c >= '0' && c <= '9')
                        || c == '@'
                        || c == '-'
                        || c == '.') {
                    current++;
                } else {
                    throw new IllegalArgumentException(String.format("ID invalid, ID: %d => %c (%02X)", current, c, c));
                }
            }

            tokens.offer(new Token(Token.Type.XID3, bytes, offset, current - offset));
        } while (false);
    }

    private boolean is_hex(byte c) {
        return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
    }

    private boolean is_print(byte b) {
        return Character.isLetterOrDigit(b) || Character.isSpaceChar(b) || b == '*' || b == ',' || b == '?' || b == '-' || b == ':' || b == '/' || b == '!';
    }
}