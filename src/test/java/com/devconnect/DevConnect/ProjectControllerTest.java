package com.devconnect.DevConnect;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.*;
import java.net.http.*;
import java.util.regex.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "spring.datasource.url=jdbc:h2:mem:api;DB_CLOSE_DELAY=-1")
class ProjectControllerTest {
    @LocalServerPort int port;
    HttpClient client = HttpClient.newHttpClient();

    String call(String method, String path, String body, int status) throws Exception {
        var builder =
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/v1/" + path))
                        .header("Content-Type", "application/json");
        var response =
                client.send(
                        builder.method(method, HttpRequest.BodyPublishers.ofString(body)).build(),
                        HttpResponse.BodyHandlers.ofString());
        assertEquals(status, response.statusCode(), response.body());
        return response.body();
    }

    long id(String json) {
        var matcher = Pattern.compile("\"id\":(\\d+)").matcher(json);
        assertTrue(matcher.find());
        return Long.parseLong(matcher.group(1));
    }

    @Test
    void completeApiWorkflow() throws Exception {
        String d =
                call(
                        "POST",
                        "developers",
                        "{\"name\":\"Alice\",\"email\":\"alice@example.com\",\"skills\":[\"Java\",\"Java\"]}",
                        201);
        long developer = id(d);
        assertTrue(d.contains("createdAt"));
        call("POST", "developers", "{\"email\":\"alice@example.com\"}", 409);
        call("GET", "developers/999999", "", 404);
        call("GET", "developers", "", 200);
        assertTrue(call("GET", "developers/search?skill=java", "", 200).contains("Alice"));
        assertEquals("[]", call("GET", "developers/search?skill=Rust", "", 200));
        call(
                "PUT",
                "developers/" + developer,
                "{\"name\":\"Alice"
                    + " Updated\",\"email\":\"alice@example.com\",\"city\":\"Delhi\",\"skills\":[\"Go\"]}",
                200);
        String patched =
                call(
                        "PATCH",
                        "developers/" + developer,
                        "{\"bio\":\"Developer\",\"city\":null}",
                        200);
        assertTrue(patched.contains("Delhi"));
        assertEquals(
                d.substring(d.indexOf("\"createdAt\"")),
                patched.substring(patched.indexOf("\"createdAt\"")));
        assertTrue(patched.contains("Alice Updated"));
        String project =
                call(
                        "POST",
                        "projects",
                        "{\"developerId\":"
                                + developer
                                + ",\"title\":\"App\",\"description\":\"Original\",\"techStack\":[\"Java\",\"Java\"]}",
                        201);
        long projectId = id(project);
        assertFalse(project.contains("email"));
        call("GET", "projects/" + projectId, "", 200);
        call("GET", "projects", "", 200);
        assertTrue(call("GET", "projects/search?skill=java", "", 200).contains("App"));
        assertEquals("[]", call("GET", "projects/search?skill=Rust", "", 200));
        call("GET", "projects/developer/" + developer, "", 200);
        call("GET", "projects/developer/999999", "", 404);
        assertTrue(
                call("PATCH", "projects/" + projectId, "{\"title\":\"Changed\"}", 200)
                        .contains("Original"));
        call(
                "PUT",
                "projects/" + projectId,
                "{\"developerId\":" + developer + ",\"title\":\"Replaced\",\"techStack\":[\"Go\"]}",
                200);
        call("POST", "projects", "{\"developerId\":999999}", 404);
        call("PATCH", "projects/999999", "{}", 404);
        call("DELETE", "projects/" + projectId, "", 204);
        call("GET", "projects/" + projectId, "", 404);
    }

    @Test
    void conflictAndContractCases() throws Exception {
        var json = new com.fasterxml.jackson.databind.ObjectMapper();
        String first =
                call(
                        "POST",
                        "developers",
                        "{\"id\":99999,\"createdAt\":\"2000-01-01T00:00:00\",\"email\":\"contract@example.com\",\"phoneNumber\":\"12345\"}",
                        201);
        long developer = id(first);
        assertNotEquals(99999L, developer);
        assertFalse(first.contains("2000-01-01"));
        assertEquals("[]", call("GET", "projects/developer/" + developer, "", 200));
        long second = id(call("POST", "developers", "{\"email\":\"second@example.com\"}", 201));
        call("PATCH", "developers/" + second, "{\"phoneNumber\":\"12345\"}", 409);
        call("PUT", "developers/" + second, "{\"email\":\"CONTRACT@example.com\"}", 409);
        assertEquals(
                "second@example.com",
                json.readTree(call("GET", "developers/" + second, "", 200)).get("email").asText());
        call("PUT", "developers/999999", "{\"email\":\"missing@example.com\"}", 404);
        call("PATCH", "developers/999999", "{}", 404);
        call("POST", "developers", "{}", 400);
        long project =
                id(
                        call(
                                "POST",
                                "projects",
                                "{\"developerId\":"
                                        + developer
                                        + ",\"title\":\"Contract\",\"description\":\"Keep\",\"techStack\":[\"Java\"]}",
                                201));
        var patched =
                json.readTree(
                        call(
                                "PATCH",
                                "projects/" + project,
                                "{\"title\":null,\"techStack\":[]}",
                                200));
        assertEquals("Contract", patched.get("title").asText());
        assertEquals("Keep", patched.get("description").asText());
        assertEquals(0, patched.get("techStack").size());
        call("PATCH", "projects/" + project, "{\"developerId\":999999}", 404);
        var replaced =
                json.readTree(
                        call(
                                "PUT",
                                "projects/" + project,
                                "{\"developerId\":" + second + ",\"title\":\"Replacement\"}",
                                200));
        assertTrue(replaced.get("description").isNull());
        assertEquals(second, replaced.get("developerId").asLong());
        assertEquals("[]", call("GET", "projects/developer/" + developer, "", 200));
        call("PUT", "projects/999999", "{\"developerId\":" + developer + "}", 404);
    }
}
