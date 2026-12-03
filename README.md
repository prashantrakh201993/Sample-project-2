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

## GitHub Actions and Kubernetes

Pushes to `feature` and manual workflow runs test the app, publish a
commit-tagged image and `v1` to `prashantrakh20/sample-task`. Set the
`DOCKERHUB_TOKEN` repository secret to an access token for `prashantrakh20`
with permission to push to that repository.

The workflow does not deploy to Kubernetes. After a successful publish, deploy
manually, replacing `<commit-sha>` with the published commit SHA:

```bash
kubectl --context docker-desktop apply -f k8s.yaml
kubectl --context docker-desktop -n aditya set image deployment/sample-task sample-task=prashantrakh20/sample-task:<commit-sha>
kubectl --context docker-desktop -n aditya rollout status deployment/sample-task
```

The cluster must be able to pull the image; private repositories require
image-pull credentials. Each replica keeps its own separate in-memory task list.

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
