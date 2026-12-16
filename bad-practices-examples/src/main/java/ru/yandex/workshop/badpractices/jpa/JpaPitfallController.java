package ru.yandex.workshop.badpractices.jpa;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.workshop.badpractices.jpa.JpaBulkUpdatePitfallService.PaymentState;
import ru.yandex.workshop.badpractices.jpa.JpaReadPitfallService.OrderDetails;
import ru.yandex.workshop.badpractices.jpa.JpaReadPitfallService.OrderSummary;

import java.util.List;

@RestController
@RequestMapping("/api/bad-practices/jpa")
public class JpaPitfallController {

    private final JpaReadPitfallService readService;
    private final JpaBulkUpdatePitfallService bulkUpdateService;

    public JpaPitfallController(JpaReadPitfallService readService, JpaBulkUpdatePitfallService bulkUpdateService) {
        this.readService = readService;
        this.bulkUpdateService = bulkUpdateService;
    }

    @GetMapping("/n-plus-one")
    public List<OrderDetails> nPlusOne() {
        return readService.loadOrdersAndThenItems();
    }

    @GetMapping("/n-plus-one/fetch-join")
    public List<OrderDetails> fetchJoin() {
        return readService.fetchOrdersAndItemsTogether();
    }

    @GetMapping("/find-all")
    public List<OrderSummary> findAll() {
        return readService.findUnpaidInMemory();
    }

    @GetMapping("/find-all/database-filter")
    public List<OrderSummary> databaseFilter() {
        return readService.findUnpaidInDatabase();
    }

    @GetMapping("/fetch-join-pagination")
    public List<OrderDetails> fetchJoinPagination() {
        return readService.paginateCollectionFetchJoin();
    }

    @GetMapping("/fetch-join-pagination/page-ids")
    public List<OrderDetails> paginateIds() {
        return readService.paginateIdsThenFetchItems();
    }

    @PostMapping("/bulk-update")
    public PaymentState bulkUpdate() {
        return bulkUpdateService.readWithoutRefreshing();
    }

    @PostMapping("/bulk-update/refresh")
    public PaymentState bulkUpdateAndRefresh() {
        return bulkUpdateService.refreshAfterUpdate();
    }
}
