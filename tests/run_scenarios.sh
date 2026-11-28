#!/usr/bin/env bash
set -u

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$ROOT_DIR" || exit 2
TESTS_REL="tests"
CP="${1:-target/classes}"
MAIN="ru.piv021.passwordchecker.PasswordPolicyChecker"

PASS=0
FAIL=0

check_case() {
  local id="$1"
  local expected_code="$2"
  local expected_substr="$3"
  local stream="$4"
  shift 4

  local tmp_out tmp_err rc actual
  tmp_out="$(mktemp)"
  tmp_err="$(mktemp)"

  java -cp "$CP" "$MAIN" "$@" >"$tmp_out" 2>"$tmp_err"
  rc=$?

  if [ "$stream" = "stderr" ]; then
    actual="$(cat "$tmp_err")"
  else
    actual="$(cat "$tmp_out")"
  fi

  local out_compact err_compact
  out_compact="$(tr '\n' ' ' < "$tmp_out" | sed 's/ *$//')"
  err_compact="$(tr '\n' ' ' < "$tmp_err" | sed 's/ *$//')"

  if [ "$rc" -eq "$expected_code" ] && [[ "$actual" == *"$expected_substr"* ]]; then
    echo "[$id] PASS | exit=$rc | stdout=[$out_compact] | stderr=[$err_compact]"
    PASS=$((PASS + 1))
  else
    echo "[$id] FAIL | expected_exit=$expected_code actual_exit=$rc | expected_substr=[$expected_substr] | stdout=[$out_compact] | stderr=[$err_compact]"
    FAIL=$((FAIL + 1))
  fi

  rm -f "$tmp_out" "$tmp_err"
}

check_stdin_case() {
  local id="$1"
  local expected_code="$2"
  local expected_substr="$3"
  local stream="$4"
  local stdin_data="$5"

  local tmp_out tmp_err rc actual
  tmp_out="$(mktemp)"
  tmp_err="$(mktemp)"

  printf '%b' "$stdin_data" | java -cp "$CP" "$MAIN" --stdin >"$tmp_out" 2>"$tmp_err"
  rc=$?

  if [ "$stream" = "stderr" ]; then
    actual="$(cat "$tmp_err")"
  else
    actual="$(cat "$tmp_out")"
  fi

  local out_compact err_compact
  out_compact="$(tr '\n' ' ' < "$tmp_out" | sed 's/ *$//')"
  err_compact="$(tr '\n' ' ' < "$tmp_err" | sed 's/ *$//')"

  if [ "$rc" -eq "$expected_code" ] && [[ "$actual" == *"$expected_substr"* ]]; then
    echo "[$id] PASS | exit=$rc | stdout=[$out_compact] | stderr=[$err_compact]"
    PASS=$((PASS + 1))
  else
    echo "[$id] FAIL | expected_exit=$expected_code actual_exit=$rc | expected_substr=[$expected_substr] | stdout=[$out_compact] | stderr=[$err_compact]"
    FAIL=$((FAIL + 1))
  fi

  rm -f "$tmp_out" "$tmp_err"
}

P64="Ab1!xyAb1!xyAb1!xyAb1!xyAb1!xyAb1!xyAb1!xyAb1!xyAb1!xyAb1!xyAb1!"
P65="${P64}A"

