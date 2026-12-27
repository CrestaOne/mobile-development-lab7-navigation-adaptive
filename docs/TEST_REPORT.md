# Отчёт о тестировании лабораторной работы 7

Дата проверки: 27.12.2026.

## Окружение

- эмулятор Android 8.0 (API 26), `sdk_phone_x86_64`, изначально
  1080 × 1920 пикселей и 420 dpi;
- JDK 17, Gradle 9.6.0, Android Gradle Plugin 9.5.3, Kotlin Compose plugin
  2.5.0, Compose BOM 2026.09.00;
- навигация: `navigation-compose` и `navigation-testing` 2.8.5;
- для адаптивности Reply и MyCity используется `material3-window-size-class`;
- реальные скриншоты снимались через `adb shell screencap`.

## Cupcake — инструментальные тесты

Команда: `gradlew connectedDebugAndroidTest`.

### CupcakeScreenNavigationTest — 10 тестов

- `cupcakeNavHost_verifyStartDestination`
- `cupcakeNavHost_verifyBackNavigationNotShownOnStartOrderScreen`
- `cupcakeNavHost_clickOneCupcake_navigatesToSelectFlavorScreen`
- `cupcakeNavHost_clickNextOnFlavorScreen_navigatesToPickupScreen`
- `cupcakeNavHost_clickBackOnFlavorScreen_navigatesToStartOrderScreen`
- `cupcakeNavHost_clickCancelOnFlavorScreen_navigatesToStartOrderScreen`
- `cupcakeNavHost_clickNextOnPickupScreen_navigatesToSummaryScreen`
- `cupcakeNavHost_clickBackOnPickupScreen_navigatesToFlavorScreen`
- `cupcakeNavHost_clickCancelOnPickupScreen_navigatesToStartOrderScreen`
- `cupcakeNavHost_clickCancelOnSummaryScreen_navigatesToStartOrderScreen`

### CupcakeOrderScreenTest — 4 теста

- `startOrderScreen_verifyContent`
- `selectOptionScreen_verifyContent`
- `selectOptionScreen_optionSelected_NextButtonEnabled`
- `summaryScreen_verifyContentDisplay`

Итого: **14 тестов, 14 пройдено, 0 ошибок, 0 сбоев**.
Машиночитаемый отчёт: [cupcake-instrumented-tests.xml](tests/cupcake-instrumented-tests.xml).
Тест даты получает строку тем же русским форматтером, что и `OrderViewModel`.

## Reply — инструментальные тесты адаптивности

Команда: `gradlew connectedDebugAndroidTest`.

### ReplyAppTest — 3 теста

- `compactDevice_verifyUsingBottomNavigation`
- `mediumDevice_verifyUsingNavigationRail`
- `expandedDevice_verifyUsingNavigationDrawer`

### ReplyAppStateRestorationTest — 2 теста

- `compactDevice_selectedEmailEmailRetained_afterConfigChange`
- `expandedDevice_selectedEmailEmailRetained_afterConfigChange`

Итого: **5 тестов, 5 пройдено, 0 ошибок, 0 сбоев**.
Машиночитаемый отчёт: [reply-instrumented-tests.xml](tests/reply-instrumented-tests.xml).

Примечание: в тесте восстановления состояния для Expanded перед выбором
третьего письма список прокручивается к карточке. Это учитывает возросшую
высоту русского текста на физически узком экране, когда тест принудительно
включает Expanded. Добавлен тестовый тег `email_list`.

## MyCity — модульные тесты ViewModel и данных

Команда: `gradlew testDebugUnitTest`.
Класс `com.example.mycity.ui.MyCityViewModelTest`.

| Тест | Результат |
|---|---|
| `initialState_restaurantsWithoutSelectedPlace` | пройден |
| `onCategorySelected_updatesCategoryAndClearsPlace` | пройден |
| `onPlaceSelected_storesPlaceAndItsCategory` | пройден |
| `onPlaceSelectedById_resolvesPlaceFromDataLayer` | пройден |
| `clearSelectedPlace_keepsCategory` | пройден |
| `dataProvider_containsAtLeastThreePlacesInEveryCategory` | пройден |

