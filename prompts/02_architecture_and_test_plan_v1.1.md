# Архитектура решения и план тестирования (версия v1.1 — обновлена после аудита КТ-2)

## 1. Архитектура Maven-проекта (Java 25 + Maven 3.9.12)

- **GAV:** `ru.piv021:password-policy-checker:1.0.0`
- **Пакет:** `ru.piv021.passwordchecker`
- **Сборка и зафиксированные версии плагинов (проверены в локальном `.m2`):**
  - `<maven.compiler.release>25</maven.compiler.release>` (OpenJDK `25.0.5.1`)
  - `maven-compiler-plugin:3.13.0`
  - `maven-surefire-plugin:3.5.2`
  - `maven-jar-plugin:3.4.2`
  - `maven-resources-plugin:3.3.1`
  - `maven-clean-plugin:3.2.0`
- **Зависимости:**
  - `main` (`src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java`): **0 сторонних библиотек** — только стандартный JDK (`java.io`, `java.nio.charset`, `java.nio.file`, `java.util`). Целевой объём: **100–130 строк** (внутри лимита 50–150). Архивная версия до исправления: `src_v1/PasswordPolicyChecker.java`.
  - `test`: `org.junit.jupiter:junit-jupiter:5.10.3` (исключительно `test`-scope для `mvn test`) + независимый shell-скрипт `tests/run_scenarios.sh`, запускающий скомпилированный байткод напрямую через `java` без каких-либо сторонних JAR.

---

## 2. Расширенная матрица тестовых сценариев (`TC-01` .. `TC-15`, редакция v1.1)

В наборе **15 различных сценариев**, из них **6 граничных**:

