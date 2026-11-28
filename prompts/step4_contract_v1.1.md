# Контракт Шага 4 (версия v1.1 — уточнён после аудита КТ-2) — Реализация версии v1 и первичный прогон

**Статус:** Готов к выполнению после КТ-2

### 1. Цель
Реализовать первую версию (`v1`) программы `PasswordPolicyChecker` на OpenJDK 25 + Maven 3.9.12 в пределах 50–150 строк без сторонних runtime-библиотек, подготовить JUnit-тесты и набор сценариев `tests/`, собрать и прогнать все 15 сценариев `TC-01..TC-15`.

### 2. Вход
- `prompts/00_requirements_and_criteria_v1.1.md` *(выход Шага 1 с поправками КТ-2)*.
- `prompts/02_architecture_and_test_plan_v1.1.md` *(выход Шага 2 с поправками КТ-2)*.
- `prompts/kt2_audit_decisions.md` *(выход КТ-2)*.

### 3. Действие
1. Создать `pom.xml` (Java 25, плагины `3.13.0` / `3.5.2` / `3.4.2`, без сторонних runtime-зависимостей, `junit-jupiter:5.10.3` только в `test`-scope).
2. Написать версию `v1` в `src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java` (с учебной демонстрацией граничного дефекта в проверке `NO_REPEAT` на последних 3 символах для проверки чувствительности тестов) и сохранить эталонную копию `v1` в `src_v1/PasswordPolicyChecker.java`.
3. Создать `src/test/java/ru/piv021/passwordchecker/PasswordPolicyCheckerTest.java`, входные файлы сценариев в `tests/` и независимый скрипт прогона `tests/run_scenarios.sh`.
4. Собрать проект через `mvn clean test` и `tests/run_scenarios.sh`, выполнить подсчёт строк `wc -l` и сохранить полный реальный протокол в `evidence/v1_test_run.txt`.

### 4. Ограничения
- Объём `PasswordPolicyChecker.java` строго от 50 до 150 строк (цель `100–130`).
- В `src/main/java` и в `tests/run_scenarios.sh` запрещены любые сторонние библиотеки.
- Реальные падения тестов в `evidence/v1_test_run.txt` сохраняются без приукрашивания.

### 5. Выход
- `pom.xml`
- `src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java` (`v1`)
- `src_v1/PasswordPolicyChecker.java` (архивная копия `v1`)
- `src/test/java/ru/piv021/passwordchecker/PasswordPolicyCheckerTest.java`
- `tests/` (входные файлы и `tests/run_scenarios.sh`)
- `evidence/v1_test_run.txt`

### 6. Критерий успешности
Программа `v1` компилируется на OpenJDK 25 + Maven 3.9.12, объём исходника в границах 50–150 строк, прогнаны все 15 сценариев `TC-01..TC-15` и результаты переданы на КТ-3.

### 7. Действия при неопределённости
При ошибке компиляции или выходе за лимит 50–150 строк — остановить переход и вернуть на исправление в рамках Шага 4; при обнаружении падения сценариев — зафиксировать результаты на КТ-3 и активировать условный Шаг 5 (или вернуться к Шагу 1/2, если ошибка в `REQ/TC`).
