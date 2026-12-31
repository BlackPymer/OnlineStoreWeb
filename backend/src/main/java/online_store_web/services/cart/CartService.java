package online_store_web.services.cart;

import online_store_web.db.dao.ProductDao;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.hibernate.dao.HibernateProductDao;
import online_store_web.dto.cart.CartProductDto;
import online_store_web.dto.cart.CartProductList;
import online_store_web.dto.cart.CartRequestData;
import online_store_web.exceptions.cart.CartException;
import online_store_web.exceptions.cart.CartWrongInputException;
import online_store_web.exceptions.db.DataAccessException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class CartService {
    private final ProductDao productDao;

    public CartService() {
        this(new HibernateProductDao());
    }

    public CartService(ProductDao productDao) {
        this.productDao = productDao;
    }

    public CartProductList showCart(Cart cart) {
        try {
            List<CartProductDto> products = new ArrayList<>(cart.getItems().size());
            BigDecimal total = BigDecimal.ZERO;
            boolean removedMissingProducts = false;

            Iterator<Map.Entry<Long, Integer>> iterator = cart.getItems().entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<Long, Integer> entry = iterator.next();
                long productId = entry.getKey();
                int quantity = entry.getValue();
                ProductEntity product = productDao.getProduct(productId);

                if (product == null) {
                    iterator.remove();
                    removedMissingProducts = true;
                    continue;
                }

                BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
                total = total.add(lineTotal);
                products.add(new CartProductDto(
                        productId,
                        product.getName(),
                        formatPrice(product.getPrice()),
                        quantity,
                        formatPrice(lineTotal)
                ));
            }

            products.sort(Comparator.comparing(CartProductDto::getName));
            return new CartProductList(products, formatPrice(total), removedMissingProducts);
        } catch (DataAccessException e) {
            throw new CartException("Не удалось загрузить корзину", e);
        }
    }

    public void addToCart(CartRequestData data) throws CartException {
        if (data.productId() == null || data.quantity() == null) {
            throw new CartWrongInputException("Количество товара должно быть от 1 до 100");
        }
        long productId = data.productId();
        int quantity = data.quantity();
        Cart cart = data.cart();
        try {
            if (quantity <= 0 || quantity > 100) {
                throw new CartWrongInputException("Количество товара должно быть от 1 до 100");
            }
            ProductEntity product = productDao.getProduct(productId);
            if (product == null) {
                throw new CartException("Товара с ID " + productId + " больше нет в продаже");
            }
            int newQuantity = cart.getItemQuantity(productId) + quantity;
            if (newQuantity > 100) {
                throw new CartWrongInputException("Количество товара должно быть от 1 до 100");
            }
            cart.addItem(productId, quantity);
        } catch (DataAccessException e) {
            throw new CartException("Не удалось получить доступ к товарам", e);
        }
    }

    public void updateCart(CartRequestData data) {
        if (data.productId() == null || data.quantity() == null) {
            throw new CartWrongInputException("Количество товара должно быть от 1 до 100");
        }
        long productId = data.productId();
        int quantity = data.quantity();
        Cart cart = data.cart();
        try {
            if (quantity <= 0 || quantity > 100) {
                throw new CartWrongInputException("Количество товара должно быть от 1 до 100");
            }
            ProductEntity product = productDao.getProduct(productId);
            if (product == null) {
                throw new CartException("Товара с ID " + productId + " больше нет в продаже");
            }
            cart.updateItemQuantity(productId, quantity);
        } catch (DataAccessException e) {
            throw new CartException("Не удалось получить доступ к товарам", e);
        }
    }

    public void removeCart(CartRequestData data) {
        long productId = data.productId();
        Cart cart = data.cart();
        try {
            cart.removeItem(productId);
        } catch (DataAccessException e) {
            throw new CartException("Не удалось получить доступ к товарам", e);
        }
    }

    private String formatPrice(BigDecimal price) {
        return price.setScale(2, RoundingMode.HALF_UP).toPlainString() + " руб.";
    }
}
