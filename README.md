# Лабораторная работа 7. Навигация. Адаптив под разный формат экрана

В репозитории выполнены практическая часть и все контрольные задания. Каждое
приложение — самостоятельный проект с собственной Gradle-обёрткой:

| Проект | Что демонстрирует |
|---|---|
| [Cupcake](Cupcake/) — **«Капкейки»** | Jetpack Navigation Compose: четыре экрана заказа, `NavHost`, `navigate`, `popBackStack`, `navigateUp`, динамический `TopAppBar`, `ACTION_SEND`, 14 UI-тестов |
| [Reply](Reply/) — **«Письма»** | Адаптивный почтовый клиент из практической части: нижняя навигация → `NavigationRail` → постоянная боковая панель, list-detail на широком экране, `BackHandler`, 5 UI-тестов |
| [LunchTray](LunchTray/) — **«Ланч-трей»** | Контрольное задание 1: навигация между стартом, основным блюдом, гарниром, дополнением и оформлением заказа; отмена и отправка со сбросом |
| [MyCity](MyCity/) — **«Мой город»** | Контрольное задание 2: оригинальный городской гид с 17 местами в пяти категориях, фотографиями, `ViewModel`, UDF, Jetpack Navigation и тремя адаптивными компоновками |

Интерфейсы, пользовательские строки, игровые/справочные данные и подписи
доступности русифицированы. Фирменный векторный логотип `REPLY` и адреса
электронной почты оставлены как исходные обозначения учебного приложения.

## 1. Cupcake: навигация по заказу

### Маршруты и состояние

В `CupcakeScreen.kt` объявлен `enum class CupcakeScreen` с четырьмя
маршрутами:

```text
Start → Flavor → Pickup → Summary
```

`rememberNavController()` создаёт контроллер, `NavHost` связывает маршруты с
экранами:

- `StartOrderScreen` — выбор количества: один, шесть или двенадцать капкейков;
- `SelectOptionScreen` — выбор вкуса или даты получения;
- `OrderSummaryScreen` — итоговые данные заказа.

Параметры текущего выбора хранятся в `OrderViewModel` как `StateFlow`.
События экранов передаются вверх в ViewModel и контроллер навигации.
`setQuantity`, `setFlavor`, `setDate` обновляют `OrderUiState`, а цена
пересчитывается автоматически. За доставку в тот же день добавляется
надбавка; итог форматируется через `NumberFormat.getCurrencyInstance()`.
Даты строятся на четыре дня вперёд и форматируются по-русски
(`SimpleDateFormat("E MMM d", Locale.forLanguageTag("ru-RU"))`), поэтому
подписи не зависят от английской системной локали эмулятора.

### Навигация, заголовки и отмена

- `navController.navigate(CupcakeScreen.Flavor.name)` и аналогичные вызовы
  переходят вперёд и добавляют запись в back stack.
- `currentBackStackEntryAsState()` определяет текущий экран. `CupcakeAppBar`
  получает его из `CupcakeScreen.valueOf(route)` и показывает русский
  заголовок из `@StringRes title`.
- Стрелка «Назад» отображается только при
  `navController.previousBackStackEntry != null` и вызывает `navigateUp()`.
- `cancelOrderAndNavigateToStart()` сбрасывает `OrderViewModel` и вызывает
  `popBackStack(CupcakeScreen.Start.name, inclusive = false)`: вся цепочка
  экранов заказа удаляется, пользователь возвращается на старт и не может
  вернуться к отменённым шагам системной кнопкой.
- `shareOrder()` создаёт `Intent(ACTION_SEND)` с темой и текстом заказа и
  открывает системный chooser; это внешняя навигация, не `NavHost`.

Русские строки включают правильные формы множественного числа: `%d капкейк`,
`%d капкейка`, `%d капкейков`. Экран `Start` использует `app_name`
«Капкейки», остальные заголовки — «Выберите вкус», «Выберите дату
получения», «Детали заказа».

