# Разбор сбоя и план восстановления (Шаги 4–5)

> **Статус дефекта (критерий 4.1):** **Учебный сбой** (намеренно воспроизведён в версии `v1` для проверки чувствительности граничных тестов и отработки цикла восстановления; прямо обозначен как учебный).

## 1. Симптом, вход, ожидание, факт и подтверждение
- **Версия результата:** `v1` (`src_v1/PasswordPolicyChecker.java`, копия в `src/main/java/...` до исправления).
- **Сценарий и вход:** `TC-08` (граничный сценарий), запуск `--single "Ab1!xaaa"` (длина 8, три одинаковых символа `'a'` в позициях `5, 6, 7` в конце строки).
- **Ожидание (по `REQ-06`, `REQ-07`, `REQ-08`):** `RESULT: INVALID | strength=WEAK | score=4/6 | violations=NO_REPEAT`, код возврата `1`.
- **Фактический результат:** `RESULT: VALID | strength=MEDIUM | score=5/6 | violations=NONE`, код возврата `0`.
- **Подтверждение:**
  - `evidence/v1_test_run.txt`: JUnit-тест `PasswordPolicyCheckerTest.tc08TripleRepeatAtEndMustFail` упал с ошибкой `expected: <1> but was: <0>` (`BUILD FAILURE`), а сценарий `TC-08` в `tests/run_scenarios.sh` вернул статус `FAIL` (`TOTAL_CHECKS=30 PASS=29 FAIL=1`).
- **Техническая причина:** В методе `hasTripleRepeat(String s)` (`src_v1/PasswordPolicyChecker.java`, строка 119) условие цикла записано как `i < s.length() - 3` вместо `i <= s.length() - 3` (off-by-one ошибка на верхней границе индекса). При длине `8` цикл останавливается на `i = 4` и не проверяет тройку с индекса `5` (`5, 6, 7`).

## 2. Область влияния и шаг возврата
- **Затронутые требования:**
  - **`REQ-06`** (прямое нарушение: пропуск 3 одинаковых символов в конце строки);
  - **`REQ-07`** (косвенное: завышенный `score` `5/6` вместо `4/6` и ошибочный уровень `MEDIUM` вместо `WEAK`);
  - **`REQ-08`** (косвенное: неверный код возврата `0` вместо `1` и `NONE` вместо `NO_REPEAT`).
- **Затронутые артефакты:** `src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java`, результат сборки `target/classes`, логи прогона.
- **Шаг возврата по карте процесса (`prompts/01_process_map_v1.1.md`):**
  - На контрольной точке **КТ-3** выявлен дефект реализации при корректных требованиях `REQ-06..08` и тест-плане `TC-08`. Поэтому возврат к Шагам 1–2 не требуется: выполняется переход к **Шагу 5 [УСЛОВНЫЙ]** (точечное исправление метода `hasTripleRepeat` из Шага 4, получение `v2`, сохранение `src_v1/` без изменений и повторная проверка).

## 3. План исправления и повторной проверки
- **Лимит попыток:** Попытка №1 из максимум 2 (`step5_fix_attempt1_request.md`).
- **Какие сценарии обязательно повторить (`4.4`):**
  1. Упавший сценарий: `TC-08` (`"Ab1!xaaa"`).
  2. Связанные с проверкой повторов и граничных индексов сценарии: `TC-02` (`"Abcd12!aa"` — граница 2 повтора в конце), `TC-09a` (`"aaaB1!xy"`), `TC-09b` (`"Ab1!cccx"`), а также граничные по длине `TC-04, TC-05, TC-06, TC-07`.
  3. Полный прогон: `mvn clean test` и все 15 сценариев (`30` проверок) в `tests/run_scenarios.sh`.

## 4. Итог устранения и решение человека
- **Выполненная попытка исправления:** Попытка **№1 из 2** (`prompts/step5_fix_attempt1_request.md` -> `prompts/step5_fix_attempt1_response.md`, чат `01dcbda9-54b8-4def-9a7b-6355cb30daaf`).
- **Суть правки (`v1 -> v2`):** В `src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java` (строка 120) условие цикла изменено с `i < s.length() - 3` на `i <= s.length() - 3`. Версия до исправления сохранена в `src_v1/PasswordPolicyChecker.java` и `evidence/PasswordPolicyChecker_v1.java`, версия после исправления — в `src/main/java/.../PasswordPolicyChecker.java` и `evidence/PasswordPolicyChecker_v2.java`.
- **Повторные проверки (`4.4`):**
  - `evidence/v2_regression_run.txt`: `REGRESSION_TOTAL=8 PASS=8 FAIL=0` (упавший `TC-08` и связанные `TC-02`, `TC-09a`, `TC-09b`, `TC-04..07` прошли).
  - `evidence/v2_full_suite.txt`: `mvn -B clean test` (`11/11` `PASS`), `mvn -B package` (`BUILD SUCCESS`), прямой запуск `javac`/`java` без Maven (`PASS`), `./tests/run_scenarios.sh target/classes` (`30/30` `PASS`), объём `v2` — `127` строк (`119` непустых).
- **Решение человека на КТ-3б (`4.5`):** **Исправлен и закрыт** (`piv021`). Условный Шаг 6 не активировался.
