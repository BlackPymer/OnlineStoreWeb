package online_store_web.db.dao;

import online_store_web.db.entities.OrderEntity;

import java.util.List;

public interface OrderDao {
    public void save(OrderEntity order);
    public OrderEntity getOrderById(long id);
    public List<OrderEntity> getOrderHistoryByUserId(long userId);
    public List<OrderEntity> getAllOrders();
}
