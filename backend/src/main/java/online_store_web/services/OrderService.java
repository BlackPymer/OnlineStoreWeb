package online_store_web.services;

import jakarta.persistence.PersistenceException;
import online_store_web.db.dao.OrderDao;
import online_store_web.db.dao.ProductDao;
import online_store_web.db.dao.UserDao;
import online_store_web.db.entities.OrderEntity;
import online_store_web.db.entities.OrderItemEntity;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.hibernate.dao.HibernateOrderDao;
import online_store_web.db.hibernate.dao.HibernateProductDao;
import online_store_web.db.hibernate.dao.HibernateUserDao;
import online_store_web.dto.orders.OrderDto;
import online_store_web.dto.orders.OrderItemDto;
import online_store_web.dto.orders.OrderListDto;
import online_store_web.exceptions.db.DataAccessException;
import online_store_web.exceptions.order.OrderCreatingException;
import online_store_web.exceptions.order.OrderLoadingException;
import online_store_web.exceptions.order.OrderNotFoundException;
import online_store_web.services.cart.Cart;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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

    public long createOrder(Cart cart, String buyerName, String email) {
        if (cart == null || cart.getItems().isEmpty()) {
            throw new OrderCreatingException("корзина пуста");
        }

        String name = buyerName == null ? "" : buyerName.trim();
        if (name.isEmpty()) {
            throw new OrderCreatingException("имя не может быть пустым");
        }
        if (name.length() > 100) {
            throw new OrderCreatingException("имя не должно превышать 100 символов");
        }

        String buyerEmail = email == null ? "" : email;
        if (!isValidEmail(buyerEmail)) {
            throw new OrderCreatingException("неверный email");
        }

        try {
            List<OrderItemEntity> items = new ArrayList<>(cart.getItems().size());
            BigDecimal total = BigDecimal.ZERO;

            for (Map.Entry<Long, Integer> entry : cart.getItems().entrySet()) {
                ProductEntity product = productDao.getProduct(entry.getKey());
                if (product == null) {
                    String snapshotName = cart.getProductName(entry.getKey());
                    if (snapshotName != null && !snapshotName.isBlank()) {
                        throw new OrderCreatingException(
                                "товара «" + snapshotName + "» больше нет в продаже");
                    }
                    throw new OrderCreatingException("товара больше нет в продаже");
                }

                int quantity = entry.getValue();
                BigDecimal price = product.getPrice();
                BigDecimal lineTotal = price.multiply(BigDecimal.valueOf(quantity));
                total = total.add(lineTotal);
                items.add(new OrderItemEntity(
                        product.getId(),
                        product.getName(),
                        price,
                        quantity,
                        lineTotal
                ));
            }

            items.sort(Comparator.comparing(OrderItemEntity::getProductName));
            OrderEntity order = new OrderEntity(null, name, buyerEmail, new Date(), total);
            for (OrderItemEntity item : items) {
                order.addItem(item);
            }

            return orderDao.saveWithCustomer(order, name, buyerEmail.toLowerCase(Locale.ROOT));
        } catch (DataAccessException e) {
            throw new OrderCreatingException("Не удалось оформить заказ", e);
        }
    }

    public OrderListDto getAllOrders() {
        try {
            List<OrderEntity> orders = orderDao.getAllOrders();
            List<OrderDto> orderDtoList = orders.stream().map(this::toOrderDto).toList();
            return new OrderListDto(orderDtoList);
        } catch (DataAccessException | PersistenceException e) {
            throw new OrderLoadingException("Не удалось загрузить заказы", e);
        }
    }

    public OrderDto getOrder(long orderId) {
        try {
            OrderEntity order = orderDao.getOrderById(orderId);
            if (order == null) {
                throw new OrderNotFoundException("не найдено");
            }
            return toOrderDto(order);
        } catch (DataAccessException | PersistenceException e) {
            throw new OrderLoadingException("Не удалось загрузить заказ", e);
        }
    }

    private OrderDto toOrderDto(OrderEntity order) {
        List<OrderItemDto> items = order.getItems().stream()
                .sorted(Comparator.comparing(OrderItemEntity::getProductName))
                .map(item -> new OrderItemDto(
                        item.getProductId(),
                        item.getProductName(),
                        item.getQuantity(),
                        formatPrice(item.getPrice()),
                        formatPrice(item.getLineTotal())
                ))
                .toList();

        return new OrderDto(
                order.getId(),
                order.getBuyerName(),
                order.getBuyerEmail(),
                formatDate(order.getOrderDate()),
                formatPrice(order.getTotal()),
                items
        );
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        for (int i = 0; i < email.length(); i++) {
            if (Character.isWhitespace(email.charAt(i))) {
                return false;
            }
        }
        int at = email.indexOf('@');
        if (at <= 0 || at != email.lastIndexOf('@') || at == email.length() - 1) {
            return false;
        }
        String domain = email.substring(at + 1);
        return domain.contains(".");
    }

    private String formatPrice(BigDecimal price) {
        return price.setScale(2, RoundingMode.HALF_UP).toPlainString() + " руб.";
    }

    private String formatDate(Date date) {
        return new SimpleDateFormat("dd.MM.yyyy HH:mm").format(date);
    }
}
