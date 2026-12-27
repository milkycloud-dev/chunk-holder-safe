> **Source-Available Engineering Portfolio (All Rights Reserved — View Only)**
>
> Author: **Sergi Marchenko** (`admin@milkydev.xyz`, `milkydev.xyz`, `milkycloud-dev`) | Rights Holder: **Inflexus.world / Sergi Marchenko**
>
> Public visibility on GitHub is strictly for technical portfolio review and public prior-art attribution and **is NOT a license**. Copying, compiling for deployment, running on third-party servers, commercial exploitation, redistribution, decompilation, or AI/LLM adaptation is strictly prohibited without prior written permission. See [`LICENSE-PROPRIETARY.md`](LICENSE-PROPRIETARY.md), [`NOTICE-PATCHES.md`](NOTICE-PATCHES.md), and the canonical legal registry & DMCA policy at **[https://inflexus.world/abuse](https://inflexus.world/abuse)** (`inflexus.mc@gmail.com`).
>
> *Historical releases:* Any permissions explicitly granted under prior open-licensed (MIT) releases remain bounded strictly to those historical releases and existing license notices are preserved intact.

<p align="center"><img src="assets/icon.png" width="128" height="128" alt="ChunkHolder Safe icon"></p>

<h1 align="center">ChunkHolder Safe</h1>

<p align="center">NeoForge 1.21.1 mixin mod that stops a missing ChunkHolder from crashing the server during chunk generation.</p>

<p align="center">
  <a href="https://github.com/milkycloud-dev/chunk-holder-safe/actions/workflows/build.yml"><img src="https://github.com/milkycloud-dev/chunk-holder-safe/actions/workflows/build.yml/badge.svg" alt="Build"></a>
  <a href="https://github.com/milkycloud-dev/chunk-holder-safe/releases/latest"><img src="https://img.shields.io/github/v/release/milkycloud-dev/chunk-holder-safe" alt="Release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-proprietary-lightgrey" alt="License: proprietary"></a>
</p>

<p align="center"><a href="#english">English</a> | <a href="#русский">Русский</a></p>

<a id="english"></a>

## English

### Overview

`ChunkMap.acquireGeneration` in vanilla 1.21.1 expects that every chunk it is asked to generate already has a `ChunkHolder`. If it does not, the method throws a `NullPointerException` on the server thread and the dedicated server stops.

In normal play this never happens. On a modded server it does: physics mods such as Sable keep their moving structures in "plot" chunks hundreds of thousands of blocks away, and on hybrid cores (Mohist, Youer) a request for such a chunk can reach generation before its holder is scheduled.

The mod adds a guard at the start of `acquireGeneration`:

1. If the holder exists, vanilla code runs as usual.
2. If it is missing, the mod schedules one at the generation ticket level, the same call vanilla uses for a new chunk, and hands it to the caller.
3. If even that fails, generation of this one chunk is skipped and `null` is returned instead of a crash.

Every intervention is logged as an error with the chunk coordinates, so the underlying problem stays visible.

### Requirements

- Minecraft 1.21.1
- NeoForge 21.1 or newer, or a NeoForge-based hybrid core
- Java 21

### Installation

Download `chunk-holder-safe-<version>.jar` from [Releases](https://github.com/milkycloud-dev/chunk-holder-safe/releases) and put it into the server's `mods/` folder. Clients do not need it. The log line on start is `ChunkHolderSafe 1.0.0: soft-guard on ChunkMap.acquireGeneration`.

There is no configuration.

### Releases

Every tag `v*` is built by GitHub Actions from this source and published in [Releases](../../releases). The build log of each release is public, so every jar can be traced to its commit.

### Source history

The original source of 1.0.0 was lost. The code here is reconstructed from the release jar and compared with it method by method, including string constants. The logic is unchanged; one log line lost a dash, and the jar now has a mod icon.

### Known limitations

- It treats the symptom. The mod that requested the far chunk still does so; the log lines show where.
- A skipped chunk returns `null` to the caller. Vanilla callers cope with that; a mod that does not may fail later with its own error instead of the vanilla crash.
- Built and tested for 1.21.1 only. Other versions have a different `ChunkMap`.

### License

Proprietary, all rights reserved. Official release binaries may be run unmodified on servers you operate. Copying, modifying or redistributing the code or the binaries requires written permission. Full terms: [LICENSE](LICENSE).

<a id="русский"></a>

## Русский

### Обзор

`ChunkMap.acquireGeneration` в ванильной 1.21.1 рассчитывает, что у каждого чанка, который просят сгенерировать, уже есть `ChunkHolder`. Если его нет, метод бросает `NullPointerException` на серверном потоке, и выделенный сервер падает.

В обычной игре такого не бывает. На модовом сервере бывает: физические моды вроде Sable держат движущиеся постройки в «плот»-чанках за сотни тысяч блоков от центра, и на гибридных ядрах (Mohist, Youer) запрос такого чанка может дойти до генерации раньше, чем для него заведён holder.

Мод ставит проверку в начало `acquireGeneration`:

1. Если holder есть, работает ванильный код.
2. Если его нет, мод заводит его на уровне тикета генерации тем же вызовом, которым ваниль заводит новый чанк, и отдаёт вызывающему.
3. Если не получилось и это, генерация одного этого чанка пропускается и возвращается `null` вместо краша.

Каждое вмешательство пишется в лог как ошибка с координатами чанка, так что исходная проблема не прячется.

### Требования

- Minecraft 1.21.1
- NeoForge 21.1 и новее или гибридное ядро на NeoForge
- Java 21

### Установка

Скачать `chunk-holder-safe-<версия>.jar` из [Releases](https://github.com/milkycloud-dev/chunk-holder-safe/releases) и положить в папку `mods/` сервера. Клиентам он не нужен. При запуске в логе появится `ChunkHolderSafe 1.0.0: soft-guard on ChunkMap.acquireGeneration`.

Настроек нет.

### Релизы

Каждый тег `v*` собирается из этих исходников в GitHub Actions и публикуется в [Releases](../../releases). Лог сборки каждого релиза открыт, так что любой jar можно сверить с его коммитом.

### История исходников

Исходники версии 1.0.0 были утеряны. Код здесь восстановлен по jar релиза и сверен с ним по каждому методу, включая строковые константы. Логика не изменилась; из одной строки лога убрано тире, и у jar появилась иконка мода.

### Известные ограничения

- Мод лечит симптом. Мод, который запросил дальний чанк, продолжит это делать, а строки лога покажут где.
- Пропущенный чанк возвращает вызывающему `null`. Ванильный код с этим справляется; мод, который не справится, упадёт позже уже со своей ошибкой вместо ванильного краша.
- Собран и проверен только под 1.21.1. В других версиях `ChunkMap` устроен иначе.

### Лицензия

Проприетарная, все права защищены. Официальные сборки из релизов можно запускать без изменений на своих серверах. Копировать, изменять и распространять код или сборки можно только с письменного разрешения. Полный текст: [LICENSE](LICENSE).
