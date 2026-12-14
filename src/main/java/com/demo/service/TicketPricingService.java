package com.demo.service;

import java.util.Locale;

public class TicketPricingService {
    private static final double PROMO_POPCORN_MIN = 400_000.0;
    private static final double PROMO_POPCORN_CAP = 150_000.0;
    private static final double PROMO_MEMBER_MIN = 200_000.0;
    private static final double PROMO_MEMBER_CAP = 80_000.0;

    public double calculateTotal(double ticketPrice, int quantity, String promoCode) {
        if (ticketPrice <= 0) {
            throw new IllegalArgumentException("Giá vé phải lớn hơn 0");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("Số lượng vé phải >= 1");
        }

        double subtotal = ticketPrice * quantity;
        double bulkRate;
        if (quantity >= 8) {
            bulkRate = 0.15;
        } else if (quantity >= 4) {
            bulkRate = 0.10;
        } else {
            bulkRate = 0.0;
        }

        double afterBulk = subtotal * (1.0 - bulkRate);
        double promoDiscount = 0.0;

        if (promoCode != null && !promoCode.trim().isEmpty()) {
            String normalized = promoCode.trim().toUpperCase(Locale.ROOT);
            if ("POPCORN20".equals(normalized)) {
                if (afterBulk >= PROMO_POPCORN_MIN) {
                    promoDiscount = Math.min(afterBulk * 0.20, PROMO_POPCORN_CAP);
                }
            } else if ("MEMBER10".equals(normalized)) {
                if (afterBulk >= PROMO_MEMBER_MIN) {
                    // Seeded Bug #1: Quên áp dụng mức trần tối đa PROMO_MEMBER_CAP (80.000 VNĐ)
                    promoDiscount = afterBulk * 0.10;
                }
            } else {
                throw new IllegalArgumentException("Mã khuyến mãi không hợp lệ");
            }
        }

        return Math.round(afterBulk - promoDiscount);
    }
}
