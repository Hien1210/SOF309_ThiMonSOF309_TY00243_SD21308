package com.demo.service;

import com.demo.model.MovieShow;
import com.demo.repository.DataStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public class ShowService {
    private static final Pattern CODE_PATTERN = Pattern.compile("^[A-Z0-9-]{3,15}$");
    private static final double MAX_TICKET_PRICE = 5_000_000.0;
    private static final int MAX_SEATS = 500;

    private final DataStore dataStore;

    public ShowService() {
        this(DataStore.getInstance());
    }

    public ShowService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    public List<MovieShow> findAll() {
        return dataStore.findAllShows();
    }

    public MovieShow findById(int id) {
        return dataStore.findShowById(id);
    }

    public List<MovieShow> search(String keyword) {
        List<MovieShow> all = dataStore.findAllShows();
        if (keyword == null || keyword.trim().isEmpty()) {
            return all;
        }
        String q = keyword.trim().toLowerCase(Locale.ROOT);
        List<MovieShow> result = new ArrayList<>();
        for (MovieShow show : all) {
            if (show.getCode().toLowerCase(Locale.ROOT).contains(q)
                    || show.getTitle().toLowerCase(Locale.ROOT).contains(q)
                    || show.getGenre().toLowerCase(Locale.ROOT).contains(q)) {
                result.add(show);
            }
        }
        return result;
    }

    public MovieShow create(String code, String title, double ticketPrice, int seats, String genre) {
        String normalizedCode = normalizeAndValidateCode(code, null);
        String trimmedTitle = validateTitle(title);
        validateTicketPrice(ticketPrice);
        validateSeats(seats);
        String trimmedGenre = validateGenre(genre);

        MovieShow show = new MovieShow(0, normalizedCode, trimmedTitle, ticketPrice, seats, trimmedGenre);
        return dataStore.saveShow(show);
    }

    public MovieShow update(int id, String code, String title, double ticketPrice, int seats, String genre) {
        MovieShow existing = dataStore.findShowById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy suất chiếu với ID: " + id);
        }
        String normalizedCode = normalizeAndValidateCode(code, id);
        String trimmedTitle = validateTitle(title);
        validateTicketPrice(ticketPrice);
        validateSeats(seats);
        String trimmedGenre = validateGenre(genre);

        MovieShow updated = new MovieShow(id, normalizedCode, trimmedTitle, ticketPrice, seats, trimmedGenre);
        return dataStore.saveShow(updated);
    }

    public void delete(int id) {
        boolean deleted = dataStore.deleteShowById(id);
        if (!deleted) {
            throw new IllegalArgumentException("Không tìm thấy suất chiếu với ID: " + id);
        }
    }

    private String normalizeAndValidateCode(String code, Integer currentId) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Mã suất chiếu không được để trống");
        }
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        if (!CODE_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Mã suất chiếu phải từ 3–15 ký tự (A-Z, 0-9, -)");
        }
        MovieShow duplicate = dataStore.findShowByCode(normalized);
        if (duplicate != null && (currentId == null || duplicate.getId() != currentId)) {
            throw new IllegalArgumentException("Mã suất chiếu đã tồn tại");
        }
        return normalized;
    }

    private String validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên phim không được để trống");
        }
        String trimmed = title.trim();
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new IllegalArgumentException("Tên phim phải từ 2–100 ký tự");
        }
        return trimmed;
    }

    private void validateTicketPrice(double ticketPrice) {
        if (ticketPrice <= 0 || ticketPrice > MAX_TICKET_PRICE) {
            throw new IllegalArgumentException("Giá vé phải > 0 và <= 5.000.000 VNĐ");
        }
    }

    private void validateSeats(int seats) {
        if (seats < 0 || seats > MAX_SEATS) {
            throw new IllegalArgumentException("Số ghế trống phải từ 0 đến 500");
        }
    }

    private String validateGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException("Thể loại không được để trống");
        }
        String trimmed = genre.trim();
        if (trimmed.length() > 50) {
            throw new IllegalArgumentException("Thể loại không được vượt quá 50 ký tự");
        }
        return trimmed;
    }
}
