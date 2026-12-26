package online_store_web.db.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "orders")
public class OrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private int quantity;

    @Column(name = "order_date")
    private Date orderDate;

    private BigDecimal price;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @ManyToOne
    @JoinColumn(name = "product_id")
    private ProductEntity product;

    protected OrderEntity() {
    }

    public OrderEntity(int quantity, Date orderDate, BigDecimal price, UserEntity user, ProductEntity product) {
        this.quantity = quantity;
        this.orderDate = orderDate;
        this.price = price;
        this.user = user;
        this.product = product;
    }

    public long getId() {
        return id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setOrderDate(Date orderDate) {
        this.orderDate = orderDate;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setUser(UserEntity user) {
        this.user = user;
    }

    public void setProduct(ProductEntity product) {
        this.product = product;
    }

    public Date getOrderDate() {
        return orderDate;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public UserEntity getUser() {
        return user;
    }

    public ProductEntity getProduct() {
        return product;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null) return false;
        if (!(o instanceof OrderEntity other)) return false;
        return other.id == this.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }
}
