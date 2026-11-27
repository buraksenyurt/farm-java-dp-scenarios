package com.buraksenyurt.training.dp.state.end;

final class NewState implements OrderState {

    @Override
    public String name() {
        return "NEW";
    }

    @Override
    public void pay(Order order) {
        order.transitionTo(new PaidState(), "Ödeme alındı");
    }

    @Override
    public void cancel(Order order) {
        order.transitionTo(new CancelledState(), "İptal edildi");
    }
}
