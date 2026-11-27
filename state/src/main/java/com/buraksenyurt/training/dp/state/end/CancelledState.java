package com.buraksenyurt.training.dp.state.end;

// Son durum: hiçbir işlem geçerli değil, tüm davranışlar arayüzdeki varsayılanlardan gelir.
final class CancelledState implements OrderState {

    @Override
    public String name() {
        return "CANCELLED";
    }
}
