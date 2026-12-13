package com.rbdip.bookstore.order;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "spring.flyway.target=4")
class OrderMigrationLoadTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private DataSource dataSource;

    @Test
    void createsAndListsOrdersAcrossContract() throws Exception {
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.update("insert into customers(full_name) values (?)", "Old Client");
        assertThat(jdbc.queryForObject("select last_name from customers", String.class)).isEqualTo("Client");

        var product = http.postForEntity("/products", Map.of("name", "Book", "price", 10), JsonNode.class);
        long id = product.getBody().required("id").asLong();
        var request = new CreateOrderRequest("New Client", "Address", null, null, null,
                List.of(new CreateOrderRequest.Item(id, 1)));
        var started = new CountDownLatch(1);
        var running = new AtomicBoolean(true);
        var executor = Executors.newSingleThreadExecutor();
        var traffic = executor.submit(() -> {
            while (running.get()) {
                exerciseApi(request);
                started.countDown();
            }
        });
        try {
            assertThat(started.await(20, TimeUnit.SECONDS)).isTrue();
            assertThat(jdbc.queryForList("select full_name from customers", String.class)).contains("New Client");
            Flyway.configure().dataSource(dataSource).load().migrate();
        } finally {
            running.set(false);
            executor.shutdown();
            traffic.get(20, TimeUnit.SECONDS);
        }
        exerciseApi(request);
    }

    private void exerciseApi(CreateOrderRequest request) {
        var created = http.postForEntity("/orders", request, JsonNode.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        var listed = http.getForEntity("/orders", JsonNode.class);
        assertThat(listed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listed.getBody()).anySatisfy(order -> {
            assertThat(order.required("id")).isEqualTo(created.getBody().required("id"));
            assertThat(order.required("customerFullName").asText()).isEqualTo("New Client");
        });
    }
}
