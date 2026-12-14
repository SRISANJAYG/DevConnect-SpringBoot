package com.devconnect.DevConnect;

import static org.junit.jupiter.api.Assertions.*;

import com.devconnect.DevConnect.dto.*;
import com.devconnect.DevConnect.service.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;

import java.nio.file.Path;
import java.util.List;

class PersistenceRestartTest {
    @TempDir Path directory;

    @Test
    void recordsSurviveRestart() {
        String url =
                "jdbc:h2:file:"
                        + directory
                                .resolve("restart")
                                .toAbsolutePath()
                                .toString()
                                .replace('\\', '/');
        String[] args = {"--spring.datasource.url=" + url, "--server.port=0"};
        Long developerId;
        Long projectId;
        try (var context = new SpringApplicationBuilder(DevConnectApplication.class).run(args)) {
            var d =
                    context.getBean(DeveloperService.class)
                            .create(
                                    new DeveloperRequest(
                                            "Restart",
                                            "restart@example.com",
                                            null,
                                            null,
                                            null,
                                            List.of("Java"),
                                            null,
                                            null,
                                            null));
            developerId = d.id();
            projectId =
                    context.getBean(ProjectService.class)
                            .create(
                                    new ProjectRequest(
                                            developerId,
                                            "Persistent",
                                            null,
                                            null,
                                            null,
                                            List.of("Java")))
                            .id();
        }
        try (var context = new SpringApplicationBuilder(DevConnectApplication.class).run(args)) {
            assertEquals(
                    "Restart", context.getBean(DeveloperService.class).get(developerId).name());
            assertEquals(
                    developerId,
                    context.getBean(ProjectService.class).get(projectId).developerId());
            assertEquals(1, context.getBean(ProjectService.class).byDeveloper(developerId).size());
        }
    }
}
