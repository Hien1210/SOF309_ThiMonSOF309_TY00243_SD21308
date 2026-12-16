package com.demo.junit;

import com.demo.model.MovieShow;
import com.demo.repository.DataStore;
import com.demo.service.ShowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShowServiceTest {
    private final DataStore dataStore = DataStore.getInstance();
    private ShowService service;

    @BeforeEach
    void resetData() {
        dataStore.reset();
        service = new ShowService(dataStore);
    }

    @Test
    @DisplayName("TC_JU_06 - create normalizes code and accepts zero seats")
    void tcJu06CreateNormalizesCode() {
        int previousCount = service.findAll().size();
        MovieShow show = service.create(" mv-006 ", "Inside Out 2", 100000, 0, "Animation");
        assertEquals("MV-006", show.getCode());
        assertEquals(0, show.getSeats());
        assertEquals(previousCount + 1, service.findAll().size());
        assertEquals(show.getId(), service.findById(show.getId()).getId());
    }

    @Test
    @DisplayName("TC_JU_07 - duplicate show code is rejected case-insensitively")
    void tcJu07DuplicateCode() {
        int previousCount = service.findAll().size();
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.create("mv-001", "Phim mới", 100000, 10, "Drama"));
        assertTrue(error.getMessage().contains("Mã suất chiếu"));
        assertEquals(previousCount, service.findAll().size());
    }

    @Test
    @DisplayName("TC_JU_08 - update can keep the same show code")
    void tcJu08UpdateOwnCode() {
        int previousCount = service.findAll().size();
        MovieShow show = service.update(1, "MV-001", "Mai cập nhật", 100000, 50, "Romance");
        assertEquals(1, show.getId());
        assertEquals("MV-001", show.getCode());
        assertEquals("Mai cập nhật", service.findById(1).getTitle());
        assertEquals(100000, service.findById(1).getTicketPrice());
        assertEquals(50, service.findById(1).getSeats());
        assertEquals("Romance", service.findById(1).getGenre());
        assertEquals(previousCount, service.findAll().size());
    }

    @Test
    @DisplayName("TC_JU_09 - search title ignores case")
    void tcJu09SearchTitle() {
        List<MovieShow> results = service.search("dUnE");
        assertEquals(1, results.size());
        assertEquals("MV-002", results.get(0).getCode());
        assertEquals("Dune Part Two", results.get(0).getTitle());
    }
}
