package com.demo.junit;

import com.demo.service.TicketPricingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketPricingServiceTest {
    private final TicketPricingService service = new TicketPricingService();

    @Test
    @DisplayName("TC_JU_10 - invalid price and quantity are rejected")
    void tcJu10InvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateTotal(0, 1, null));
        assertThrows(IllegalArgumentException.class, () -> service.calculateTotal(100000, 0, null));
    }

    @Test
    @DisplayName("TC_JU_11 - bulk discount starts at four tickets")
    void tcJu11BulkBoundary() {
        assertEquals(300000, service.calculateTotal(100000, 3, null));
        assertEquals(360000, service.calculateTotal(100000, 4, null));
    }

    @Test
    @DisplayName("TC_JU_12 - MEMBER10 discount is capped at 80000")
    void tcJu12MemberCap() {
        assertEquals(920000, service.calculateTotal(1000000, 1, "MEMBER10"));
    }
}
