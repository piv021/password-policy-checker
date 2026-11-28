package ru.piv021.passwordchecker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class PasswordPolicyCheckerTest {

    private record ExecOut(int code, String stdout, String stderr) {}

    private static ExecOut exec(String stdin, String... args) {
        ByteArrayInputStream in = new ByteArrayInputStream(stdin.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
        ByteArrayOutputStream errBuf = new ByteArrayOutputStream();
        int code = PasswordPolicyChecker.run(
                args,
                in,
                new PrintStream(outBuf, true, StandardCharsets.UTF_8),
                new PrintStream(errBuf, true, StandardCharsets.UTF_8)
        );
        return new ExecOut(
                code,
                outBuf.toString(StandardCharsets.UTF_8).trim(),
                errBuf.toString(StandardCharsets.UTF_8).trim()
        );
    }

    private static String repeatPattern(int length) {
        String base = "Ab1!xy";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(base.charAt(i % base.length()));
        }
        return sb.toString();
    }

    @Test
    void tc01StrongValidPassword() {
        ExecOut res = exec("", "--single", "Str0ng!Pass#25");
        assertEquals(0, res.code());
        assertEquals("RESULT: VALID | strength=STRONG | score=6/6 | violations=NONE", res.stdout());
    }

    @Test
    void tc02TwoConsecutiveCharsAtEndAllowed() {
        ExecOut res = exec("", "--single", "Abcd12!aa");
        assertEquals(0, res.code());
        assertEquals("RESULT: VALID | strength=MEDIUM | score=5/6 | violations=NONE", res.stdout());
    }

    @Test
    void tc03StrengthThreshold11Vs12() {
        ExecOut r11 = exec("", "--single", "Abcdef12!@#");
        assertEquals(0, r11.code());
        assertEquals("RESULT: VALID | strength=MEDIUM | score=5/6 | violations=NONE", r11.stdout());

        ExecOut r12 = exec("", "--single", "Abcdef12!@#4");
        assertEquals(0, r12.code());
        assertEquals("RESULT: VALID | strength=STRONG | score=6/6 | violations=NONE", r12.stdout());
    }

    @Test
    void tc04And05MinLengthBoundary7Vs8() {
        ExecOut r7 = exec("", "--single", "Ab1!xyz");
        assertEquals(1, r7.code());
        assertEquals("RESULT: INVALID | strength=WEAK | score=4/6 | violations=LEN_MIN", r7.stdout());

        ExecOut r8 = exec("", "--single", "Ab1!xyzw");
        assertEquals(0, r8.code());
        assertEquals("RESULT: VALID | strength=MEDIUM | score=5/6 | violations=NONE", r8.stdout());
    }

    @Test
    void tc06And07MaxLengthBoundary64Vs65() {
        ExecOut r64 = exec("", "--single", repeatPattern(64));
        assertEquals(0, r64.code());
        assertEquals("RESULT: VALID | strength=STRONG | score=6/6 | violations=NONE", r64.stdout());

        ExecOut r65 = exec("", "--single", repeatPattern(65));
        assertEquals(1, r65.code());
        assertEquals("RESULT: INVALID | strength=WEAK | score=5/6 | violations=LEN_MAX", r65.stdout());
    }

    @Test
    void tc08TripleRepeatAtEndMustFail() {
        ExecOut res = exec("", "--single", "Ab1!xaaa");
        assertEquals(1, res.code());
        assertEquals("RESULT: INVALID | strength=WEAK | score=4/6 | violations=NO_REPEAT", res.stdout());
    }

    @Test
    void tc09TripleRepeatStartMiddleAndMissingDigit() {
        ExecOut start = exec("", "--single", "aaaB1!xy");
        assertEquals(1, start.code());
        assertEquals("RESULT: INVALID | strength=WEAK | score=4/6 | violations=NO_REPEAT", start.stdout());

        ExecOut mid = exec("", "--single", "Ab1!cccx");
        assertEquals(1, mid.code());
        assertEquals("RESULT: INVALID | strength=WEAK | score=4/6 | violations=NO_REPEAT", mid.stdout());

        ExecOut noDigit = exec("", "--single", "Abcd!xyz");
        assertEquals(1, noDigit.code());
        assertEquals("RESULT: INVALID | strength=WEAK | score=4/6 | violations=DIGIT", noDigit.stdout());
    }

    @Test
    void tc10NonAsciiSpaceTabAndControlChars() {
        ExecOut cyr = exec("", "--single", "пароль 1");
        assertEquals(1, cyr.code());
        assertEquals("RESULT: INVALID | strength=WEAK | score=2/6 | violations=NO_SPACE,ASCII_ONLY,UPPER,LOWER,SPECIAL", cyr.stdout());

        ExecOut tab = exec("", "--single", "Ab1!\txyz");
        assertEquals(1, tab.code());
        assertEquals("RESULT: INVALID | strength=WEAK | score=4/6 | violations=NO_SPACE", tab.stdout());

        ExecOut ctrl = exec("", "--single", "Ab1!\u0007xyz");
        assertEquals(1, ctrl.code());
        assertEquals("RESULT: INVALID | strength=WEAK | score=4/6 | violations=ASCII_ONLY", ctrl.stdout());
    }

    @Test
    void tc11SingleEmptyAndLeadingDash() {
        ExecOut empty = exec("", "--single", "");
        assertEquals(1, empty.code());
        assertEquals("RESULT: INVALID | strength=WEAK | score=1/6 | violations=LEN_MIN,UPPER,LOWER,DIGIT,SPECIAL", empty.stdout());

        ExecOut dash = exec("", "--single", "-Ab1!xyz");
        assertEquals(0, dash.code());
        assertEquals("RESULT: VALID | strength=MEDIUM | score=5/6 | violations=NONE", dash.stdout());
    }

    @Test
    void tc12And13BatchFileAndStdin(@TempDir Path tmp) throws Exception {
        Path mixed = tmp.resolve("mixed.txt");
        Files.writeString(mixed, "Str0ng!Pass#25\n\n Ab1!xyzw\nAb1!xyzw \n", StandardCharsets.UTF_8);
        ExecOut batch = exec("", "--file", mixed.toString());
        assertEquals(1, batch.code());
        assertTrue(batch.stdout().contains("Line 1: VALID | strength=STRONG | score=6/6 | violations=NONE"));
        assertTrue(batch.stdout().contains("Line 2: INVALID | strength=WEAK | score=1/6 | violations=LEN_MIN,UPPER,LOWER,DIGIT,SPECIAL"));
        assertTrue(batch.stdout().contains("Line 3: INVALID | strength=WEAK | score=4/6 | violations=NO_SPACE"));
        assertTrue(batch.stdout().contains("Line 4: INVALID | strength=WEAK | score=4/6 | violations=NO_SPACE"));
        assertTrue(batch.stdout().endsWith("SUMMARY: total=4 valid=1 invalid=3"));

        ExecOut stdinOk = exec("Str0ng!Pass#25\nAb1!xyzw\n", "--stdin");
        assertEquals(0, stdinOk.code());
        assertTrue(stdinOk.stdout().endsWith("SUMMARY: total=2 valid=2 invalid=0"));
    }

    @Test
    void tc14And15EmptyInputsAndCliErrors(@TempDir Path tmp) throws Exception {
        Path empty0 = tmp.resolve("empty.txt");
        Files.writeString(empty0, "", StandardCharsets.UTF_8);
        ExecOut rEmptyFile = exec("", "--file", empty0.toString());
        assertEquals(2, rEmptyFile.code());
        assertEquals("", rEmptyFile.stdout());
        assertEquals("ERROR: Input contains no password lines", rEmptyFile.stderr());

        ExecOut rEmptyStdin = exec("", "--stdin");
        assertEquals(2, rEmptyStdin.code());
        assertEquals("ERROR: Input contains no password lines", rEmptyStdin.stderr());

        Path oneBlank = tmp.resolve("blank.txt");
        Files.writeString(oneBlank, "\n", StandardCharsets.UTF_8);
        ExecOut rOneBlank = exec("", "--file", oneBlank.toString());
        assertEquals(1, rOneBlank.code());
        assertTrue(rOneBlank.stdout().contains("SUMMARY: total=1 valid=0 invalid=1"));

        assertEquals(2, exec("").code());
        assertEquals(2, exec("", "--bad").code());
        assertEquals(2, exec("", "--single").code());
        assertEquals(2, exec("", "--file").code());
        assertEquals(2, exec("", "--single", "a", "b").code());
        assertEquals(2, exec("", "--stdin", "extra").code());

        ExecOut missing = exec("", "--file", tmp.resolve("missing.txt").toString());
        assertEquals(2, missing.code());
        assertTrue(missing.stderr().startsWith("ERROR: Cannot read file:"));

        ExecOut dirErr = exec("", "--file", tmp.toString());
        assertEquals(2, dirErr.code());
        assertTrue(dirErr.stderr().startsWith("ERROR: Cannot read file:"));
    }
}
