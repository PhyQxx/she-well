<div align="center">

<img src="she-well-ui/public/favicon.svg" width="72" alt="SheWell">

# SheWell

A thoughtful personal health companion for every stage of life.

<strong>English</strong> · <a href="README.zh-CN.md">简体中文</a>

<img src="docs/badges/java.svg" alt="Java 17"> <img src="docs/badges/spring-boot.svg" alt="Spring Boot 3.2.5"> <img src="docs/badges/vue.svg" alt="Vue 3"> <img src="docs/badges/uniapp.svg" alt="UniApp H5 | MP">

<a href="docs/FEATURES.md">Illustrated feature guide (中文)</a> · <a href="docs/SETUP.md">Setup & environment variables</a> · <a href="docs/UI_GUIDELINES.md">UI guidelines</a>

</div>

![Health workspace with isolated demo data](docs/screenshots/workspace.png)

## Overview

SheWell brings cycle and daily health tracking, conception and pregnancy journals, baby growth, habits, knowledge, community questions and an AI assistant into one platform. The Warm Apricot visual system unifies all three clients with original icons.

## Highlights

- Personal health workspace, cycle calendar, history and custom habits.
- Cycle trends, temperature and lifestyle logs, conception and pregnancy entry points.
- Health knowledge, community Q&A, reminders, achievements and profile settings.
- Operations dashboard, users, content, experts, community moderation, activities and AI configuration.

Cycle predictions, scores and AI content are informational only, not contraception or medical diagnosis. Some services are in demo mode. The admin API lacks independent role enforcement and should not be publicly exposed as-is.

## Screenshots and documentation

| Mobile H5 | Administration |
| --- | --- |
| ![Mobile home](docs/screenshots/mobile-index-index.png) | ![Operations dashboard](docs/screenshots/admin-dashboard.png) |

[40 actual runtime screenshots and usage instructions →](docs/FEATURES.md) (December 30, 2026; isolated demo fixtures, no real health data).

## Project structure and stack

| Directory | Technology | Local port |
| --- | --- | --- |
| [she-well-backend](she-well-backend/) | Java 17, Spring Boot 3.2.5, MyBatis-Plus / MySQL / Redis | 8097 |
| [she-well-ui](she-well-ui/) | Vue 3, Vite, Element Plus, Pinia, ECharts | 8091 |
| [she-well-mobile](she-well-mobile/) | UniApp, Vue 3, Pinia | H5 compiler assigned |
| [she-well-admin](she-well-admin/) | Vue 3, Vite, Element Plus, ECharts | 8013 |

## Run from source

1. Prepare MySQL, Redis and application-specific environment variables as described in [Setup](docs/SETUP.md); review generated SQL before applying it.
2. Run `mvn spring-boot:run` in the backend directory with JDK 17.
3. Run `npm install` and `npm run dev` separately in the PC and admin directories.
4. Configure HBuilderX or the UniApp CLI as documented in [Setup](docs/SETUP.md) and launch H5.

## License

No open-source license is declared in this repository. Individual dependencies have their own licenses. Redistribution rights are not implied.
