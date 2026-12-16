package ru.yandex.workshop.badpractices.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "demo_order_items")
public class DemoOrderItem {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private DemoOrder order;

    @Column(name = "product_name", nullable = false, length = 80)
    private String productName;

    protected DemoOrderItem() {
    }

    public String getProductName() {
        return productName;
    }
}
