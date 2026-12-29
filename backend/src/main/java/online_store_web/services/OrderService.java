package online_store_web.services;

import online_store_web.db.dao.OrderDao;
import online_store_web.db.dao.ProductDao;
import online_store_web.db.dao.UserDao;
import online_store_web.db.entities.OrderEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.entities.UserEntity;
import online_store_web.db.hibernate.dao.HibernateOrderDao;
import online_store_web.db.hibernate.dao.HibernateProductDao;
import online_store_web.db.hibernate.dao.HibernateUserDao;
import online_store_web.services.cart.Cart;

import java.util.Date;
import java.util.Iterator;
import java.util.Map;

public class OrderService {
    private final OrderDao orderDao = new HibernateOrderDao();
    private final UserDao userDao = new HibernateUserDao();
    private final ProductDao productDao = new HibernateProductDao();

    public void createOrdersFromCart(Cart cart, String userToken) {
        String email = TokenWorker.decryptToken(userToken);
        UserEntity user = userDao.findByEmail(email);
        Iterator<Map.Entry<Long, Integer>> iterator = cart.getItems().entrySet().iterator();
        while (iterator.hasNext()) {
            long productId = iterator.next().getKey();
            int quantity = iterator.next().getValue();
            ProductEntity product = productDao.getProduct(productId);
            OrderEntity entity = new OrderEntity(quantity, new Date(), product.getPrice(), user, product);
            orderDao.save(entity);
        }
    }
}