check_case "TC-01" 0 "RESULT: VALID | strength=STRONG | score=6/6 | violations=NONE" stdout --single "Str0ng!Pass#25"
check_case "TC-02" 0 "RESULT: VALID | strength=MEDIUM | score=5/6 | violations=NONE" stdout --single "Abcd12!aa"
check_case "TC-03a" 0 "RESULT: VALID | strength=MEDIUM | score=5/6 | violations=NONE" stdout --single "Abcdef12!@#"
check_case "TC-03b" 0 "RESULT: VALID | strength=STRONG | score=6/6 | violations=NONE" stdout --single "Abcdef12!@#4"
check_case "TC-04" 1 "RESULT: INVALID | strength=WEAK | score=4/6 | violations=LEN_MIN" stdout --single "Ab1!xyz"
check_case "TC-05" 0 "RESULT: VALID | strength=MEDIUM | score=5/6 | violations=NONE" stdout --single "Ab1!xyzw"
check_case "TC-06" 0 "RESULT: VALID | strength=STRONG | score=6/6 | violations=NONE" stdout --single "$P64"
check_case "TC-07" 1 "RESULT: INVALID | strength=WEAK | score=5/6 | violations=LEN_MAX" stdout --single "$P65"
check_case "TC-08" 1 "RESULT: INVALID | strength=WEAK | score=4/6 | violations=NO_REPEAT" stdout --single "Ab1!xaaa"
check_case "TC-09a" 1 "RESULT: INVALID | strength=WEAK | score=4/6 | violations=NO_REPEAT" stdout --single "aaaB1!xy"
check_case "TC-09b" 1 "RESULT: INVALID | strength=WEAK | score=4/6 | violations=NO_REPEAT" stdout --single "Ab1!cccx"
check_case "TC-09c" 1 "RESULT: INVALID | strength=WEAK | score=4/6 | violations=DIGIT" stdout --single "Abcd!xyz"
check_case "TC-10a" 1 "RESULT: INVALID | strength=WEAK | score=2/6 | violations=NO_SPACE,ASCII_ONLY,UPPER,LOWER,SPECIAL" stdout --single "пароль 1"
check_case "TC-10b" 1 "RESULT: INVALID | strength=WEAK | score=4/6 | violations=NO_SPACE" stdout --single $'Ab1!\txyz'
check_case "TC-10c" 1 "RESULT: INVALID | strength=WEAK | score=4/6 | violations=ASCII_ONLY" stdout --single $'Ab1!\x07xyz'
check_case "TC-11a" 1 "RESULT: INVALID | strength=WEAK | score=1/6 | violations=LEN_MIN,UPPER,LOWER,DIGIT,SPECIAL" stdout --single ""
check_case "TC-11b" 0 "RESULT: VALID | strength=MEDIUM | score=5/6 | violations=NONE" stdout --single "-Ab1!xyz"
check_case "TC-12" 1 "SUMMARY: total=4 valid=1 invalid=3" stdout --file "$TESTS_REL/batch_mixed.txt"
check_stdin_case "TC-13" 0 "SUMMARY: total=2 valid=2 invalid=0" stdout "Str0ng!Pass#25\nAb1!xyzw\n"
check_case "TC-14a" 2 "ERROR: Input contains no password lines" stderr --file "$TESTS_REL/empty_0bytes.txt"
check_stdin_case "TC-14b" 2 "ERROR: Input contains no password lines" stderr ""
check_case "TC-14c" 1 "SUMMARY: total=1 valid=0 invalid=1" stdout --file "$TESTS_REL/single_blank_line.txt"
check_case "TC-15a" 2 "ERROR: Invalid arguments." stderr
check_case "TC-15b" 2 "ERROR: Invalid arguments." stderr --bad
check_case "TC-15c" 2 "ERROR: Invalid arguments." stderr --single
check_case "TC-15d" 2 "ERROR: Invalid arguments." stderr --file
check_case "TC-15e" 2 "ERROR: Invalid arguments." stderr --single a b
check_case "TC-15f" 2 "ERROR: Invalid arguments." stderr --stdin extra
check_case "TC-15g" 2 "ERROR: Cannot read file:" stderr --file "$TESTS_REL/missing.txt"
check_case "TC-15h" 2 "ERROR: Cannot read file:" stderr --file "$TESTS_REL"

echo "TOTAL_CHECKS=$((PASS + FAIL)) PASS=$PASS FAIL=$FAIL"
[ "$FAIL" -eq 0 ]
