================================================================================
Password Policy Checker (v2, финальная версия)
================================================================================

1. НАЗНАЧЕНИЕ
Консольная CLI-утилита на Java для проверки паролей на соответствие правилам
политики безопасности (LEN_MIN, LEN_MAX, NO_SPACE, ASCII_ONLY, UPPER, LOWER,
DIGIT, SPECIAL, NO_REPEAT) и детерминированной оценки стойкости (WEAK / MEDIUM
/ STRONG, балл 0..6) в одиночном и пакетном режимах (--single, --file, --stdin).

2. СРЕДА, ВЕРСИЯ JAVA И СБОРКА
- Платформа по требованиям пользователя: OpenJDK 25 (25.0.5.1), Apache Maven 3.9.12.
- Сторонние runtime-библиотеки: ОТСУТСТВУЮТ (используется только стандартный JDK).
  Исходный код в src/main/java синтаксически совместим с Java 17+.
- JUnit Jupiter 5.10.3 используется только в test-scope для команды `mvn test`.
- Автономный скрипт tests/run_scenarios.sh работает напрямую через `java` без JUnit.

3. ОБЪЁМ ИСХОДНОГО КОДА ПРОГРАММЫ
- Проверяемый файл программы:
  src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java
- Команда подсчёта строк:
  wc -l src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java
- Результат подсчёта: 127 строк (из них 119 непустых строк) — строго в пределах 50–150.
  Примечание: src/test/java/... содержит тестовый класс JUnit 5, а src_v1/ —
  архивную версию v1 до исправления учебного сбоя (в подсчёт программы не входят).

4. КОМАНДЫ СБОРКИ, ТЕСТИРОВАНИЯ И ЗАПУСКА (ИЗ КОРНЯ ПРОЕКТА)
А) Сборка и тесты через Maven 3.9.12:
  mvn -B clean test
  mvn -B package
  java -jar target/password-policy-checker-1.0.0.jar --single "Str0ng!Pass#25"

Б) Прямая компиляция и запуск на чистом JDK без Maven и без сторонних JAR:
  mkdir -p out
  javac -d out src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java
  java -cp out ru.piv021.passwordchecker.PasswordPolicyChecker --single "Str0ng!Pass#25"
  java -cp out ru.piv021.passwordchecker.PasswordPolicyChecker --file tests/batch_mixed.txt
  printf "Str0ng!Pass#25\nAb1!xyzw\n" | java -cp out ru.piv021.passwordchecker.PasswordPolicyChecker --stdin

В) Запуск автономного набора 15 сценариев (30 проверок):
  chmod +x tests/run_scenarios.sh
  ./tests/run_scenarios.sh out          # (или target/classes после mvn compile)

5. ФОРМАТ ВВОДА, ВЫВОДА И КОДЫ ВОЗВРАТА
- --single "<pwd>" : проверка 1 пароля -> RESULT: <VALID|INVALID> | strength=... | score=X/6 | violations=...
- --file <path>    : построчная проверка UTF-8 файла -> Line N: ... + SUMMARY: total=... valid=... invalid=...
- --stdin          : построчное чтение из stdin -> Line N: ... + SUMMARY: ...
- Коды возврата: 0 (все VALID), 1 (есть хотя бы один INVALID), 2 (ошибка CLI / файла / пустой ввод 0 строк).

6. РАСПОЛОЖЕНИЕ МАТЕРИАЛОВ В АРХИВЕ
- src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java  -- финальный код программы (v2, 127 строк)
- src/test/java/ru/piv021/passwordchecker/PasswordPolicyCheckerTest.java -- модульные тесты JUnit 5
- src_v1/PasswordPolicyChecker.java                                   -- исходная версия v1 до исправления сбоя
- pom.xml                                                             -- конфигурация Maven 3.9.12 (Java 25)
- tests/                                                              -- входные файлы и скрипт run_scenarios.sh
- prompts/                                                            -- постановка (v1.0 и v1.1), карта, контракты (вкл. неотправленный Шаг 6), пакет передачи, аудит, решения КТ-2, журнал, матрица и акт приёмки
- evidence/                                                           -- протоколы прогона v1_test_run.txt, defect_analysis.md, v2_regression_run.txt, v2_full_suite.txt, копии v1 и v2 кода
- README.txt / README.md                                              -- инструкции сборки, запуска и описание
- GitHub-репозиторий: https://github.com/piv021/password-policy-checker
================================================================================
