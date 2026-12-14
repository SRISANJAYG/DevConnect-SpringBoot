# DevConnect Spring Boot — Group B

**Author:** [SRISANJAYG](https://github.com/SRISANJAYG)

Developer and Project REST APIs built with Spring Boot, Java 17+, Spring Data JPA, and a persistent H2 database.

## Setup and run

Set `JAVA_HOME` to an installed JDK (17 or 21 recommended).

```powershell
# Windows
.\mvnw.cmd spring-boot:run

# Run all tests
.\mvnw.cmd test
```

On Linux or macOS, use `./mvnw` instead of `.\mvnw.cmd`.
The application runs at `http://localhost:8080`.

H2 stores records in `data/devconnect`, so data survives application restarts.
No external database installation is required. Configure `DB_URL`, `DB_USER`,
`DB_PASSWORD`, and `PORT` through environment variables when needed.
Database files and environment files are excluded from Git.

## Endpoints

| Method | Route | Operation |
| --- | --- | --- |
| POST | `/api/v1/developers` | Create developer |
| GET | `/api/v1/developers` | List developers |
| GET | `/api/v1/developers/{id}` | Retrieve developer |
| PUT | `/api/v1/developers/{id}` | Replace editable fields |
| PATCH | `/api/v1/developers/{id}` | Update selected fields |
| GET | `/api/v1/developers/search?skill=Java` | Search by skill |
| POST | `/api/v1/projects` | Create project |
| GET | `/api/v1/projects` | List projects |
| GET | `/api/v1/projects/{id}` | Retrieve project |
| PUT | `/api/v1/projects/{id}` | Replace editable fields |
| PATCH | `/api/v1/projects/{id}` | Update selected fields |
| GET | `/api/v1/projects/search?skill=Java` | Search by technology |
| GET | `/api/v1/projects/developer/{developerId}` | List a developer's projects |
| DELETE | `/api/v1/projects/{id}` | Delete project |

Creation returns `201`; reads and updates return `200`; deletion returns `204`.
Missing records or related developers return `404`. Duplicate developer email
(case insensitive) or non-null phone number returns `409`. Missing or blank email
returns `400`. Skill searches match a complete skill case insensitively and return
distinct records. Searches without matches return `[]`.

## Request and response fields

| Module | Editable request fields |
| --- | --- |
| Developer | `name`, `email`, `phoneNumber`, `bio`, `city`, `skills`, `linkedInURL`, `githubInURL`, `yearsOfExperience` |
| Project | `developerId`, `title`, `description`, `repoUrl`, `liveUrl`, `techStack` |

`skills` and `techStack` are arrays of strings. `yearsOfExperience` is a number.
Responses include `id` and `createdAt`; project responses also include `updatedAt`.
Project relationships are represented by `developerId`, avoiding recursive entity graphs.
IDs and timestamps are controlled by the server.

Create and PUT share the same editable-field contract. PUT replaces all editable
fields: omitted optional scalars become null and omitted collections become empty.
PATCH uses a separate DTO: omitted and explicit-null fields preserve existing values;
empty strings and arrays replace existing values. Both update methods preserve the
record ID and creation timestamp. Projects require an existing developer.

## Example requests

Create a developer:

```json
{
  "name": "Alice",
  "email": "alice@example.com",
  "skills": ["Java"]
}
```

Create a project using the returned developer ID:

```json
{
  "developerId": 1,
  "title": "DevConnect",
  "techStack": ["Java"]
}
```

## Verification checklist

Run `./mvnw.cmd test` on Windows or `./mvnw test` on Linux/macOS.
The last verification passed all **4 tests**, with no failures or errors.

- Application startup and JPA repository configuration.
- HTTP creation, retrieval, lists, PUT, PATCH, and project deletion.
- PATCH preservation, explicit nulls, empty collections, and PUT replacement behavior.
- Matching and nonmatching skill searches and projects by developer ID.
- Unknown records, missing related developers, duplicate email and phone conflicts.
- Failed updates leave persisted records unchanged.
- Server-controlled IDs and creation timestamps, and bounded response JSON.
- File database persistence after closing and restarting the application.

The implementation and request checklist are included in this repository.
