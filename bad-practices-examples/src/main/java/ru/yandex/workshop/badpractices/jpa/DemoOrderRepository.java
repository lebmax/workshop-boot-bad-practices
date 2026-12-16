package ru.yandex.workshop.badpractices.jpa;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DemoOrderRepository extends JpaRepository<DemoOrder, Long> {

    @Query("select o from DemoOrder o left join fetch o.items order by o.id")
    List<DemoOrder> findAllWithItems();

    List<DemoOrder> findByPaidFalseOrderByIdAsc(Pageable pageable);

    @Query("select o from DemoOrder o left join fetch o.items order by o.id")
    List<DemoOrder> findPageWithItems(Pageable pageable);

    @Query("select o.id from DemoOrder o order by o.id")
    List<Long> findPageIds(Pageable pageable);

    @Query("select o from DemoOrder o left join fetch o.items where o.id in :ids order by o.id")
    List<DemoOrder> findWithItemsByIds(@Param("ids") List<Long> ids);

    @Modifying
    @Query("update DemoOrder o set o.paid = true where o.id = :id")
    void markPaid(@Param("id") long id);

    @Query("select o.paid from DemoOrder o where o.id = :id")
    boolean findPaidInDatabase(@Param("id") long id);
}
