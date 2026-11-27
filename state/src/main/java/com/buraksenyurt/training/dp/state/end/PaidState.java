package com.buraksenyurt.training.dp.state.end;

final class PaidState implements OrderState {

    @Override
    public String name() {
        return "PAID";
    }

    @Override
    public void ship(Order order) {
        order.transitionTo(new ShippedState(), "Kargoya verildi");
    }

    // Duruma özgü iş kuralı: ödenmiş sipariş iptal edilirse iade başlatılır.
    @Override
    public void cancel(Order order) {
        order.transitionTo(new CancelledState(), "İptal edildi, ödeme iadesi başlatıldı");
    }
}
