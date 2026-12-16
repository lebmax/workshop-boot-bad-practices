package ru.yandex.workshop.badpractices.jpa;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class JpaReadPitfallService {

    private static final int PAGE_SIZE = 2;
    private static final Pageable SECOND_PAGE = PageRequest.of(1, PAGE_SIZE);

    private final DemoOrderRepository orders;

    public JpaReadPitfallService(DemoOrderRepository orders) {
        this.orders = orders;
    }

    public List<OrderDetails> loadOrdersAndThenItems() {
        return orders.findAll(Sort.by("id")).stream()
            .map(OrderDetails::from)
            .toList();
    }

    public List<OrderDetails> fetchOrdersAndItemsTogether() {
        return orders.findAllWithItems().stream()
            .map(OrderDetails::from)
            .toList();
    }

    public List<OrderSummary> findUnpaidInMemory() {
        return orders.findAll().stream()
            .filter(order -> !order.isPaid())
            .sorted(Comparator.comparing(DemoOrder::getId))
            .limit(PAGE_SIZE)
            .map(OrderSummary::from)
            .toList();
    }

    public List<OrderSummary> findUnpaidInDatabase() {
        return orders.findByPaidFalseOrderByIdAsc(PageRequest.of(0, PAGE_SIZE)).stream()
            .map(OrderSummary::from)
            .toList();
    }

    public List<OrderDetails> paginateCollectionFetchJoin() {
        return orders.findPageWithItems(SECOND_PAGE).stream()
            .map(OrderDetails::from)
            .toList();
    }

    public List<OrderDetails> paginateIdsThenFetchItems() {
        List<Long> ids = orders.findPageIds(SECOND_PAGE);
        if (ids.isEmpty()) {
            return List.of();
        }
        return orders.findWithItemsByIds(ids).stream()
            .map(OrderDetails::from)
            .toList();
    }

    public record OrderSummary(Long id, boolean paid) {

        private static OrderSummary from(DemoOrder order) {
            return new OrderSummary(order.getId(), order.isPaid());
        }
    }

    public record OrderDetails(Long id, boolean paid, List<String> items) {

        private static OrderDetails from(DemoOrder order) {
            return new OrderDetails(
                order.getId(),
                order.isPaid(),
                order.getItems().stream().map(DemoOrderItem::getProductName).toList()
            );
        }
    }
}
