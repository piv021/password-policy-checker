# Архитектура решения и план тестирования (версия v1.0)

## 1. Архитектура Maven-проекта (Java 25 + Maven 3.9.12)

- **GAV:** `ru.piv021:password-policy-checker:1.0.0`
- **Сборка:** Apache Maven `3.9.12`, `<maven.compiler.release>25</maven.compiler.release>`, OpenJDK `25.0.5.1`.
- **Зависимости:**
  - `main` (`src/main/java`): **0 сторонних библиотек** — только стандартный JDK (`java.io`, `java.nio.charset`, `java.nio.file`, `java.util`).
  - `test` (`src/test/java`): `org.junit.jupiter:junit-jupiter:5.10.3` (только в области видимости `test` для удобства прогона `mvn test`; при этом весь CLI-набор в `tests/` запускается вообще без JUnit через чистый `java`).
- **Целевой объём программы:** 1 основной класс `PasswordPolicyChecker.java` (105–130 строк), разделённый на компактные методы:
  - `main(String[] args)` — разбор CLI-флагов (`--single`, `--file`, `--stdin`), чтение входа, обработка ошибок, установка кода возврата (`0`, `1`, `2`).
  - `runBatch(BufferedReader reader)` — построчное чтение и печать `Line N: ...` + `SUMMARY: ...` + контроль пустого ввода (0 строк).
  - `evaluate(String pwd)` — проверка 9 правил (`LEN_MIN`, `LEN_MAX`, `NO_SPACE`, `ASCII_ONLY`, `UPPER`, `LOWER`, `DIGIT`, `SPECIAL`, `NO_REPEAT`), подсчёт `score` (`0..6`), определение `strength` (`WEAK`, `MEDIUM`, `STRONG`) и форматирование ответа.
  - `hasTripleRepeat(String s)` — поиск 3 одинаковых символов подряд.

---

## 2. Матрица тестовых сценариев (`TC-01` .. `TC-12`)

Среди 12 различных сценариев заложено **5 граничных** (при минимальном требовании 3):

| ID | Сценарий / Проверяемое правило | Режим | Входные данные | Ожидаемый результат и код возврата | Граница правила (для граничных) |
|---|---|---|---|---|---|
| **TC-01** | Сильный валидный пароль (`REQ-01,05,07,08`) | `--single` | `"Str0ng!Pass#25"` (длина 14) | `RESULT: VALID \| strength=STRONG \| score=6/6 \| violations=NONE`, exit `0` | — |
| **TC-02** | Пароль с 2 одинаковыми подряд — допустимо (`REQ-06,07`) | `--single` | `"Abcd12!aa"` (длина 9, 2 `'a'` в конце) | `RESULT: VALID \| strength=MEDIUM \| score=5/6 \| violations=NONE`, exit `0` | Граница повтора: ровно **2** одинаковых символа подряд в конце (`< 3` разрешено) |
| **TC-03** | Средний валидный пароль длиной 11 (`REQ-07`) | `--single` | `"Abcdef12!@#"` (длина 11) | `RESULT: VALID \| strength=MEDIUM \| score=5/6 \| violations=NONE`, exit `0` | Граница стойкости: длина **11** (`MEDIUM`), на 1 короче порога `STRONG` (12) |
| **TC-04** | Пароль длиной 7 — короче минимума (`REQ-03`) | `--single` | `"Ab1!xyz"` (длина 7) | `RESULT: INVALID \| strength=WEAK \| score=4/6 \| violations=LEN_MIN`, exit `1` | Граница длины: **7** (на 1 меньше минимума `8`) |
| **TC-05** | Пароль длиной ровно 8 — минимум (`REQ-03,07`) | `--single` | `"Ab1!xyzw"` (длина 8) | `RESULT: VALID \| strength=MEDIUM \| score=5/6 \| violations=NONE`, exit `0` | Граница длины: ровно **8** (нижняя допустимая граница) |
| **TC-06** | Пароль длиной ровно 64 — максимум (`REQ-03,07`) | `--single` | `"Ab1!"` + 60 чередующихся символов (`xy...`, длина 64) | `RESULT: VALID \| strength=STRONG \| score=6/6 \| violations=NONE`, exit `0` | Граница длины: ровно **64** (верхняя допустимая граница) |
| **TC-07** | Пароль длиной 65 — длиннее максимума (`REQ-03`) | `--single` | `"Ab1!"` + 61 чередующийся символ (длина 65) | `RESULT: INVALID \| strength=WEAK \| score=5/6 \| violations=LEN_MAX`, exit `1` | Граница длины: **65** (на 1 больше максимума `64`) |
| **TC-08** | 3 одинаковых символа подряд в самом конце (`REQ-06`) | `--single` | `"Ab1!xaaa"` (длина 8, `'aaa'` в конце) | `RESULT: INVALID \| strength=WEAK \| score=4/6 \| violations=NO_REPEAT`, exit `1` | Граница повтора и индексации: ровно **3** одинаковых символа в последних 3 позициях строки |
| **TC-09** | Множественные нарушения, пробел и не-ASCII (`REQ-04,05,08`) | `--single` | `"пароль 1"` (кириллица, пробел, нет upper/special) | `RESULT: INVALID \| strength=WEAK \| score=1/6 \| violations=NO_SPACE,ASCII_ONLY,UPPER,LOWER,SPECIAL`, exit `1` | — |
| **TC-10** | Пакетная проверка файла с пустой строкой и ведущим пробелом (`REQ-02,10`) | `--file` | Файл `tests/batch_mixed.txt` (4 строки: валидная, пустая `""`, `" Ab1!xyzw"`, `"A1!b2@c3#d4$"`) | 4 строки `Line 1..4` (`Line 2`: `LEN_MIN,UPPER,LOWER,DIGIT,SPECIAL`; `Line 3`: `NO_SPACE`), `SUMMARY: total=4 valid=2 invalid=2`, exit `1` | — |
| **TC-11** | Чтение из `stdin` со 100% валидными строками (`REQ-02,08`) | `--stdin` | Поток `tests/batch_all_valid.txt` (2 валидных пароля) | `Line 1..2 VALID`, `SUMMARY: total=2 valid=2 invalid=0`, exit `0` | — |
| **TC-12** | Ошибочный ввод: несуществующий файл, плохой флаг и пустой файл 0 байт (`REQ-09,10`) | `--file`, `--bad` | 3 под-вызова: `--file tests/missing.txt`, `--bad`, `--file tests/empty_0bytes.txt` | В каждом вызове `ERROR:` в `stderr`, пустой `stdout`, exit `2` | Граница пустого файла: **0 строк** vs 1 пустая строка |
