# Architettura

```text
YouTube chat / Mock simulator
             │
             ▼
      AnswerProcessingService ──► SQLite (Flyway, WAL)
             │                         │
             ▼                         ▼
   GameEngineService (authority) ──► rankings/statistics
             │
             ▼
      STOMP /topic/game
             │
             ▼
 React overlay + admin (display-only countdown)
```

Il backend possiede fase, round, finestra temporale, risposta e punteggi. Il client calcola solo un'animazione locale a partire da `phaseStartedAt`, `phaseEndsAt` e dall'offset del tempo server. Gli eventi hanno `version` monotona; snapshot più vecchi vengono ignorati.

SQLite usa un solo writer Hikari, `busy_timeout`, foreign key e WAL. Gli identificatori messaggio e i vincoli `(round, player)` impediscono doppie assegnazioni. Le identità DEMO e YOUTUBE hanno sorgenti distinte e classifiche filtrate per sorgente.
