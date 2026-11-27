package com.buraksenyurt.training.dp.state.end;

import java.util.ArrayList;
import java.util.List;

/*
    Context: Sipariş artık "şu an hangi durumdayım, bu durumda ne yapılabilir?" sorusunu
    kendisi cevaplamıyor; işi o anki durum nesnesine devrediyor.

    Yeni bir durum eklemek = yeni bir OrderState sınıfı + ona geçiş yapan durumda tek satır.
    Bu sınıftaki pay/ship/deliver/cancel metotları değişmez.
 */
public class Order {

    private final String orderNo;
    private OrderState state = new NewState();
    private final List<String> history = new ArrayList<>();

    public Order(String orderNo) {
        this.orderNo = orderNo;
        history.add("Sipariş oluşturuldu");
    }

    public void pay() {
        state.pay(this);
    }

    public void ship() {
        state.ship(this);
    }

    public void deliver() {
        state.deliver(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    // Yalnızca aynı paketteki durum sınıfları geçiş yaptırabilir.
    void transitionTo(OrderState next, String event) {
        this.state = next;
        history.add(event);
    }

    public String getOrderNo() {
        return orderNo;
    }

    public String getStatus() {
        return state.name();
    }

    public List<String> getHistory() {
        return List.copyOf(history);
    }
}
