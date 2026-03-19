package com.campus.textbook.entity;

import jakarta.persistence.OrderBy;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class OrderEntityTest {

    @Test
    void itemsShouldUseStableOrderingForDisplay() throws NoSuchFieldException {
        Field itemsField = Order.class.getDeclaredField("items");
        OrderBy orderBy = itemsField.getAnnotation(OrderBy.class);

        assertNotNull(orderBy, "Order.items should define a stable ordering");
        assertEquals("id ASC", orderBy.value());
    }
}
