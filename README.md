# Dashboard Android (Kotlin)

Порт ключевых модулей [DashBoard_New](https://github.com/ShadoVolf/DashBoard_New) (ветка `Spc_Select_Test`) на Android.

## Что включено

| Модуль | Описание |
|--------|----------|
| **Архив** | Поиск по МСК / спецификации / дате, таблица `psidata` |
| **Протоколы** | Список и поиск протоколов |
| **Температурные измерения** | Просмотр партий и данных замеров (**без** управления приборами) |
| **Спецификации** | Список спецификаций по типу резонатора |
| **Температурные профили** | Профили / интервалы + журнал |
| **Авторизация** | Логин/пароль и штрихкод из таблицы `пользователи` |

## Что убрано

- Все модули живого измерения и приборов: `Pribory`, serial/VISA, `Make_Measure`, управление стендами и т.п.
- Desktop DearPyGui UI.

## Архитектура (multi-module)

```
:app
:core:common      — DbConfig, Session, AppResult
:core:database    — SqlExecutor (прямые SQL + JDBC MySQL), репозитории
:core:ui          — Compose theme, DataTable
:feature:auth
:feature:archive
:feature:protocol
:feature:temperature
:feature:specification
:feature:tempprofile
```

SQL-запросы **прямые** (строки), как в оригинале. ORM для бизнес-таблиц не используется.

## Подключение к БД

По умолчанию (из `Options.py`):

- Host: `MES1`
- Port: `3306`
- Database: `coordinator`
- User / password — как в desktop-версии

Доступ с устройства — **через VPN** корпоративной сети.

Строка подключения и параметры можно будет менять на экране настроек (расширение).

## Сборка

1. Открыть проект в **Android Studio** (Ladybug / 2024.2+ или новее).
2. Sync Gradle (нужен JDK 17).
3. Подключить VPN к сети с доступом к `MES1`.
4. Run на устройстве / эмуляторе (minSdk 26).

```bash
./gradlew :app:assembleDebug
```

## Иконка

Положите `ic_launcher` в `app/src/main/res/mipmap-*` или используйте Asset Studio в Android Studio (сейчас в манифесте указан стандартный путь).

## Дальнейшее развитие

- Экран настроек БД (host/port/user/password)
- Детальный просмотр строки архива / протокола
- Экспорт CSV
- Графики (Vico / MPAndroidChart)
- Доработка имён таблиц под реальную схему, если отличаются

## Лицензия / авторство

Порт для внутреннего использования Morion. Исходная логика — DashBoard_New / ShadoVolf.
