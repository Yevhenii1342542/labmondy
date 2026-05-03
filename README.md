# Integration Service

Projekt demonstruje obliczanie całek numerycznych metodami trapezów, prostokątów oraz Simpsona.
Aplikacja oferuje wersję sekwencyjną i wersje współbieżne, a także asynchroniczne REST API.

## Uruchomienie

1. Zbuduj projekt:

```bash
mvn clean package
```

2. Uruchom aplikację:

```bash
java -jar target/integration-service-0.1.0.jar
```

3. API jest dostępne pod `http://localhost:8090`.

## REST API

POST `/tasks`
- Request body:
  - `start`: początek przedziału
  - `end`: koniec przedziału
  - `steps`: liczba przedziałów
  - `method`: `TRAPEZOID`, `RECTANGLE`, `SIMPSON`
  - `mode`: `SEQUENTIAL`, `EXECUTOR`, `FORK_JOIN`, `BLOCKING_QUEUE`
  - `function`: `SIN`, `COS`, `X2`, `EXP`

- Response: `202 Accepted`
- Body: `taskId`, `status`

GET `/tasks/{id}`
- Response body:
  - `taskId`
  - `status`
  - `result`
  - `errorMessage`
  - `startedAt`
  - `finishedAt`

## GUI

Po uruchomieniu aplikacji możesz otworzyć prosty interfejs użytkownika pod:

```bash
http://localhost:8090/
```

Strona pozwala:
- utworzyć zadanie integracyjne
- sprawdzić status zadania po `taskId`

Jeśli chcesz, możesz też użyć Postmana, ale GUI działa bez dodatkowych narzędzi.

### Przykład wywołania

```bash
curl -X POST http://localhost:8080/tasks \
  -H 'Content-Type: application/json' \
  -d '{"start":0,"end":3.141592653589793,"steps":1000000,"method":"TRAPEZOID","mode":"EXECUTOR","function":"SIN"}'
```

```bash
curl http://localhost:8080/tasks/<taskId>
```

## Pomiar wydajności

W katalogu `src/main/java/pl/labmondy/benchmark` jest program uruchomieniowy, który wykonuje pomiary dla konfiguracji 1, 2, 4 i 8 wątków.
Uruchom go poleceniem:

```bash
mvn -q exec:java -Dexec.mainClass=pl.labmondy.benchmark.PerformanceBenchmark
```

Output zawiera kolumny: `mode,threads,iteration,timeMillis`.

## Docker

Aby zbudować obraz Docker:

```bash
docker build -t integration-service .
```

Aby uruchomić kontener:

```bash
docker run -p 8080:8080 integration-service
```
