# Перечень изменений проекта (Вариант 18)

## Добавленные компоненты

- `src/main/java/org/springframework/samples/petclinic/transfer/PetTransfer.java` — JPA-сущность записи истории смены владельца (`pet_transfers`).
- `src/main/java/org/springframework/samples/petclinic/transfer/PetTransferRepository.java` — Spring Data JPA репозиторий истории и атомарного SQL-обновления `pets.owner_id`.
- `src/main/java/org/springframework/samples/petclinic/transfer/PetTransferService.java` — бизнес-логика валидации, проверки смены владельца, переноса питомца и фиксации истории.
- `src/main/java/org/springframework/samples/petclinic/transfer/PetTransferController.java` — MVC-контроллер маршрутов `GET/POST /owners/{ownerId}/pets/{petId}/transfer`.
- `src/main/resources/templates/transfer/petTransferForm.html` — шаблон формы выбора нового владельца, ввода причины и таблицы истории передач.
- `src/test/java/org/springframework/samples/petclinic/transfer/PetTransferServiceTest.java` — 10 модульных тестов JUnit 5 / Mockito.
- `src/test/java/org/springframework/samples/petclinic/transfer/PetTransferIntegrationTest.java` — интеграционный тест на БД H2.
- `test-data/sample-transfers.json`, `tests/TESTING.md`, `TASK.md`, `BASELINE.md`, `README.md`, `docs/CHANGES.md`.

## Изменённые файлы исходного приложения

- `src/main/resources/db/h2/schema.sql` — добавлена таблица `pet_transfers` с внешними ключами на `pets(id)` и `owners(id)` и индексом `pet_transfers_pet_id`.
- `src/main/resources/templates/owners/ownerDetails.html` — добавлены вывод уведомлений `transferMessage` / `transferError` и ссылка «Передать владельцу» в карточке каждого питомца.
