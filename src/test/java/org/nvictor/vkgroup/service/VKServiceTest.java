package org.nvictor.vkgroup.service;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

import java.io.IOException;

public class VKServiceTest {

    private MockWebServer server;
    private VKService vkService;

    @BeforeEach
    void setUp() throws IOException {
        // Поднимаем фейковый сервер для имитации VK API
        server = new MockWebServer();
        server.start();
        WebClient client = WebClient.builder().build();
        vkService = new VKService(client);

        // Override base URL and version via reflection (simple approach for test)
        // Здесь вместо реального VK API используем адрес мок-сервера
        TestUtils.setField(vkService, "vkApiBaseUrl", server.url("/method").toString().replaceAll("/$", ""));
        TestUtils.setField(vkService, "apiVersion", "5.199");
    }

    @AfterEach
    void tearDown() throws IOException {
        // Останавливаем мок-сервер
        server.shutdown();
    }

    @Test
    void isUserGroupMember_ok_true() {
        // VK вернул 1 — пользователь состоит в группе
        server.enqueue(new MockResponse().setBody("{\"response\":1}").addHeader("Content-Type", "application/json"));

        Boolean result = vkService.isUserGroupMember(1L, 1L, "token");
        org.junit.jupiter.api.Assertions.assertTrue(result);
    }

    @Test
    void isUserGroupMember_vkError_throws() {
        // VK вернул объект error — ожидаем исключение
        server.enqueue(new MockResponse().setBody("{\"error\":{\"error_code\":5,\"error_msg\":\"invalid\"}}")
                .addHeader("Content-Type", "application/json"));

        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> vkService.isUserGroupMember(1L, 1L, "bad"));
    }

    @Test
    void getUser_ok_parses() {
        // VK вернул массив response с пользователем — проверяем разбор
        server.enqueue(new MockResponse().setBody("{\"response\":[{\"first_name\":\"Ivan\",\"last_name\":\"Ivanov\"}]}")
                .addHeader("Content-Type", "application/json"));

        java.util.Map<String, Object> map = vkService.getUser(1L, "token");
        org.junit.jupiter.api.Assertions.assertEquals("Ivan", map.get("first_name"));
        org.junit.jupiter.api.Assertions.assertEquals("Ivanov", map.get("last_name"));
    }
}


