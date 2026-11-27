package com.buraksenyurt.training.dp.state.end;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.junit.jupiter.api.Test;

class OrderTest {

    @Test
    void happyPathEndsAsDelivered() {
        Order order = new Order("ORD-1");

        order.pay();
        order.ship();
        order.deliver();

        assertEquals("DELIVERED", order.getStatus());
        assertEquals(4, order.getHistory().size());
    }

    @Test
    void unpaidOrderCannotBeShipped() {
        Order order = new Order("ORD-2");

        IllegalStateException error = assertThrows(IllegalStateException.class, order::ship);

        assertEquals("NEW durumundaki sipariş kargoya verilemez", error.getMessage());
        assertEquals("NEW", order.getStatus());
    }

    // Duruma özgü kural: aynı "cancel" çağrısı ödenmiş siparişte iade de başlatır.
    @Test
    void cancellingPaidOrderStartsRefund() {
        Order unpaid = new Order("ORD-3");
        unpaid.cancel();

        Order paid = new Order("ORD-4");
        paid.pay();
        paid.cancel();

        assertEquals("İptal edildi", unpaid.getHistory().getLast());
        assertTrue(paid.getHistory().getLast().contains("iade"));
    }

    @Test
    void shippedOrderCannotBeCancelled() {
        Order order = new Order("ORD-5");
        order.pay();
        order.ship();

        assertThrows(IllegalStateException.class, order::cancel);
        assertEquals("SHIPPED", order.getStatus());
    }

    // Tablo tabanlı test: iki son durum x dört eylem = sekiz kombinasyon.
    // Her kombinasyonda eylem reddedilmeli, sipariş durumu ve geçmişi değişmemeli.
    @Test
    void finalStatesRejectEveryActionAndKeepStateAndHistory() {
        Map<String, Supplier<Order>> finalStates = new LinkedHashMap<>();
        finalStates.put("DELIVERED", () -> {
            Order order = new Order("ORD-D");
            order.pay();
            order.ship();
            order.deliver();
            return order;
        });
        finalStates.put("CANCELLED", () -> {
            Order order = new Order("ORD-C");
            order.cancel();
            return order;
        });

        Map<String, Consumer<Order>> actions = new LinkedHashMap<>();
        actions.put("pay", Order::pay);
        actions.put("ship", Order::ship);
        actions.put("deliver", Order::deliver);
        actions.put("cancel", Order::cancel);

        finalStates.forEach((status, factory) -> actions.forEach((name, action) -> {
            Order order = factory.get();
            List<String> historyBefore = order.getHistory();

            assertThrows(IllegalStateException.class, () -> action.accept(order),
                    status + " durumunda " + name + " reddedilmeliydi");

            assertEquals(status, order.getStatus());
            assertEquals(historyBefore, order.getHistory());
        }));
    }
}
