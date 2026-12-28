package online_store_web.services.cart;

import online_store_web.db.dao.ProductDao;
import online_store_web.db.entities.ProductEntity;
import online_store_web.db.hibernate.dao.HibernateProductDao;
import online_store_web.dto.cart.CartProductDto;
import online_store_web.dto.cart.CartProductList;
import online_store_web.exceptions.cart.CartException;
import online_store_web.exceptions.db.DataAccessException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CartService {
    private final ProductDao productDao = new HibernateProductDao();

    public CartProductList showCart(Cart cart) {
        try{
        List<CartProductDto> products = new ArrayList<>(cart.getItems().size());
        for (Map.Entry<Long, Integer> entry : cart.getItems().entrySet()) {
            Long productId = entry.getKey();
            Integer quantity = entry.getValue();
            ProductEntity product = productDao.getProduct(productId);
            products.add(new CartProductDto(productId, quantity, product.getPrice(), product.getName(), product.getDescription()));
        }
        return new CartProductList(products);}
        catch (DataAccessException e){
            throw new CartException("Error while fetching cart items", e);
        }
    }
}
