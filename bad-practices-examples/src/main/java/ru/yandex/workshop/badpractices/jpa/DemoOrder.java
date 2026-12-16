package ru.yandex.workshop.badpractices.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "demo_orders")
public class DemoOrder {

    @Id
    private Long id;

    @Column(nullable = false)
    private boolean paid;

    @OneToMany(mappedBy = "order", fetch = FetchType.LAZY)
    @OrderBy("id ASC")
    private List<DemoOrderItem> items = new ArrayList<>();

    protected DemoOrder() {
    }

    public Long getId() {
        return id;
    }

    public boolean isPaid() {
        return paid;
    }

    public List<DemoOrderItem> getItems() {
        return items;
    }
}
