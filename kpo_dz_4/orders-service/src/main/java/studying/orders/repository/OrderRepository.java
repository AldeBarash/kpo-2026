package studying.orders.repository;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import studying.orders.entity.OrderStatus;
import studying.orders.entity.ShopOrder;

/** Доступ к заказам. */
public interface OrderRepository extends JpaRepository<ShopOrder, UUID> {
    /**
     * Заказы пользователя, новые сверху.
     *
     * @param userId идентификатор пользователя
     * @return список заказов
     */
    List<ShopOrder> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * Меняет статус заказа, только если сейчас у него ожидаемый статус.
     *
     * @param id идентификатор заказа
     * @param status новый статус
     * @param expected текущий статус, из которого разрешён переход
     * @return 1, если статус изменён; 0, если заказа нет или он уже изменён
     */
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update ShopOrder o set o.status = :status "
            + "where o.id = :id and o.status = :expected")
    int changeStatus(@Param("id") UUID id,
                     @Param("status") OrderStatus status,
                     @Param("expected") OrderStatus expected);
}
