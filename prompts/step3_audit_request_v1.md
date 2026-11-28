# Запрос независимого аудита карты процесса и контрактов (Шаг 3, v1.0)

> Отправлен в отдельный изолированный чат (субагент `research`).

```text
Ты — независимый аудитор процесса разработки. Это отдельный изолированный чат: ты не видел предыдущей переписки и оцениваешь только приложенные проектные документы в `/home/ter/.gemini/antigravity/scratch/password-policy-checker/prompts/`.

Прочитай следующие файлы:
1. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/prompts/03_handoff_packet_audit.md`
2. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/prompts/00_requirements_and_criteria_v1.md`
3. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/prompts/01_process_map_v1.md`
4. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/prompts/02_architecture_and_test_plan_v1.md`
5. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/prompts/step1_contract_v1.md`
6. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/prompts/step2_contract_v1.md`
7. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/prompts/step3_audit_contract_v1.md`
8. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/prompts/step4_contract_v1.md`
9. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/prompts/step5_conditional_contract_v1.md`
10. `/home/ter/.gemini/antigravity/scratch/password-policy-checker/prompts/step6_conditional_not_sent_v1.md`

Выполни строгий аудит по 5 направлениям:
1. Входы и выходы шагов: у каждого ли из 6 шагов указаны обязательные входы (с источником) и выходы?
2. Контрольные точки: определены ли перед передачей промежуточных результатов и приёмкой проверяемый результат, способ проверки, принимающий решение человек и условие перехода?
3. Правила возврата и условные шаги: для каждой контрольной точки есть ли следующий шаг при успехе и шаг возврата при дефекте (или остановка для решения человека)? Логичны ли условные Шаг 5 и Шаг 6?
4. Требования `REQ-01..REQ-10` и тест-план `TC-01..TC-12`: есть ли несоответствия, двусмысленности, нехватка проверок (включая расчёты ожидаемых значений в `TC-*`) или конфликты со стеком (Java 25 + Maven 3.9.12 vs отсутствие сторонних библиотек)?
5. Ответь на 3 открытых вопроса из раздела 6 файла `03_handoff_packet_audit.md`.

Сформируй структурированный ответ на русском языке:
- Замечания с присвоенными ID (`AUD-01`, `AUD-02`, ...), указанием точного места (файл, шаг/КТ/REQ), сути проблемы и рекомендации.
- Ответы на 3 открытых вопроса (`Q-01`, `Q-02`, `Q-03`).
- Итоговый вывод о готовности карты процесса к переходу на Шаг 4 (реализация).
```
