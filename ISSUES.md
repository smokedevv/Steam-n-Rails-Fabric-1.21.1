# Відкриті звернення Railway

Знімок [відкритих звернень](https://github.com/Layers-of-Railways/Railway/issues?q=is%3Aissue+is%3Aopen) за 19 грудня 2026 року. Усі 47 звернень наведено без pull requests. Перевірка запуску не підтверджує окремі ігрові сценарії. Назви звернень збережено мовою авторів.

## Реалізовані зміни, які слід перевірити в грі · 16

- [#526 Goggles duplication glitch with Carryon](https://github.com/Layers-of-Railways/Railway/issues/526) — Повернення окулярів виконує сервер після перевірки стану сутності. Перевірити підняття та встановлення через Carry On.
- [#545 Nixie tubes connected to a train signal via display link flash when the server is lagging](https://github.com/Layers-of-Railways/Railway/issues/545) — Сервер відраховує тривалість сигналу Nixie та надсилає скидання. Перевірити низький TPS і від’єднання Display Link.
- [#547 Head top layer of skin clips through conductor's cap](https://github.com/Layers-of-Railways/Railway/issues/547) — Змінено посадку кашкета. Перевірити другий шар скіна на стандартній і тонкій моделі гравця.
- [#552 Trains do not power Redstone Link frequencies through schedules while unloaded](https://github.com/Layers-of-Railways/Railway/issues/552) — Вимір і позиція передавача визначаються через граф колій. Перевірено збереження потужності й частоти з нулем, одним і двома предметами. Перевірити реакцію другого потяга без примусового завантаження чанків у Незері та згасання через 8 тактів.
- [#573 handcar only for standard track](https://github.com/Layers-of-Railways/Railway/issues/573) — Додано встановлення дрезини на прямих і кривих вузької та широкої колії. Перевірити рух і положення коліс.
- [#754 [Suggestion] Align Clear Remote Lens Behavior with Create](https://github.com/Layers-of-Railways/Railway/issues/754) — Додано рецепт скидання прив’язки Remote Lens. Рецепт приймає одну прив’язану лінзу та зберігає назву й сторонні компоненти. Перевірено автоматично.
- [#389 Strongly suggest that extend the distance limit of Train Coupler](https://github.com/Layers-of-Railways/Railway/issues/389) — Додано misc.maxCouplerSpacing у межах 15–64. Типове значення 32. Перевірити зміну 5 → 32 → 29 і збереження.
- [#403 Use tag for Conductor-usable blocks](https://github.com/Layers-of-Railways/Railway/issues/403) — Додано тег railways:conductor_usable із кнопками, важелем та обома стрілками. Перевірити додавання й вилучення блоків пакетом даних.
- [#412 The speeds of different gause tracks can be set separately in the config](https://github.com/Layers-of-Railways/Railway/issues/412) — Додано серверні множники швидкості для стандартної, вузької й широкої колії. Перевірити обидва напрями руху та повороти.
- [#431 Idea: Config option to multiply solid fuel consumption of trains](https://github.com/Layers-of-Railways/Railway/issues/431) — Додано realism.solidFuelConsumptionMultiplier. Перевірити тривалість горіння предметів із різними коефіцієнтами.
- [#364 Alternative recipe for the Phantom Rail](https://github.com/Layers-of-Railways/Railway/issues/364) — Додано наповнення рейки Create 100 мілівідрами зілля невидимості. Початковий рецепт збережено.
- [#440 Support liquid fuel from other mods in trains](https://github.com/Layers-of-Railways/Railway/issues/440) — Підтримуються ідентифікатори й теги сторонніх рідин через пакети даних. Виправлено перевірку невідомих рідин і забороненого пального.
- [#479 [Suggestion] Change train acceleration/top speed using liquid fuel types.](https://github.com/Layers-of-Railways/Railway/issues/479) — Додано множники швидкості й прискорення для рідкого палива. Перевірити зміну палива й відновлення після збереження.
- [#402 Support for `playsound` with conductors](https://github.com/Layers-of-Railways/Railway/issues/402) — Для /playsound відстань і мінімальна гучність обчислюються від камери провідника. Перевірити повернення звуку до гравця після виходу.
- [#259 Prevent Players from disassembling or rescheduling trains they don't own](https://github.com/Layers-of-Railways/Railway/issues/259) — Серверний параметр `misc.protectOwnedTrains` обмежує керування, редагування, розбирання та зміну розкладу. Перевірити двома гравцями й оператором.
- [#387 Option to toggle model alignment for hanging monorail cars](https://github.com/Layers-of-Railways/Railway/issues/387) — Клієнтський параметр `levelHangingMonorailCars` вирівнює підвісні вагони з одним візком. Перевірити підйом і спуск.

## Локалізація · 2

- [#463 "split off from:" in all languages](https://github.com/Layers-of-Railways/Railway/issues/463) — Додано переклад назви після розчеплення в усіх наявних локалях. Перевірити повторне розчеплення та збереження.
- [#551 Full translation into Russian (version 1.18.2, Create: Steam 'n' Rails - v.1.4.8)](https://github.com/Layers-of-Railways/Railway/issues/551) — Актуальні ключі з наданого перекладу вже були в ресурсах. Додано 25 відсутніх ключів і заповнено порожній рядок. Перевірено наявність усіх ключів en_us у ru_ru.

## Сумісність і продуктивність · 3

- [#360 Conductor caps not rendering](https://github.com/Layers-of-Railways/Railway/issues/360) — Перевірити вигляд гравця у Prominence від третьої особи й у вікні інвентарю.
- [#719 Newest version crashes with pantographs and wires newest version](https://github.com/Layers-of-Railways/Railway/issues/719) — Перевірити із сумісною версією Pantographs and Wires. Вихідний журнал wPqokNo недоступний.
- [#768 Flywheel instancing causes severe FPS drop with Create rails - indirect restores smooth](https://github.com/Layers-of-Railways/Railway/issues/768) — Зменшено кількість тимчасових об’єктів під час рендерингу колій. Порівняти час кадру на одній ділянці з великою кількістю колій для instancing та indirect.

## Версії й завантажувачі · 3

- [#774 Declare ordering = "AFTER" for Create: constructing in parallel with Create loses a random Create item](https://github.com/Layers-of-Railways/Railway/issues/774) — Fabric чекає завершення реєстрації Create незалежно від порядку викликів. Запит про NeoForge залишається відкритим.
- [#758 Please add Support for 1.21.1](https://github.com/Layers-of-Railways/Railway/issues/758) — Порт Fabric 1.21.1. Сумісність із завантажувачем збірки All the Mods 10 не перевірялася.
- [#701 1.21.1](https://github.com/Layers-of-Railways/Railway/issues/701) — Потрібен окремий порт NeoForge для All the Mods 10.

## Уже доступно в Create · 1

- [#458 Feelings inside the train](https://github.com/Layers-of-Railways/Railway/issues/458) — У Create доступний параметр `rotateWhenSeated`. Перевірити поворот камери пасажира на кривій.

## Пропозиції без реалізації · 22

- [#737 Wide gauge bogies](https://github.com/Layers-of-Railways/Railway/issues/737)
- [#541 [feature request] electric-powered trains](https://github.com/Layers-of-Railways/Railway/issues/541)
- [#485 Mechanical Bearings on Monorails](https://github.com/Layers-of-Railways/Railway/issues/485)
- [#462 “fake” bogeys](https://github.com/Layers-of-Railways/Railway/issues/462)
- [#455 add a hook to connect different trains](https://github.com/Layers-of-Railways/Railway/issues/455)
- [#438 [Suggestion] New movable/contraption Track type](https://github.com/Layers-of-Railways/Railway/issues/438)
- [#436 Feature: 'Double Bogey'](https://github.com/Layers-of-Railways/Railway/issues/436)
- [#435 Add more bogeys to wide gauge tracks](https://github.com/Layers-of-Railways/Railway/issues/435)
- [#405 New schedule type](https://github.com/Layers-of-Railways/Railway/issues/405)
- [#401 Electric sounds](https://github.com/Layers-of-Railways/Railway/issues/401)
- [#390 Suggestion: adding a train informant block](https://github.com/Layers-of-Railways/Railway/issues/390)
- [#385 New Locomotive Bogeys](https://github.com/Layers-of-Railways/Railway/issues/385)
- [#342 Vent Block as Casing](https://github.com/Layers-of-Railways/Railway/issues/342)
- [#324 Other types of train sounds](https://github.com/Layers-of-Railways/Railway/issues/324)
- [#308 Speed Limit Block](https://github.com/Layers-of-Railways/Railway/issues/308)
- [#298 Conductors Hat Easter Egg Compatible](https://github.com/Layers-of-Railways/Railway/issues/298)
- [#283 Display Boards showing next stop](https://github.com/Layers-of-Railways/Railway/issues/283)
- [#269 crossing signal](https://github.com/Layers-of-Railways/Railway/issues/269)
- [#250 (not only) Train Announcement Block](https://github.com/Layers-of-Railways/Railway/issues/250)
- [#249 Concept for powering trains](https://github.com/Layers-of-Railways/Railway/issues/249)
- [#237 Stop at next station schedule item.](https://github.com/Layers-of-Railways/Railway/issues/237)
- [#205 [Suggestion] Double Track Item](https://github.com/Layers-of-Railways/Railway/issues/205)
