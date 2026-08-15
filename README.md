# Create: Wrenchable Blocks+ (English version)

A configurable mod that lets you control which blocks can be picked up with the **Create Wrench**.

## Features

* Add individual blocks by ID
* Add entire **Block Tags**
* Use `@namespace` to add **all blocks from a mod**
* Exclude specific blocks
* Invalid or missing blocks are safely ignored
* Simple JSON configuration
* Automatically updates the block list when Minecraft starts

## Configuration

The configuration file is: `config/create_wrenchable_blocks_plus.json`. If the file does not exist, it is automatically created when Minecraft starts. Example:

```json
{
  "values": [
    "minecraft:chest",
    "#minecraft:logs",
    "@sophisticatedstorage"
  ],
  "remove": [
    "minecraft:barrel"
  ]
}
```

The generated result is stored in the config folder: `config/.wrenchable_blocks_pack`

### Supported Syntax

| Syntax                  | Description                                       |
| ----------------------- | ------------------------------------------------- |
| `minecraft:chest`       | Adds a specific block                             |
| `#minecraft:logs`       | Adds all blocks from a Block Tag                  |
| `@sophisticatedstorage` | Adds all registered blocks from the specified mod |

### Using `@namespace`

The `@` syntax allows you to add all blocks from a specific mod without listing them individually. For example:

```json
{
  "values": [
    "@sophisticatedstorage"
  ]
}
```

The mod automatically finds all registered blocks with the `sophisticatedstorage` namespace. New blocks added by the mod will also be included after restarting Minecraft.

## Removing Blocks

You can exclude specific blocks using the `remove` section:

```json
{
  "values": [
    "@sophisticatedstorage"
  ],
  "remove": [
    "sophisticatedstorage:storage_controller"
  ]
}
```

This allows you to add all blocks from a mod while excluding specific ones.

---

# Create: Wrenchable Blocks+ (Русская версия)

Настраиваемый мод, который позволяет управлять блоками, подбираемыми с помощью **гаечного ключа Create**.

## Возможности

* Добавление отдельных блоков по ID
* Добавление целых **Block Tag**
* Использование `@namespace` для добавления **всех блоков определённого мода**
* Исключение отдельных блоков
* Некорректные и отсутствующие блоки безопасно игнорируются
* Простая JSON-конфигурация
* Список блоков автоматически обновляется при запуске Minecraft

## Конфигурация

Файл конфигурации: `config/create_wrenchable_blocks_plus.json`. Если файла нет, мод автоматически создаст его при запуске Minecraft. Пример:

```json
{
  "values": [
    "minecraft:chest",
    "#minecraft:logs",
    "@sophisticatedstorage"
  ],
  "remove": [
    "minecraft:barrel"
  ]
}
```

Итоговый результат создаётся в папке: `config/.wrenchable_blocks_pack`

### Поддерживаемый синтаксис

| Синтаксис               | Описание                                               |
| ----------------------- | ------------------------------------------------------ |
| `minecraft:chest`       | Добавляет конкретный блок                              |
| `#minecraft:logs`       | Добавляет все блоки из Block Tag                       |
| `@sophisticatedstorage` | Добавляет все зарегистрированные блоки указанного мода |

### Использование `@namespace`

Синтаксис `@` позволяет добавить все блоки определённого мода без необходимости перечислять их вручную. Например:

```json
{
  "values": [
    "@sophisticatedstorage"
  ]
}
```

Мод автоматически найдёт все зарегистрированные блоки с namespace `sophisticatedstorage`. Если в моде появятся новые блоки, они также будут добавлены после следующего запуска Minecraft.

## Исключение блоков

Конкретные блоки можно исключить через секцию `remove`:

```json
{
  "values": [
    "@sophisticatedstorage"
  ],
  "remove": [
    "sophisticatedstorage:storage_controller"
  ]
}
```

Это позволяет добавить все блоки мода, исключив ненужные.