| Старт | Вкус выбран, кнопка «Далее» активна |
|---|---|
| ![Капкейки: выбор количества](docs/screenshots/Cupcake_start.png) | ![Капкейки: выбор вкуса](docs/screenshots/Cupcake_flavor.png) |
| **Выбор даты: русские даты и цена** | **Итог заказа** |
| ![Капкейки: выбор даты получения](docs/screenshots/Cupcake_pickup.png) | ![Капкейки: детали заказа](docs/screenshots/Cupcake_summary.png) |

### Тестирование Cupcake

Сохранены и адаптированы официальные инструментальные тесты:

- `CupcakeScreenNavigationTest` — **10 тестов**: стартовый маршрут, отсутствие
  стрелки «Назад» на старте, переходы вперёд, возврат стрелкой, возврат
  системным Back, отмена на Flavor/Pickup/Summary, выбор даты и переход к
  Summary.
- `CupcakeOrderScreenTest` — **4 теста**: содержимое стартового экрана,
  выбранный/невыбранный вариант и активация «Далее», содержимое сводки.

Все **14 из 14** инструментальных тестов пройдены на эмуляторе. Тест даты
использует тот же русский `SimpleDateFormat`, что и приложение; тестовое
окружение с `TestNavHostController` проверяет именно маршрут навигационного
хоста. Отчёт: [cupcake-instrumented-tests.xml](docs/tests/cupcake-instrumented-tests.xml).

## 2. Reply: адаптивная навигация и list-detail

### Что уже было в стартовом коде и что изменено

Reply — почтовый клиент с четырьмя папками: «Входящие», «Отправленные»,
«Черновики», «Спам». `ReplyViewModel` хранит `mailboxes`,
`currentSelectedEmail`, `currentMailbox` и `isShowingHomepage` в `StateFlow`.
На компактном экране `ReplyHomeScreen` выбирает между списком и
`ReplyDetailsScreen`; `BackHandler` в деталях возвращает список. На широком
экране список и открытое письмо отображаются одновременно.

В `ui/utils/WindowStateUtils.kt` определены два перечисления:

```kotlin
enum class ReplyNavigationType { BOTTOM_NAVIGATION, NAVIGATION_RAIL, PERMANENT_NAVIGATION_DRAWER }
enum class ReplyContentType { LIST_ONLY, LIST_AND_DETAIL }
```

`MainActivity` вычисляет `calculateWindowSizeClass(this)`. `ReplyApp`
сопоставляет `WindowWidthSizeClass` с типами навигации и контента:

| Ширина окна | `WindowWidthSizeClass` | Навигация | Контент |
|---|---|---|---|
| до 600 dp | Compact | `NavigationBar` внизу | только список; письмо открывается отдельным экраном |
| 600–839 dp | Medium | `NavigationRail` слева | только список |
| ≥ 840 dp | Expanded | `PermanentNavigationDrawer` | `ReplyListAndDetailContent`: список слева, письмо справа |

Для Expanded `ReplyDetailsScreen` вызывается с `isFullScreen = false`: верхняя
панель деталей скрыта, отступы карточки адаптированы, тема письма не
дублируется. При отключённом полноэкранном режиме системный Back вызывает
`activity.finish()`; на компактном экране `BackHandler` возвращает к списку.
Анимация `AnimatedVisibility` плавно показывает rail или нижнюю панель.

В лабораторной локализованы все 83 строковых ресурса: заголовки, папки,
действия, имена отправителей и 12 учебных писем. Для длинного русского слова
«Отправленные» ширина постоянной панели увеличена с 240 до 280 dp — подпись
помещается в одну строку.

### Три адаптивных состояния Reply

| Compact, 411 dp: нижняя навигация | Compact: открытое письмо |
|---|---|
| ![Письма: компактный экран, нижняя навигация](docs/screenshots/Reply_compact.png) | ![Письма: экран открытого письма](docs/screenshots/Reply_compact_details.png) |
| **Medium, 617 dp: Navigation Rail** | **Expanded, 864 dp: постоянная панель и list-detail** |
| ![Письма: средний экран, боковая панель навигации](docs/screenshots/Reply_medium.png) | ![Письма: широкий экран, список и письмо одновременно](docs/screenshots/Reply_expanded.png) |

