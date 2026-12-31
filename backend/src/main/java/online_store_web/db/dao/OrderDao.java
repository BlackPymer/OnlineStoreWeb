package online_store_web.db.dao;

import online_store_web.db.entities.OrderEntity;

import java.util.List;

public interface OrderDao {
    void save(OrderEntity order);

    long saveWithCustomer(OrderEntity order, String buyerName, String normalizedEmail);

    OrderEntity getOrderById(long id);

    List<OrderEntity> getOrderHistoryByUserId(long userId);

    List<OrderEntity> getAllOrders();
}
