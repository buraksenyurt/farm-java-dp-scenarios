package com.buraksenyurt.training.dp.state.end;

final class ShippedState implements OrderState {

    @Override
    public String name() {
        return "SHIPPED";
    }

    @Override
    public void deliver(Order order) {
        order.transitionTo(new DeliveredState(), "Teslim edildi");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Kargodaki sipariş iptal edilemez, iade süreci başlatılmalı");
    }
}
