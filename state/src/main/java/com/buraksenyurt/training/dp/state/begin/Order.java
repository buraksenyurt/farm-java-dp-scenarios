package com.buraksenyurt.training.dp.state.begin;

import java.util.ArrayList;
import java.util.List;

/*
    Sorun: Siparişin durumu bir enum alanında tutuluyor ve her davranış
    (pay, ship, deliver, cancel) aynı switch bloğunu tekrar ediyor.

    - 5 durum x 4 davranış = 20 dal. Yeni bir durum (ör. RETURN_REQUESTED) eklendiğinde
      dört metodun dördü de değişmek zorunda; biri unutulursa derleyici uyarmaz.
    - "Ödenmiş sipariş iptal edilirse iade başlat" gibi duruma özgü kurallar
      farklı metotlara dağılmış durumda. Bir durumun tüm kurallarını tek yerde göremiyoruz.
    - Geçersiz geçişlerin hata mesajları kopyala-yapıştır ile çoğalıyor.
 */
public class Order {

    private final String orderNo;
    private OrderStatus status = OrderStatus.NEW;
    private final List<String> history = new ArrayList<>();

    public Order(String orderNo) {
        this.orderNo = orderNo;
        history.add("Sipariş oluşturuldu");
    }

    public void pay() {
        switch (status) {
            case NEW:
                status = OrderStatus.PAID;
                history.add("Ödeme alındı");
                break;
            case PAID:
            case SHIPPED:
            case DELIVERED:
                throw new IllegalStateException("Sipariş zaten ödenmiş");
            case CANCELLED:
                throw new IllegalStateException("İptal edilmiş sipariş ödenemez");
            default:
                throw new IllegalStateException("Bilinmeyen durum: " + status);
        }
    }

    public void ship() {
        switch (status) {
            case NEW:
                throw new IllegalStateException("Ödemesi alınmamış sipariş kargoya verilemez");
            case PAID:
                status = OrderStatus.SHIPPED;
                history.add("Kargoya verildi");
                break;
            case SHIPPED:
            case DELIVERED:
                throw new IllegalStateException("Sipariş zaten kargoya verilmiş");
            case CANCELLED:
                throw new IllegalStateException("İptal edilmiş sipariş kargoya verilemez");
            default:
                throw new IllegalStateException("Bilinmeyen durum: " + status);
        }
    }

    public void deliver() {
        switch (status) {
            case SHIPPED:
                status = OrderStatus.DELIVERED;
                history.add("Teslim edildi");
                break;
            case NEW:
            case PAID:
                throw new IllegalStateException("Kargoya verilmemiş sipariş teslim edilemez");
            case DELIVERED:
                throw new IllegalStateException("Sipariş zaten teslim edilmiş");
            case CANCELLED:
                throw new IllegalStateException("İptal edilmiş sipariş teslim edilemez");
            default:
                throw new IllegalStateException("Bilinmeyen durum: " + status);
        }
    }

    public void cancel() {
        switch (status) {
            case NEW:
                status = OrderStatus.CANCELLED;
                history.add("İptal edildi");
                break;
            case PAID:
                status = OrderStatus.CANCELLED;
                history.add("İptal edildi, ödeme iadesi başlatıldı");
                break;
            case SHIPPED:
                throw new IllegalStateException("Kargodaki sipariş iptal edilemez, iade süreci başlatılmalı");
            case DELIVERED:
                throw new IllegalStateException("Teslim edilmiş sipariş iptal edilemez");
            case CANCELLED:
                throw new IllegalStateException("Sipariş zaten iptal edilmiş");
            default:
                throw new IllegalStateException("Bilinmeyen durum: " + status);
        }
    }

    public String getOrderNo() {
        return orderNo;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<String> getHistory() {
        return List.copyOf(history);
    }
}
