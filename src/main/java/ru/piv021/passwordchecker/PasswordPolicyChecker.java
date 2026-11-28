package ru.piv021.passwordchecker;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// v2: fixed upper-bound condition in hasTripleRepeat() (i <= s.length() - 3) to inspect trailing triples.
public class PasswordPolicyChecker {
    private static final String USAGE =
            "ERROR: Invalid arguments. Usage: --single <pwd> | --file <path> | --stdin";

    public record EvalResult(boolean valid, String strength, int score, List<String> violations) {
        public String format() {
            String status = valid ? "VALID" : "INVALID";
            String viol = violations.isEmpty() ? "NONE" : String.join(",", violations);
            return status + " | strength=" + strength + " | score=" + score + "/6 | violations=" + viol;
        }
    }

    public static void main(String[] args) {
        System.exit(run(args, System.in, System.out, System.err));
    }

    public static int run(String[] args, InputStream in, PrintStream out, PrintStream err) {
        if (args == null || args.length == 0) {
            err.println(USAGE);
            return 2;
        }
        if ("--single".equals(args[0]) && args.length == 2) {
            EvalResult res = evaluate(args[1]);
            out.println("RESULT: " + res.format());
            return res.valid() ? 0 : 1;
        }
        if ("--file".equals(args[0]) && args.length == 2) {
            Path path = Path.of(args[1]);
            if (args[1].isEmpty() || !Files.isRegularFile(path) || !Files.isReadable(path)) {
                err.println("ERROR: Cannot read file: " + args[1]);
                return 2;
            }
            try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                return runBatch(reader, out, err);
            } catch (IOException e) {
                err.println("ERROR: Cannot read file: " + args[1]);
                return 2;
            }
        }
        if ("--stdin".equals(args[0]) && args.length == 1) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                return runBatch(reader, out, err);
            } catch (IOException e) {
                err.println("ERROR: Cannot read stdin");
                return 2;
            }
        }
        err.println(USAGE);
        return 2;
    }

    private static int runBatch(BufferedReader reader, PrintStream out, PrintStream err) throws IOException {
        int total = 0;
        int validCount = 0;
        String line;
        while ((line = reader.readLine()) != null) {
            total++;
            EvalResult res = evaluate(line);
            if (res.valid()) {
                validCount++;
            }
            out.println("Line " + total + ": " + res.format());
        }
        if (total == 0) {
            err.println("ERROR: Input contains no password lines");
            return 2;
        }
        int invalidCount = total - validCount;
        out.println("SUMMARY: total=" + total + " valid=" + validCount + " invalid=" + invalidCount);
        return invalidCount == 0 ? 0 : 1;
    }

    public static EvalResult evaluate(String password) {
        int len = password.length();
        boolean hasSpace = false, hasNonAscii = false;
        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;
        for (int i = 0; i < len; i++) {
            char ch = password.charAt(i);
            if (Character.isWhitespace(ch)) hasSpace = true;
            else if (ch < 33 || ch > 126) hasNonAscii = true;
            else if (ch >= 'A' && ch <= 'Z') hasUpper = true;
            else if (ch >= 'a' && ch <= 'z') hasLower = true;
            else if (ch >= '0' && ch <= '9') hasDigit = true;
            else hasSpecial = true;
        }
        boolean hasRepeat = hasTripleRepeat(password);
        List<String> violations = new ArrayList<>();
        if (len < 8) violations.add("LEN_MIN");
        if (len > 64) violations.add("LEN_MAX");
        if (hasSpace) violations.add("NO_SPACE");
        if (hasNonAscii) violations.add("ASCII_ONLY");
        if (!hasUpper) violations.add("UPPER");
        if (!hasLower) violations.add("LOWER");
        if (!hasDigit) violations.add("DIGIT");
        if (!hasSpecial) violations.add("SPECIAL");
        if (hasRepeat) violations.add("NO_REPEAT");
        int score = (len >= 8 ? 1 : 0) + (len >= 12 ? 1 : 0)
                + (hasUpper && hasLower ? 1 : 0) + (hasDigit ? 1 : 0) + (hasSpecial ? 1 : 0)
                + (!hasSpace && !hasNonAscii && !hasRepeat && len <= 64 ? 1 : 0);
        boolean valid = violations.isEmpty();
        String strength = !valid ? "WEAK" : (len >= 12 ? "STRONG" : "MEDIUM");
        return new EvalResult(valid, strength, score, List.copyOf(violations));
    }

    private static boolean hasTripleRepeat(String s) {
        for (int i = 0; i <= s.length() - 3; i++) {
            if (s.charAt(i) == s.charAt(i + 1) && s.charAt(i + 1) == s.charAt(i + 2)) {
                return true;
            }
        }
        return false;
    }
}