Все состояния сняты на одном эмуляторе Android 8.0. Ширина окна менялась
через `adb shell wm density` при физическом размере 1080 × 1920: 420 dpi
даёт 411 dp (Compact), 280 dpi — 617 dp (Medium), 200 dpi — 864 dp
(Expanded). Это проверяет именно классификацию доступной ширины, а не
подмену значения в коде.

### Тесты Reply

- `ReplyAppTest` — 3 теста: для Compact существует нижняя навигация, для
  Medium — rail, для Expanded — постоянная панель.
- `ReplyAppStateRestorationTest` — 2 теста: выбранное письмо и экран деталей
  сохраняются после `StateRestorationTester.emulateSavedInstanceStateRestore()`
  на компактном и широком экранах.

Все **5 из 5** прошли. Чтобы тест третьего письма оставался корректным при
русском тексте увеличенной высоты, в Expanded тест прокручивает список к
карточке перед нажатием. Для надёжного поиска списку назначен тест-тег
`email_list`. Отчёт: [reply-instrumented-tests.xml](docs/tests/reply-instrumented-tests.xml).

## 3. Контрольное задание: LunchTray

В проекте `LunchTray` реализована линейная навигация меню:

```text
Start → Entree → SideDish → Accompaniment → Checkout
```

`LunchTrayScreen` — `enum class` с заголовками `@StringRes`; `NavHost`
связывает маршруты с `StartOrderScreen`, `EntreeMenuScreen`,
`SideDishMenuScreen`, `AccompanimentMenuScreen`, `CheckoutScreen`.
`LunchTrayAppBar` показывает текущий заголовок и стрелку возврата только при
наличии предыдущего элемента back stack. `navigate`, `navigateUp`,
`popBackStack` применяются по назначению.

Выбор блюда передаётся в `OrderViewModel` событиями `updateEntree`,
`updateSideDish`, `updateAccompaniment`. Он пересчитывает подытог, налог 8 %
и итог. Повторный выбор заменяет позицию и не удваивает её цену. «ОТПРАВИТЬ»
на Checkout и «ОТМЕНА» на любом экране вызывают `resetOrder()` и
`popBackStack(Start, inclusive = false)`.

Переведены заголовки и 11 позиций меню с описаниями: основные блюда,
гарниры и дополнения. Цены форматируются `NumberFormat`, поэтому валютный
знак зависит от локали устройства.

| Старт | Основное блюдо — выбрана острая сковорода |
|---|---|
| ![Ланч-трей: старт](docs/screenshots/LunchTray_start.png) | ![Ланч-трей: выбор основного блюда](docs/screenshots/LunchTray_entree.png) |
| Гарнир — выбран летний салат | Дополнение — выбраны лесные ягоды |
| ![Ланч-трей: выбор гарнира](docs/screenshots/LunchTray_side_dish.png) | ![Ланч-трей: выбор дополнения](docs/screenshots/LunchTray_accompaniment.png) |

![Ланч-трей: оформление заказа, подытог 9 долларов, налог 0.72, итог 9.72](docs/screenshots/LunchTray_checkout.png)

На эмуляторе вручную пройден весь заказ и проверено, что Checkout показывает
выбранные позиции и суммы `$9.00`, `$0.72`, `$9.72`. Нажатие «ОТПРАВИТЬ»
возвращает стартовый экран с пустым заказом. Повторный вход в меню и
«ОТМЕНА» также возвращает на старт.

Добавлены четыре модульных теста `OrderViewModelTest`: пустое начальное
состояние, расчёт суммы/налога/итога для полного заказа, замена основного
блюда без двойного учёта, сброс заказа. Все **4 из 4** пройдены.
Отчёт: [lunchtray-unit-tests.xml](docs/tests/lunchtray-unit-tests.xml).

## 4. Контрольное задание: оригинальное приложение «Мой город»

### Данные и архитектура

`MyCity` — самостоятельный проект, а не копия Reply. Он содержит четыре
раздела исходников:

