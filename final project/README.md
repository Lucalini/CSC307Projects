# PlanIT Poker (Mimic) — Final Project

This directory contains the refined/expanded version of the `assignment5` PlanIT Poker distributed system.

## What it is

- **Client UI**: Java Swing (Login → Lobby → Game)
- **Transport**: MQTT topics (`planitpoker/global`, `planitpoker/room/<roomId>`)
- **Core flow**: Create room, join room, start vote, submit estimates, reveal cards

## How to run

### 1) Start an MQTT broker

Default broker URL is `tcp://localhost:1883`.

If you use a different broker, set either:
- Environment variable: `PLANITPOKER_BROKER_URL`
- JVM property: `-Dplanitpoker.brokerUrl=tcp://host:1883`

### 2) Build

```bash
cd "final project"
mvn package
```

### 3) Run

```bash
cd "final project"
mvn exec:java -Dexec.mainClass=planitpoker.Main
```

## Deliverables

- **Class UML diagram**: `UML_ClassDiagram.md`
- **User stories (INVEST) + estimation points**: `UserStories.md`


