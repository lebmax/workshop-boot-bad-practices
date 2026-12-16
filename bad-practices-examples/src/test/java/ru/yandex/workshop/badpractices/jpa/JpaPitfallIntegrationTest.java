package ru.yandex.workshop.badpractices.jpa;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.yandex.workshop.badpractices.jpa.JpaBulkUpdatePitfallService.PaymentState;
import ru.yandex.workshop.badpractices.jpa.JpaReadPitfallService.OrderDetails;
import ru.yandex.workshop.badpractices.jpa.JpaReadPitfallService.OrderSummary;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "spring.jpa.properties.hibernate.generate_statistics=true"
)
class JpaPitfallIntegrationTest {

    private static final String BASE_PATH = "/api/bad-practices/jpa";

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private Statistics statistics;

    @BeforeEach
    void resetStatistics() {
        statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
    }

    @Test
    void nPlusOneRunsOneSelectPerOrderWhileFetchJoinRunsOneSelect() {
        OrderDetails[] lazy = get("/n-plus-one", OrderDetails[].class);

        assertThat(lazy).extracting(OrderDetails::id).containsExactly(1L, 2L, 3L, 4L, 5L, 6L);
        assertThat(lazy[0].items()).containsExactly("Keyboard", "Mouse");
        assertThat(lazy[3].items()).isEmpty();
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(7);

        statistics.clear();
        OrderDetails[] joined = get("/n-plus-one/fetch-join", OrderDetails[].class);

        assertThat(joined).containsExactly(lazy);
        assertThat(statistics.getPrepareStatementCount()).isOne();
    }

    @Test
    void findAllLoadsEveryOrderBeforeFilteringAndLimitingInJava() {
        OrderSummary[] filteredInMemory = get("/find-all", OrderSummary[].class);

        assertThat(filteredInMemory).containsExactly(new OrderSummary(1L, false), new OrderSummary(3L, false));
        assertThat(loadedOrders()).isEqualTo(6);
        assertThat(statistics.getPrepareStatementCount()).isOne();

        statistics.clear();
        OrderSummary[] filteredInDatabase = get("/find-all/database-filter", OrderSummary[].class);

        assertThat(filteredInDatabase).containsExactly(filteredInMemory);
        assertThat(loadedOrders()).isEqualTo(2);
        assertThat(statistics.getPrepareStatementCount()).isOne();
    }

    @Test
    void collectionFetchJoinLoadsAllRowsBeforePagingUnlikePagingIdsFirst() {
        OrderDetails[] pagedInMemory = get("/fetch-join-pagination", OrderDetails[].class);

        assertThat(pagedInMemory).extracting(OrderDetails::id).containsExactly(3L, 4L);
        assertThat(pagedInMemory[0].items()).containsExactly("Cable", "Dock", "Adapter");
        assertThat(pagedInMemory[1].items()).isEmpty();
        assertThat(loadedOrders()).isEqualTo(6);
        assertThat(statistics.getPrepareStatementCount()).isOne();

        statistics.clear();
        OrderDetails[] pagedIdsFirst = get("/fetch-join-pagination/page-ids", OrderDetails[].class);

        assertThat(pagedIdsFirst).containsExactly(pagedInMemory);
        assertThat(loadedOrders()).isEqualTo(2);
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
    }

    @Test
    void bulkUpdateLeavesManagedEntityStaleUntilRefreshAndBothDemosRollBack() {
        assertThat(post("/bulk-update")).isEqualTo(new PaymentState(1L, false, true));
        assertThat(isSeedOrderPaid()).isFalse();

        assertThat(post("/bulk-update/refresh")).isEqualTo(new PaymentState(1L, true, true));
        assertThat(isSeedOrderPaid()).isFalse();
    }

    private long loadedOrders() {
        return statistics.getEntityStatistics(DemoOrder.class.getName()).getLoadCount();
    }

    private boolean isSeedOrderPaid() {
        return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
            "select paid from demo_orders where id = 1", Boolean.class
        ));
    }

    private <T> T get(String path, Class<T> type) {
        ResponseEntity<T> response = http.getForEntity(BASE_PATH + path, type);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody();
    }

    private PaymentState post(String path) {
        ResponseEntity<PaymentState> response = http.postForEntity(BASE_PATH + path, null, PaymentState.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody();
    }
}
