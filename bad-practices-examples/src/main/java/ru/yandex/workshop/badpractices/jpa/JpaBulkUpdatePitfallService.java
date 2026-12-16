package ru.yandex.workshop.badpractices.jpa;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

@Service
public class JpaBulkUpdatePitfallService {

    private static final long ORDER_ID = 1L;

    private final DemoOrderRepository orders;
    private final EntityManager entityManager;

    public JpaBulkUpdatePitfallService(DemoOrderRepository orders, EntityManager entityManager) {
        this.orders = orders;
        this.entityManager = entityManager;
    }

    @Transactional
    public PaymentState readWithoutRefreshing() {
        orders.findById(ORDER_ID).orElseThrow();
        orders.markPaid(ORDER_ID);

        DemoOrder order = orders.findById(ORDER_ID).orElseThrow();
        return reportAndRollback(order);
    }

    @Transactional
    public PaymentState refreshAfterUpdate() {
        DemoOrder order = orders.findById(ORDER_ID).orElseThrow();
        orders.markPaid(ORDER_ID);

        entityManager.refresh(order);
        return reportAndRollback(order);
    }

    private PaymentState reportAndRollback(DemoOrder order) {
        PaymentState result = new PaymentState(order.getId(), order.isPaid(), orders.findPaidInDatabase(order.getId()));
        // Keep the seed data unchanged so both demonstrations can be repeated.
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        return result;
    }

    public record PaymentState(long orderId, boolean paidInEntity, boolean paidInDatabase) {
    }
}
