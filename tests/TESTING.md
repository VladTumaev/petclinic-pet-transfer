# Тестирование модуля смены владельца питомца (Вариант 18)

## Расположение тестов

В соответствии со стандартной структурой Maven проекта Spring PetClinic автоматизированные тесты размещены в каталоге:
- `src/test/java/org/springframework/samples/petclinic/transfer/PetTransferServiceTest.java` — 10 модульных тестов (`TC-01` – `TC-10`, JUnit 5 + Mockito);
- `src/test/java/org/springframework/samples/petclinic/transfer/PetTransferIntegrationTest.java` — интеграционный тест на БД H2 (`TC-11`, `@SpringBootTest` + `@Transactional`).

## Команда запуска

```powershell
.\mvnw.cmd test
```

## Матрица тестовых сценариев

| Код | Сценарий и входные данные | Ожидаемый результат | Статус |
|---|---|---|---|
| TC-01 | Передача питомца `id=7` от `id=6` к `id=1` с причиной «  Передача родственнику  » | Пробелы обрезаны, вызван `reassignPetOwner(7, 6, 1)`, запись сохранена в `pet_transfers` | PASS |
| TC-02 | Передача тому же владельцу (`fromOwnerId=6`, `toOwnerId=6`) | `IllegalArgumentException`, БД не изменяется | PASS |
| TC-03 | Пустая / пробельная / `null` причина | `IllegalArgumentException`, БД не изменяется | PASS |
| TC-04 | Причина длиной 501 символ (лимит 500) | `IllegalArgumentException`, БД не изменяется | PASS |
| TC-05 | Несуществующий исходный владелец (`id=99`) | `IllegalArgumentException`, БД не изменяется | PASS |
| TC-06 | Несуществующий целевой владелец (`id=99`) | `IllegalArgumentException`, БД не изменяется | PASS |
| TC-07 | Питомец `id=999` не принадлежит исходному владельцу | `IllegalArgumentException`, БД не изменяется | PASS |
| TC-08 | Проверка сохранения списка посещений (`visits`) у питомца | Посещения питомца остаются без изменений | PASS |
| TC-09 | Формирование списка доступных новых владельцев | Текущий владелец исключён, список отсортирован по фамилии и имени | PASS |
| TC-10 | Получение истории передач питомца и проверка `petId <= 0` | История возвращается от новых к старым; при `petId=0` — исключение | PASS |
| TC-11 | Сквозной интеграционный тест на H2 (`Jean Coleman -> George Franklin`, питомец Samantha) | Карточка перенесена к новому владельцу, исчезла у прежнего, посещения сохранены, история записана | PASS |
