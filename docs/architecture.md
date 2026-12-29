# Аналитическая документация сервиса «Стар»

## 1. Общая архитектура системы

Сервис построен по многослойной архитектуре (Controller -> Service -> Repository) и изолирует чтение исторических транзакций от хранения и модификации бизнес-правил:

```mermaid
flowchart TB
    RestClient[REST-клиент / Фронтенд банка]
    TgUser[Пользователь Telegram]

    subgraph App[Spring Boot Application: star]
        RecCtrl[RecommendationController]
        RuleCtrl[DynamicRuleController]
        MgmtCtrl[ManagementController]
        TgBot[RecommendationTelegramBot]

        RecSvc[RecommendationService]
        RuleSvc[DynamicRuleService]

        StaticRules[Статические правила:\nInvest500, TopSaving, SimpleCredit]
        RecRepo[RecommendationsRepository\n+ Caffeine Cache]
        UsersRepo[UsersRepository]
        RuleRepo[DynamicRuleRepository]
        StatsRepo[RuleStatsRepository]
    end

    H2[(H2 Database\ntransaction.mv.db\nREAD_ONLY)]
    PG[(PostgreSQL\nБаза правил и статистики\n+ Liquibase)]

    RestClient -->|HTTP REST| RecCtrl
    RestClient -->|HTTP REST| RuleCtrl
    RestClient -->|HTTP REST| MgmtCtrl
    TgUser <-->|Telegram Bot API| TgBot

    RecCtrl --> RecSvc
    TgBot --> UsersRepo
    TgBot --> RecSvc
    RuleCtrl --> RuleSvc
    MgmtCtrl --> RecRepo

    RecSvc --> StaticRules
    RecSvc --> RuleRepo
    RecSvc --> RecRepo
    RecSvc --> StatsRepo
    StaticRules --> RecRepo
    RuleSvc --> RuleRepo
    RuleSvc --> StatsRepo

    RecRepo -->|JDBC| H2
    UsersRepo -->|JDBC| H2
    RuleRepo -->|Spring Data JPA| PG
    StatsRepo -->|Spring Data JPA| PG
```

---

## 2. Бизнес-логика формирования рекомендаций

Итоговая подборка для клиента `user_id` формируется объединением двух независимых источников правил:

1. **Статические правила (вшиты в код через интерфейс `RecommendationRuleSet`):**
    * **Invest 500** — клиент использует дебетовый продукт, не использует инвестиционные продукты, сумма пополнений накопительных счетов превышает 1 000 ₽.
    * **Top Saving** — клиент использует дебетовый продукт, сумма пополнений по дебетовым или накопительным продуктам не менее 50 000 ₽, пополнения по дебетовым картам превышают траты.
    * **Простой кредит** — клиент не пользуется кредитными продуктами, траты по дебетовым картам превышают пополнения, общая сумма трат по дебетовым картам более 100 000 ₽.

2. **Динамические правила (хранятся в PostgreSQL):**
   Каждое правило содержит описание продукта и набор атомарных условий (`RuleQuery`), объединённых логическим «И» (`allMatch`). Поддерживаются 4 типа предикатов и флаг инверсии `negate`:
    * `USER_OF` (`[productType]`) — наличие хотя бы одной транзакции по продукту указанного типа.
    * `ACTIVE_USER_OF` (`[productType]`) — наличие не менее 5 транзакций по продукту указанного типа.
    * `TRANSACTION_SUM_COMPARE` (`[productType, txType, operator, threshold]`) — сравнение суммы транзакций с порогом (`>`, `<`, `=`, `>=`, `<=`).
    * `TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW` (`[productType, operator]`) — сравнение суммы пополнений (`DEPOSIT`) и списаний (`WITHDRAW`) по продукту.

---

## 3. Модель данных PostgreSQL (ER-диаграмма)

Схема базы данных управляется скриптами миграций Liquibase (`001-create-rules-tables.sql`, `002-create-rule-stats.sql`):

```mermaid
erDiagram
    DYNAMIC_RULE ||--o{ RULE_QUERY : "содержит условия (1:N)"
    RULE_QUERY ||--o{ RULE_QUERY_ARGUMENTS : "хранит аргументы (1:N)"
    DYNAMIC_RULE ||--|| RULE_STATS : "имеет счётчик (1:1 CASCADE)"

    DYNAMIC_RULE {
        UUID id PK
        VARCHAR product_name
        UUID product_id
        TEXT product_text
    }

    RULE_QUERY {
        UUID id PK
        UUID dynamic_rule_id FK
        VARCHAR query
        BOOLEAN negate
    }

    RULE_QUERY_ARGUMENTS {
        UUID rule_query_id FK
        VARCHAR arguments
        INT arg_order
    }

    RULE_STATS {
        UUID rule_id PK, FK
        BIGINT count
    }
```

---

## 4. Диаграммы последовательности (Sequence Diagrams)

### 4.1. Запрос рекомендаций по REST с использованием кеша Caffeine

```mermaid
sequenceDiagram
    actor Client as REST-клиент
    participant Ctrl as RecommendationController
    participant Svc as RecommendationService
    participant Repo as RecommendationsRepository
    participant Cache as Caffeine Cache
    participant H2 as H2 (Транзакции)
    participant PG as PostgreSQL (Правила/Статистика)

    Client->>Ctrl: GET /recommendation/{user_id}
    Ctrl->>Svc: getRecommendations(userId)

    loop Статические правила (3 шт.)
        Svc->>Repo: sumByUserAndTypes / hasProductTransactions
        Repo->>Cache: get(key)
        alt Cache Miss
            Cache->>H2: SELECT ... FROM TRANSACTIONS JOIN PRODUCTS
            H2-->>Cache: Результат агрегации
        end
        Cache-->>Repo: Значение
        Repo-->>Svc: Значение
    end

    Svc->>PG: findAll() (Динамические правила)
    PG-->>Svc: Список DynamicRule

    loop Каждое динамическое правило
        Svc->>Repo: Проверка условий RuleQuery (через Caffeine / H2)
        alt Все условия выполнены
            Svc->>PG: UPDATE rule_stats SET count = count + 1
        end
    end

    Svc-->>Ctrl: ApiResult(userId, recommendations)
    Ctrl-->>Client: 200 OK (JSON)
```

### 4.2. Запрос рекомендаций через Telegram-бота

```mermaid
sequenceDiagram
    actor User as Пользователь Telegram
    participant Bot as RecommendationTelegramBot
    participant UsersRepo as UsersRepository
    participant H2 as H2 (USERS)
    participant Svc as RecommendationService

    User->>Bot: /recommend sheron.berge
    Bot->>UsersRepo: findUniqueUserByUsername("sheron.berge")
    UsersRepo->>H2: SELECT ID, FIRST_NAME, LAST_NAME FROM USERS WHERE USERNAME = ?
    H2-->>UsersRepo: Список записей

    alt Найдено 0 или >1 пользователей
        UsersRepo-->>Bot: Optional.empty()
        Bot-->>User: "Пользователь не найден"
    else Найден ровно 1 пользователь
        UsersRepo-->>Bot: UserInfo(id, firstName, lastName)
        Bot->>Svc: getRecommendations(userId)
        Svc-->>Bot: Список рекомендованных продуктов
        Bot-->>User: "Здравствуйте <Имя Фамилия>\nНовые продукты для вас: ..."
    end
```
