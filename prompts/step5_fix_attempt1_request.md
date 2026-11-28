# Запрос на исправление дефекта — Шаг 5 [УСЛОВНЫЙ], попытка №1 из 2

> Отправлен в чат субагента `self` (`01dcbda9-54b8-4def-9a7b-6355cb30daaf`) в рамках контракта `prompts/step5_conditional_contract_v1.1.md`. Точный отправленный текст:

```text
Выполни Шаг 5 (попытка исправления №1 из максимум 2) строго по контракту `prompts/step5_conditional_contract_v1.1.md`.

Прочитай файлы:
1. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/prompts/step5_conditional_contract_v1.1.md`
2. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/evidence/defect_analysis.md`
3. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/evidence/v1_test_run.txt`
4. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java`

Задача:
1. Не изменяя архивную копию `src_v1/PasswordPolicyChecker.java`, исправь дефект границы индексации в методе `hasTripleRepeat` в файле `src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java` (и обнови комментарий класса на версию `v2`), сохранив объём файла строго в пределах 50–150 строк и отсутствие сторонних библиотек.
2. Запусти компипиляцию (`mvn -B compile`) и повторный регрессионный прогон упавшего сценария (`TC-08`: `"Ab1!xaaa"`) и связанных с изменением сценариев (`TC-02`: `"Abcd12!aa"`, `TC-09a`: `"aaaB1!xy"`, `TC-09b`: `"Ab1!cccx"`, `TC-04`: `"Ab1!xyz"`, `TC-05`: `"Ab1!xyzw"`, `TC-06`: длина 64, `TC-07`: длина 65), сохранив реальные команды и выводы в `/home/ter/.gemini/antigravity/scratch/password-policy-checker/evidence/v2_regression_run.txt` (используй относительные пути внутри проекта).
3. Запусти полный прогон `mvn -B clean test`, `mvn -B package`, прямой запуск без Maven (`javac -d /tmp/ppc_out src/main/java/ru/piv021/passwordchecker/PasswordPolicyChecker.java && java -cp /tmp/ppc_out ...` с последующей очисткой `/tmp/ppc_out`), запуск упакованного JAR (`java -jar target/password-policy-checker-1.0.0.jar --single "Str0ng!Pass#25"`), полный скрипт `./tests/run_scenarios.sh target/classes`, а также подсчёт строк `wc -l`, сохранив реальный вывод в `/home/ter/.gemini/antigravity/scratch/password-policy-checker/evidence/v2_full_suite.txt`.
4. Верни краткий точный отчёт: какая строка изменена, сколько строк в `v2` и какие фактические результаты получены по `v2_regression_run.txt` и `v2_full_suite.txt`. Не создавай PDF, ZIP и GitHub-репозиторий (это Шаг 7).
```
