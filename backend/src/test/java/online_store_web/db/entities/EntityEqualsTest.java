package online_store_web.db.entities;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class EntityEqualsTest {

    private static void setField(Object target, String name, Object value) {
        try {
            var field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Test
    void transientEntitiesWithGeneratedIdAreNeverEqual() {
        assertNotEquals(new CategoryEntity("Аудио"), new CategoryEntity("Аудио"));
        assertNotEquals(
                new ProductEntity("Мышь", new BigDecimal("25.00"), "d", null),
                new ProductEntity("Мышь", new BigDecimal("25.00"), "d", null));
        assertNotEquals(new UserEntity("bob@example.com"), new UserEntity("bob@example.com"));
        assertNotEquals(
                new OrderEntity(null, "Боб", "bob@example.com", null, new BigDecimal("1.00")),
                new OrderEntity(null, "Боб", "bob@example.com", null, new BigDecimal("1.00")));
        assertNotEquals(
                new OrderItemEntity(1L, "Мышь", new BigDecimal("25.00"), 1, new BigDecimal("25.00")),
                new OrderItemEntity(1L, "Мышь", new BigDecimal("25.00"), 1, new BigDecimal("25.00")));
    }

    @Test
    void entitiesAreEqualToThemselvesEvenWhenTransient() {
        CategoryEntity category = new CategoryEntity("Аудио");
        ProductEntity product = new ProductEntity("Мышь", new BigDecimal("25.00"), "d", null);
        UserEntity user = new UserEntity("bob@example.com");
        OrderEntity order = new OrderEntity(null, "Боб", "bob@example.com", null, new BigDecimal("1.00"));
        OrderItemEntity item = new OrderItemEntity(1L, "Мышь", new BigDecimal("25.00"), 1, new BigDecimal("25.00"));

        assertEquals(category, category);
        assertEquals(product, product);
        assertEquals(user, user);
        assertEquals(order, order);
        assertEquals(item, item);
        assertNotEquals(null, category);
        assertNotEquals("not an entity", product);
    }

    @Test
    void entitiesWithSameGeneratedIdAreEqualAndHaveSameHashCode() {
        CategoryEntity c1 = new CategoryEntity("Аудио");
        CategoryEntity c2 = new CategoryEntity("Другое имя");
        setField(c1, "id", 5L);
        setField(c2, "id", 5L);
        assertEquals(c1, c2);
        assertEquals(c1.hashCode(), c2.hashCode());

        ProductEntity p1 = new ProductEntity("Мышь", new BigDecimal("25.00"), "d", null);
        ProductEntity p2 = new ProductEntity("Другое", new BigDecimal("30.00"), "x", null);
        setField(p1, "id", 7L);
        setField(p2, "id", 7L);
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());

        UserEntity u1 = new UserEntity("a@example.com");
        UserEntity u2 = new UserEntity("b@example.com");
        setField(u1, "id", 3L);
        setField(u2, "id", 3L);
        assertEquals(u1, u2);
        assertEquals(u1.hashCode(), u2.hashCode());

        OrderEntity o1 = new OrderEntity(null, "А", "a@example.com", null, new BigDecimal("1.00"));
        OrderEntity o2 = new OrderEntity(null, "Б", "b@example.com", null, new BigDecimal("2.00"));
        setField(o1, "id", 11L);
        setField(o2, "id", 11L);
        assertEquals(o1, o2);
        assertEquals(o1.hashCode(), o2.hashCode());

        OrderItemEntity i1 = new OrderItemEntity(1L, "Мышь", new BigDecimal("25.00"), 1, new BigDecimal("25.00"));
        OrderItemEntity i2 = new OrderItemEntity(2L, "Коврик", new BigDecimal("15.00"), 2, new BigDecimal("30.00"));
        setField(i1, "id", 13L);
        setField(i2, "id", 13L);
        assertEquals(i1, i2);
        assertEquals(i1.hashCode(), i2.hashCode());
    }

    @Test
    void entitiesWithDifferentIdsAreNotEqual() {
        ProductEntity p1 = new ProductEntity("Мышь", new BigDecimal("25.00"), "d", null);
        ProductEntity p2 = new ProductEntity("Мышь", new BigDecimal("25.00"), "d", null);
        setField(p1, "id", 1L);
        setField(p2, "id", 2L);
        assertNotEquals(p1, p2);

        UserEntity u1 = new UserEntity("bob@example.com");
        UserEntity u2 = new UserEntity("bob@example.com");
        setField(u1, "id", 1L);
        setField(u2, "id", 2L);
        assertNotEquals(u1, u2);
    }
}
