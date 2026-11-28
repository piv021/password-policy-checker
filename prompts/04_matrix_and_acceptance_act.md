# Матрица трассируемости и Акт приёмки (Шаг 7 / КТ-4)

## 1. Матрица покрытия требований (`REQ-01` .. `REQ-10`)

- **Проверяемая финальная версия:** `v2` (`src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java`, `127` строк / `119` непустых строк).
- **Источники подтверждений:** `evidence/v2_full_suite.txt`, `evidence/v2_regression_run.txt`.

| ID | Суть требования | Сценарии проверки (CLI + JUnit) | Фактический статус | Подтверждение (артефакт) |
|---|---|---|---|---|
| **REQ-01** | Режим `--single <pwd>` (включая `""` и пароли с `-`) | `TC-01..TC-10`, `TC-11a`, `TC-11b`; JUnit `tc01..tc11` | **Проверено — PASS** | `evidence/v2_full_suite.txt` (строки 110–141) |
| **REQ-02** | Пакетные режимы `--file <path>` и `--stdin` с сохранением пробелов по краям | `TC-12`, `TC-13`; JUnit `tc12And13BatchFileAndStdin` | **Проверено — PASS** | `evidence/v2_full_suite.txt` (строки 142–143) |
| **REQ-03** | Границы длины `8..64` (`LEN_MIN`, `LEN_MAX`) | `TC-04`, `TC-05`, `TC-06`, `TC-07`; JUnit `tc04And05...`, `tc06And07...` | **Проверено — PASS** | `evidence/v2_regression_run.txt` (строки 36–43); `evidence/v2_full_suite.txt` (129–132) |
| **REQ-04** | Запрет пробелов/табуляций (`NO_SPACE`) и не-ASCII/управляющих символов (`ASCII_ONLY`) | `TC-10a`, `TC-10b`, `TC-10c`, `TC-12`; JUnit `tc10NonAsciiSpaceTabAndControlChars` | **Проверено — PASS** | `evidence/v2_full_suite.txt` (строки 137–139, 142) |
| **REQ-05** | Проверка 4 классов: `UPPER`, `LOWER`, `DIGIT`, `SPECIAL` | `TC-01`, `TC-09c`, `TC-10a`, `TC-11a`; JUnit `tc09...`, `tc10...`, `tc11...` | **Проверено — PASS** | `evidence/v2_full_suite.txt` (строки 125, 136, 137, 140) |
| **REQ-06** | Запрет 3 одинаковых символов подряд по всей строке (`NO_REPEAT`, включая конец) | `TC-02` (2 подряд допустимо), `TC-08` (3 в конце — исправлен сбоем `v1->v2`), `TC-09a`, `TC-09b` | **Проверено — PASS** | `evidence/v2_regression_run.txt` (строки 28–35); `evidence/v2_full_suite.txt` (126, 133–135) |
| **REQ-07** | Балл `score` (`0..6`) и уровень стойкости (`WEAK`, `MEDIUM`, `STRONG`, порог 11/12) | `TC-01`, `TC-03a`, `TC-03b`, `TC-04`, `TC-10a`, `TC-11a`; JUnit `tc03StrengthThreshold11Vs12` | **Проверено — PASS** | `evidence/v2_full_suite.txt` (строки 125, 127–129, 137, 140) |
| **REQ-08** | Фиксированный порядок `violations` (`NONE` при валидности) и коды возврата `0`/`1` | `TC-01..TC-13`; все JUnit-тесты | **Проверено — PASS** | `evidence/v2_full_suite.txt` (строки 44–56, 125–143) |
| **REQ-09** | Ошибки флагов CLI, нехватка/избыток аргументов, отсутствующий файл и каталог -> `ERROR:` в `stderr`, пустой `stdout`, код `2` | `TC-15a..TC-15h`; JUnit `tc14And15EmptyInputsAndCliErrors` | **Проверено — PASS** | `evidence/v2_full_suite.txt` (строки 147–154) |
| **REQ-10** | Пустой пакетный ввод (0 строк в файле/`stdin` -> код `2`) vs 1 пустая строка `\n` (`INVALID`, код `1`) | `TC-14a`, `TC-14b`, `TC-14c`; JUnit `tc14And15EmptyInputsAndCliErrors` | **Проверено — PASS** | `evidence/v2_full_suite.txt` (строки 144–146) |

**Непроверенные требования:** отсутствуют (10 из 10 требований проверены и подтверждены).  
**Расхождения на финальной версии:** отсутствуют.

---

## 2. Акт приёмки финальной версии программы

- **Наименование проекта:** `Password Policy Checker` (`ru.piv021:password-policy-checker:1.0.0`).
- **Принимаемая версия:** финальная версия **`v2`** (`src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java`, `127` строк / `119` непустых строк; контрольный архивный пакет `target/password-policy-checker-1.0.0.jar`). Эта же точная версия включена в ZIP-архив и репозиторий GitHub (`https://github.com/piv021/password-policy-checker`).
- **Проверенные результаты итогового прогона (`evidence/v2_full_suite.txt`):**
  1. `mvn -B clean test` (OpenJDK `25.0.5.1`, Maven `3.9.12`): **11 из 11 тестов JUnit 5 — `PASS` (`Failures: 0, Errors: 0, Skipped: 0`)**.
  2. `mvn -B package` и запуск `java -jar target/password-policy-checker-1.0.0.jar --single "Str0ng!Pass#25"`: **`BUILD SUCCESS`**, код возврата **`0`**.
  3. Прямая сборка и запуск без Maven и сторонних библиотек (`javac` + `java`): **`PASS`** (проверены валидный сценарий и исправленный `TC-08`).
  4. Автономный CLI-набор `./tests/run_scenarios.sh target/classes`: **15 сценариев / 30 атомарных проверок — `PASS` (`30/30`, `FAIL=0`)**.
- **Открытые дефекты и непроверенные требования:** **отсутствуют** (единственный учебный сбой версии `v1` в `hasTripleRepeat` исправлен за 1-ю попытку, повторно проверен и закрыт).
- **Конструктивные ограничения учебной версии (не являются дефектами, заложены постановкой):**
  1. Проверка ограничена синтаксисом ASCII-символов (`33..126`); кириллица и прочие Unicode-символы отклоняются с кодом `ASCII_ONLY`.
  2. Отсутствуют проверка по базам утечек (HIBP), словарные проверки, хеширование и генерация паролей.
  3. В пакетном режиме размер/длина строки оценивается в единицах `char` (`String.length()`).
- **Итоговый вердикт приёмки (КТ-4):** **`ПРИНЯТО`** (`piv021`, `28.11.2026`).