```text
data/Place.kt                   неизменяемая модель места и перечисление категорий
data/LocalPlacesDataProvider.kt локальный источник 17 мест
ui/MyCityUiState.kt             неизменяемое состояние экрана
ui/MyCityViewModel.kt           StateFlow, события UDF
ui/MyCityApp.kt                 Jetpack Navigation и адаптивные компоновки
ui/theme/MyCityTheme.kt         цветовая схема приложения
```

`Place` содержит идентификатор, категорию, `@DrawableRes` фотографии,
строковые ресурсы названия, описания и адреса, рейтинг. Названия, адреса и
рейтинги вымышлены для учебной демонстрации; фотографии — открытые
иллюстрации с Wikimedia Commons, авторы и лицензии перечислены в
[docs/PHOTO_CREDITS.md](docs/PHOTO_CREDITS.md).

Пять категорий и 17 мест:

| Категория | Количество | Места |
|---|---:|---|
| Рестораны | 4 | Берег, Таёжная кухня, Паста и вино, Восточный квартал |
| Парки | 4 | Сосновый бор, Осенний парк, Ботанический сад, Парк скульптур |
| Кофейни | 3 | Зёрна, Пар и пенка, Утренний свет |
| Кинотеатры | 3 | Премьер, Иллюзион, Открытый экран |
| Торговые центры | 3 | Галерея, Северный, Речной квартал |

ViewModel следует однонаправленному потоку данных:

```kotlin
private val _uiState = MutableStateFlow(MyCityUiState())
val uiState: StateFlow<MyCityUiState> = _uiState.asStateFlow()
```

`MyCityApp` получает состояние через `collectAsState()` и передаёт наверх
события `onCategorySelected`, `onPlaceSelected`, `onPlaceSelectedById`,
`clearSelectedPlace`. UI не изменяет `MyCityUiState` напрямую. Навигация
вынесена в UI-слой, данные и их фильтрация — в `data`, логика выбора — в
ViewModel. Поворот экрана и изменение конфигурации сохраняют выбранную
категорию и место в `ViewModel`.

### Jetpack Navigation и компактный/средний экраны

Маршруты имеют вид `category/{categoryName}` и `place/{placeId}`.
`rememberNavController()` и `NavHost` подключены в `MyCityCompactLayout`.
Стартовый маршрут — `category/RESTAURANTS`. При переходе к категории
используются `popUpTo(START_ROUTE) { inclusive = false }` и
`launchSingleTop = true`, чтобы не накапливать дубликаты при переключении
нижней навигации. При нажатии на карточку вызывается
`navController.navigate("place/${place.id}")`, а `LaunchedEffect` маршрута
синхронизирует выбранное место с ViewModel.

На компактном и среднем экранах детали открываются отдельным полноэкранным
маршрутом. В `MyCityCompactLayout` установлен `BackHandler(enabled=isDetails)`
и стрелка «Назад» в `CenterAlignedTopAppBar`; оба обработчика очищают выбор и
вызывают `popBackStack()`. Заголовок AppBar зависит от состояния: на списке
это название категории, на деталях — «О месте».

### Адаптив по Window Size Class

`MainActivity` получает `calculateWindowSizeClass(this).widthSizeClass` и
передаёт его в `MyCityApp`. В зависимости от класса:

- **Compact** — `Scaffold` с `NavigationBar` из пяти пунктов; карточки
  используют `LazyVerticalGrid(GridCells.Adaptive(minSize = 240.dp))`, что на
  телефоне даёт одну колонку.
- **Medium** — интерфейс списка размещён рядом с `NavigationRail`; та же
  адаптивная сетка сама перестраивается в две колонки.
- **Expanded** — `PermanentNavigationDrawer` с полным названием каждой
  категории и `PermanentDrawerSheet`. Основная область — list-detail:
  слева список выбранной категории, справа `PlaceDetailsContent`. До выбора
  показана подсказка «Выберите место из списка…». При выборе карточка
  выделяется рамкой и цветом, а правая панель обновляется без перехода на
  другой экран. При смене категории старое выбранное место сбрасывается.

