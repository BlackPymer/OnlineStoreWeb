package online_store_web.services;

import jakarta.persistence.PersistenceException;
import online_store_web.db.dao.OrderDao;
import online_store_web.db.dao.ProductDao;
import online_store_web.db.dao.UserDao;
import online_store_web.db.entities.OrderEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.entities.UserEntity;
import online_store_web.db.hibernate.dao.HibernateOrderDao;
import online_store_web.db.hibernate.dao.HibernateProductDao;
import online_store_web.db.hibernate.dao.HibernateUserDao;
import online_store_web.dto.orders.OrderDto;
import online_store_web.dto.orders.OrderListDto;
import online_store_web.exceptions.auth.TokenDecryptionError;
import online_store_web.exceptions.db.DataAccessException;
import online_store_web.exceptions.order.OrderCreatingException;
import online_store_web.exceptions.order.OrderLoadingException;
import online_store_web.services.cart.Cart;

import java.util.*;

public class OrderService {
    private final OrderDao orderDao;
    private final UserDao userDao;
    private final ProductDao productDao;

    public OrderService() {
        this(new HibernateOrderDao(), new HibernateUserDao(), new HibernateProductDao());
    }

    public OrderService(OrderDao orderDao, UserDao userDao, ProductDao productDao) {
        this.orderDao = orderDao;
        this.userDao = userDao;
        this.productDao = productDao;
    }

    public void createOrdersFromCart(Cart cart, String userToken) {
        String email = "";
        try {
            email = TokenWorker.decryptToken(userToken);
        } catch (TokenDecryptionError e) {
            throw new OrderCreatingException(e.getMessage(), e);
        }
        try {
            UserEntity user = userDao.findByEmail(email);
            Iterator<Map.Entry<Long, Integer>> iterator = cart.getItems().entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Long, Integer> item = iterator.next();
                long productId = item.getKey();
                int quantity = item.getValue();
                ProductEntity product = productDao.getProduct(productId);
                OrderEntity entity = new OrderEntity(quantity, new Date(), product.getPrice(), user, product);
                orderDao.save(entity);
            }
        } catch (DataAccessException e) {
            throw new OrderCreatingException(e.getMessage(), e);
        }
    }

    public OrderListDto getAllOrders() {
        try {
            List<OrderEntity> orders = orderDao.getAllOrders();
            List<OrderDto> orderDtoList = orders.stream().map(this::orderDtoFromEntity).toList();
            return new OrderListDto(orderDtoList);
        } catch (DataAccessException | PersistenceException e) {
            throw new OrderLoadingException("Не удалось загрузить заказы", e);
        }
    }

    private OrderDto orderDtoFromEntity(OrderEntity entity) {
        ProductEntity product = entity.getProduct();
        UserEntity user = entity.getUser();

        return new OrderDto(
                entity.getId(),
                user.getId(),
                product.getId(),
                product.getName(),
                user.getName(),
                user.getEmail(),
                entity.getQuantity(),
                entity.getPrice(),
                entity.getOrderDate()
        );
    }
}