Итого: **6 тестов, 0 ошибок, 0 сбоев**. Отчёт:
[mycity-unit-tests.xml](tests/mycity-unit-tests.xml).

## LunchTray — модульные тесты ViewModel

Команда: `gradlew testDebugUnitTest`.
Класс `com.example.lunchtray.ui.OrderViewModelTest`.

| Тест | Результат |
|---|---|
| `initialState_isEmpty` | пройден |
| `selectingAllCourses_calculatesTaxAndTotal` | пройден |
| `replacingEntree_doesNotCountPreviousItemTwice` | пройден |
| `resetOrder_clearsSelection` | пройден |

Итого: **4 теста, 0 ошибок, 0 сбоев**. Отчёт:
[lunchtray-unit-tests.xml](tests/lunchtray-unit-tests.xml).

## Ручная проверка на эмуляторе

### Cupcake

Пройден заказ: «Один капкейк» → вкус «Шоколад» → дата `пн дек. 28` →
экран «Детали заказа». Проверены русские заголовки, автоматическая стрелка
«Назад» на всех экранах кроме стартового, «Отмена», расчёт стоимости,
валюта и дата в русском формате. Скриншоты: `Cupcake_start`, `Cupcake_flavor`,
`Cupcake_pickup`, `Cupcake_summary`.

### Reply

- физический телефон 1080 × 1920, 420 dpi (ширина 411 dp): нижняя
  `NavigationBar`, только список; нажатие на письмо открывает полноэкранные
  детали, системная кнопка «Назад» возвращает к списку;
- плотность 280 dpi при том же размере (ширина 617 dp, Medium):
  `NavigationRail`, список без деталей;
- плотность 200 dpi (ширина 864 dp, Expanded): `PermanentNavigationDrawer`
  шириной 280 dp и две панели «список + письмо» одновременно.

Ширина 280 dp для панели выбрана после проверки русского текста: слово
«Отправленные» перестало переноситься на две строки. Скриншоты:
`Reply_compact`, `Reply_compact_details`, `Reply_medium`, `Reply_expanded`.

### LunchTray

Пройден весь заказ: «Начать заказ» → «Цветная капуста» → «Летний салат» →
«Лесные ягоды» → «Оформление заказа». Проверено, что:

- заголовок AppBar меняется на каждом экране;
- стрелка «Назад» появляется после старта;
- выбранные блюда сохраняются в `OrderViewModel`;
- итог рассчитывается как `$9.00` + налог `$0.72` = `$9.72`;
- «ОТПРАВИТЬ» и «ОТМЕНА» возвращают на стартовый экран и сбрасывают заказ.

Скриншоты: `LunchTray_start`, `LunchTray_entree`, `LunchTray_side_dish`,
`LunchTray_accompaniment`, `LunchTray_checkout`.

### MyCity

- Compact 411 dp: `NavigationBar` с пятью разделами, одноколоночная сетка
  карточек с фото; переключение на «Кино» показывает кинотеатры; выбор
  «Премьер» открывает подробности с заголовком «О месте» и кнопкой «Назад»;
- Medium 617 dp: `NavigationRail`, адаптивная сетка перестраивается в два
  столбца;
- Expanded 864 dp: постоянная боковая панель с категориями, список слева и
  детали справа. До выбора показана подсказка; нажатие «Берег» показывает
  фотографию, рейтинг, описание и адрес в правой панели. Переключение на
  «Парки» обновляет список и сбрасывает старое выбранное место.

Скриншоты: `MyCity_compact`, `MyCity_compact_details`, `MyCity_cinemas`,
`MyCity_medium`, `MyCity_expanded_empty`, `MyCity_expanded`.

## Сводка

| Набор | Тестов | Пройдено |
|---|---:|---:|
| Cupcake — Compose Navigation и экраны | 14 | 14 |
| Reply — адаптивные паттерны и восстановление состояния | 5 | 5 |
| MyCity — ViewModel и каталог | 6 | 6 |
| LunchTray — ViewModel и расчёты | 4 | 4 |
| **Всего** | **29** | **29** |