Карточка содержит широкую фотографию с рейтингом, название, краткое описание и
адрес. На детальной панели — крупное фото, категория, название, рейтинг,
заголовок «Почему стоит зайти», описание и выделенный блок «Адрес».
Изображения используют `ContentScale.Crop`, поэтому сетка остаётся ровной,
а на детальной странице фото эффектно заполняет широкую карточку. Для
каждого изображения задан русский `contentDescription`.

### Скриншоты MyCity

| Compact 411 dp | Compact: подробности кинотеатра «Премьер» |
|---|---|
| ![Мой город: компактный экран, нижняя навигация](docs/screenshots/MyCity_compact.png) | ![Мой город: экран О месте, кинотеатр Премьер](docs/screenshots/MyCity_compact_details.png) |
| **Переключение категории «Кино»** | **Medium 617 dp: Navigation Rail и две колонки карточек** |
| ![Мой город: категория Кинотеатры](docs/screenshots/MyCity_cinemas.png) | ![Мой город: средний экран с Navigation Rail](docs/screenshots/MyCity_medium.png) |

**Expanded 864 dp: постоянная панель, список и подробности одновременно**

![Мой город: широкий экран до выбора места](docs/screenshots/MyCity_expanded_empty.png)

![Мой город: широкий экран, выбрано место Берег](docs/screenshots/MyCity_expanded.png)

Во время ручной проверки: в Compact нажатие «Кино» открыло три кинотеатра,
карточка «Премьер» открыла «О месте», «Назад» вернула к списку; Medium
показал rail и две колонки; Expanded выбрал «Берег», затем без перехода
обновил правую панель, а выбор категории «Парки» сменил список и вернул
подсказку в правой области.

### Модульные тесты MyCity

`MyCityViewModelTest` содержит 6 тестов: начальное состояние, смена
категории с очисткой места, выбор места и его категории, выбор по id из
словаря, очистка места с сохранением категории, инвариант каталога — по
3–5 мест в каждой из пяти категорий, всего 17. Все **6 из 6** пройдены.
Отчёт: [mycity-unit-tests.xml](docs/tests/mycity-unit-tests.xml).

## Сборка и проверка

Требования: JDK 17+, Android SDK API 37, build-tools 36.0.0. Каждый проект
автономен:

```powershell
# Cupcake: сборка приложения и UI-тестов, запуск на эмуляторе
cd Cupcake
.\gradlew.bat assembleDebug assembleDebugAndroidTest connectedDebugAndroidTest

# Reply: сборка и адаптивные UI-тесты
cd ..\Reply
.\gradlew.bat assembleDebug assembleDebugAndroidTest connectedDebugAndroidTest

# LunchTray
cd ..\LunchTray
.\gradlew.bat assembleDebug testDebugUnitTest

# MyCity
cd ..\MyCity
.\gradlew.bat assembleDebug testDebugUnitTest
```

Для ручной адаптивной проверки на эмуляторе можно менять плотность при
неизменном физическом размере 1080 × 1920:

```powershell
adb shell wm density 420   # 411 dp  → Compact
adb shell wm density 280   # 617 dp  → Medium
adb shell wm density 200   # 864 dp  → Expanded
adb shell wm density reset # вернуть исходную плотность
```

## Итоги

| Набор проверок | Результат |
|---|---:|
| Cupcake — инструментальные тесты навигации и экранов | 14 / 14 |
| Reply — инструментальные тесты адаптивности и восстановления состояния | 5 / 5 |
| MyCity — модульные тесты ViewModel и каталога | 6 / 6 |
| LunchTray — модульные тесты ViewModel и расчётов | 4 / 4 |
| **Всего автоматических тестов** | **29 / 29** |

Подробные условия, команды и ручные сценарии — в
[docs/TEST_REPORT.md](docs/TEST_REPORT.md). Всего в
`docs/screenshots` включено 19 скриншотов с эмулятора; исходные XML-отчёты
лежат в [docs/tests](docs/tests/). Происхождение кода, лицензии и
фотографии описаны в [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) и
[docs/PHOTO_CREDITS.md](docs/PHOTO_CREDITS.md).
