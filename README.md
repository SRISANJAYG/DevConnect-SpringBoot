# DevConnect — Group B

Completed by [SRISANJAYG](https://github.com/SRISANJAYG).
Starter code provided by [ayushsharmasst](https://github.com/ayushsharmasst/DevConnectGroupB).

Developer and Project REST APIs using Spring Boot, Java 17+, Spring Data JPA and a file-backed H2
database.

## Run
Set JAVA_HOME to an installed JDK (17 or 21 recommended). Run `./mvnw.cmd spring-boot:run` on Windows or `./mvnw spring-boot:run` on Unix. API defaults to http://localhost:8080. Run tests with `./mvnw.cmd test`.

H2 stores data in `data/devconnect`; restarting retains records. Override DB_URL, DB_USER and
DB_PASSWORD through environment variables. PORT overrides 8080. Database files and environment files
are ignored by Git. No external database installation is needed.

## Endpoints
Both `/api/v1/developers` and `/api/v1/projects` support POST, GET (list), GET `/{id}`, PUT `/{id}`, PATCH `/{id}`, and GET `/search?skill=Java`. Projects also support GET `/developer/{developerId}` and DELETE `/{id}`.

POST returns 201; reads/updates return 200; delete returns 204; missing records or related
developers return 404; duplicate developer email (case insensitive) or non-null phone returns 409.
Email is required (400). Search matches a complete skill case insensitively and returns distinct
records; no matches returns []. Unknown developer lookup returns 404; a known developer without
projects returns [].

## DTO fields
Developer request: name, email, phoneNumber, bio, city, skills (string array), linkedInURL, githubInURL, yearsOfExperience (number). Project request: developerId, title, description, repoUrl, liveUrl, techStack (string array). Responses add id and createdAt; projects also add updatedAt. Relationships are represented by developerId only.

Create and PUT share the same editable-field contract. PUT replaces all editable fields: missing
optional scalars become null, missing collections become empty. PATCH has a separate DTO: omitted
and explicit null values both preserve existing values; empty strings and empty arrays explicitly
replace values. IDs and timestamps are server controlled. PUT and PATCH preserve creation timestamps
and IDs. Projects require an existing developer. No project uniqueness rule existed in the starter.

## API request checklist
The automated HTTP integration workflow in ProjectControllerTest checks creation, retrieval, lists, PUT, PATCH preservation, matching/nonmatching skill searches, project relationship lookup, unknown IDs, duplicate email, missing related developer, bounded response JSON, and deletion. Run `mvnw.cmd test` to execute it. PersistenceRestartTest closes and reopens the application against a file database and checks saved records.

Example developer POST: `{"name":"Alice","email":"alice@example.com","skills":["Java"]}`. Example
project POST after obtaining the developer ID:
`{"developerId":1,"title":"DevConnect","techStack":["Java"]}`.

Work is prepared locally. No submission form has been sent.
