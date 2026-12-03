# Sample Task API

A Java Spring Boot CRUD API. Tasks are stored in memory and disappear when the
application stops.

## Run

Build the WAR with the Gradle wrapper:

```bash
./gradlew war
```

Deploy `build/libs/ROOT.war` to Tomcat 10.1 or newer. The API listens on
`http://localhost:8080`. Run the tests with `./gradlew test`.

## Run with Docker

```bash
docker build -t sample-task-api .
docker run --rm -p 8080:8080 sample-task-api
```

Tasks remain in memory and are lost when the container stops.

## Endpoints

| Method | Path | Description |
| --- | --- | --- |
| GET | `/tasks` | List tasks |
| GET | `/tasks/{id}` | Get a task |
| POST | `/tasks` | Create a task |
| PUT | `/tasks/{id}` | Replace a task |
| DELETE | `/tasks/{id}` | Delete a task |

Create a task:

```bash
curl -X POST http://localhost:8080/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Learn Spring Boot","completed":false}'
```

Both `title` (nonblank string) and `completed` (boolean) are required for
POST and PUT. A successful creation returns `201` with the task and a
`Location` header; deletion returns `204`. Unknown IDs return `404`.
