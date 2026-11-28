# Password Policy Checker

CLI-утилита на Java (`OpenJDK 25.0.5.1` + `Apache Maven 3.9.12`) для проверки паролей на соответствие политике безопасности и оценки их стойкости (`WEAK` / `MEDIUM` / `STRONG`).

## Ключевые особенности
- **Ноль сторонних runtime-библиотек** в основном коде (`src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java` — ровно `127` строк / `119` непустых строк).
- **Три режима работы:** `--single <pwd>`, `--file <path>`, `--stdin`.
- **9 детерминированных правил:** `LEN_MIN`, `LEN_MAX`, `NO_SPACE`, `ASCII_ONLY`, `UPPER`, `LOWER`, `DIGIT`, `SPECIAL`, `NO_REPEAT`.
- **Полный комплект проектной документации:** постановка (`v1.0` и `v1.1`), карта процесса (7 шагов), 7-элементные контракты, аудит в отдельном чате, разбор сбоя и восстановления (`v1 -> v2`), 15 CLI-сценариев (`30` проверок) и 11 JUnit-тестов.

## Сборка и запуск

```bash
# Maven 3.9.12 + OpenJDK 25
mvn -B clean test
mvn -B package
java -jar target/password-policy-checker-1.0.0.jar --single "Str0ng!Pass#25"

# Прямая компиляция и запуск без Maven и без сторонних JAR
mkdir -p out
javac -d out src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java
java -cp out ru.piv021.passwordchecker.PasswordPolicyChecker --single "Str0ng!Pass#25"
./tests/run_scenarios.sh out
```

Подробнее о структуре архива и правилах проверки — в [README.txt](README.txt) и каталогах [`prompts/`](prompts/) и [`evidence/`](evidence/).

**Репозиторий GitHub:** https://github.com/piv021/password-policy-checker