| ID | Сценарий / Проверяемое правило | Режим | Входные данные | Ожидаемый результат и код возврата | Граница правила (для граничных) |
|---|---|---|---|---|---|
| **TC-01** | Сильный валидный пароль (`REQ-01,05,07,08`) | `--single` | `"Str0ng!Pass#25"` (14 симв.) | `RESULT: VALID \| strength=STRONG \| score=6/6 \| violations=NONE`, exit `0` | — |
| **TC-02** | Граница повтора в конце: 2 одинаковых подряд (`REQ-06,07`) | `--single` | `"Abcd12!aa"` (9 симв., `'aa'` в конце) | `RESULT: VALID \| strength=MEDIUM \| score=5/6 \| violations=NONE`, exit `0` | Максимум **2** одинаковых символа подряд в последних позициях (`< 3` разрешено) |
| **TC-03** | Граница стойкости `MEDIUM`/`STRONG`: длина 11 vs длина 12 (`REQ-07`) | `--single` | 3a: `"Abcdef12!@#"` (11); 3b: `"Abcdef12!@#4"` (12) | 3a: `VALID \| strength=MEDIUM \| score=5/6 \| violations=NONE` (0); 3b: `VALID \| strength=STRONG \| score=6/6 \| violations=NONE` (0) | Порог `STRONG`: длина **11** (`MEDIUM`) vs ровно **12** (`STRONG`) |
| **TC-04** | Длина 7 — на 1 меньше минимума (`REQ-03`) | `--single` | `"Ab1!xyz"` (7 симв.) | `RESULT: INVALID \| strength=WEAK \| score=4/6 \| violations=LEN_MIN`, exit `1` | Нижняя граница длины - 1: **7** (`< 8`) |
| **TC-05** | Длина ровно 8 — минимально допустимая (`REQ-03,07`) | `--single` | `"Ab1!xyzw"` (8 симв.) | `RESULT: VALID \| strength=MEDIUM \| score=5/6 \| violations=NONE`, exit `0` | Нижняя граница длины: ровно **8** |
| **TC-06** | Длина ровно 64 — максимально допустимая (`REQ-03,07`) | `--single` | `"Ab1!"` + 60 симв. `"xy..."` (64 симв.) | `RESULT: VALID \| strength=STRONG \| score=6/6 \| violations=NONE`, exit `0` | Верхняя граница длины: ровно **64** |
| **TC-07** | Длина 65 — на 1 больше максимума (`REQ-03`) | `--single` | `"Ab1!"` + 61 симв. `"xy..."` (65 симв.) | `RESULT: INVALID \| strength=WEAK \| score=5/6 \| violations=LEN_MAX`, exit `1` | Верхняя граница длины + 1: **65** (`> 64`) |
| **TC-08** | 3 одинаковых символа в самом конце строки (`REQ-06`) | `--single` | `"Ab1!xaaa"` (8 симв., `'aaa'` в конце) | `RESULT: INVALID \| strength=WEAK \| score=4/6 \| violations=NO_REPEAT`, exit `1` | Граница индексации тройки: ровно **3** одинаковых символа в позициях `len-3..len-1` |
| **TC-09** | Повторы в начале и середине + отсутствие только `DIGIT` (`REQ-05,06`) | `--single` | 9a: `"aaaB1!xy"`; 9b: `"Ab1!cccx"`; 9c: `"Abcd!xyz"` (без цифр) | 9a/9b: `INVALID \| strength=WEAK \| score=4/6 \| violations=NO_REPEAT` (1); 9c: `INVALID \| strength=WEAK \| score=4/6 \| violations=DIGIT` (1) | — |
| **TC-10** | Множественные нарушения, не-ASCII и пробел / табуляция / спецсимвол `\u0007` (`REQ-04,05,08`) | `--single` | 10a: `"пароль 1"`; 10b: `"Ab1!\txyz"`; 10c: `"Ab1!\u0007xyz"` | 10a: `INVALID \| strength=WEAK \| score=2/6 \| violations=NO_SPACE,ASCII_ONLY,UPPER,LOWER,SPECIAL` (1); 10b: `violations=NO_SPACE` (1); 10c: `violations=ASCII_ONLY` (1) | — |
| **TC-11** | `--single` с пустой строкой `""` и паролем, начинающимся с дефиса (`REQ-01,03,05`) | `--single` | 11a: `""`; 11b: `"-Ab1!xyz"` | 11a: `INVALID \| strength=WEAK \| score=1/6 \| violations=LEN_MIN,UPPER,LOWER,DIGIT,SPECIAL` (1); 11b: `VALID \| strength=MEDIUM \| score=5/6 \| violations=NONE` (0) | — |
| **TC-12** | Пакетная проверка файла со смешанными строками и хвостовым пробелом (`REQ-02,04,10`) | `--file` | `tests/batch_mixed.txt`: `Str0ng!Pass#25`, `""`, `" Ab1!xyzw"`, `"Ab1!xyzw "` | `Line 1: VALID (STRONG 6/6)`, `Line 2: INVALID (1/6)`, `Line 3: INVALID (4/6 NO_SPACE)`, `Line 4: INVALID (4/6 NO_SPACE)`, `SUMMARY: total=4 valid=1 invalid=3`, exit `1` | — |
| **TC-13** | Пакетное чтение `--stdin` со 100% валидными строками (`REQ-02,08`) | `--stdin` | `tests/batch_all_valid.txt`: `"Str0ng!Pass#25"`, `"Ab1!xyzw"` | `Line 1: VALID (STRONG 6/6)`, `Line 2: VALID (MEDIUM 5/6)`, `SUMMARY: total=2 valid=2 invalid=0`, exit `0` | — |
| **TC-14** | Граница пустого файла (`0` байт) vs файл из 1 пустой строки `\n` и пустой `--stdin` (`REQ-10`) | `--file`, `--stdin` | 14a: `tests/empty_0bytes.txt`; 14b: пустой `stdin`; 14c: `tests/single_blank_line.txt` (`\n`) | 14a, 14b: `ERROR: Input contains no password lines` в `stderr`, exit `2`; 14c: `Line 1: INVALID`, `SUMMARY: total=1 valid=0 invalid=1`, exit `1` | Граница пустого ввода: **0 строк** (`ERROR`, код 2) vs **1 пустая строка `\n`** (`INVALID`, код 1) |
| **TC-15** | Ошибочные аргументы CLI и нечитаемый путь / каталог (`REQ-09`) | `--file`, др. | Без арг.; `--bad`; `--single`; `--file`; `--single a b`; `--stdin x`; `--file tests/missing.txt`; `--file tests` (каталог) | Для флагов -> `ERROR: Invalid arguments...` в `stderr`, exit `2`; для `missing.txt` и каталога `tests` -> `ERROR: Cannot read file: ...` в `stderr`, пустой `stdout`, exit `2` | — |
