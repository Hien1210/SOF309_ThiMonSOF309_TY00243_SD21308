package com.demo.repository;

import com.demo.model.MovieShow;
import com.demo.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class DataStore {
    private static final String USERS_CSV = "/data/users.csv";
    private static final String SHOWS_CSV = "/data/shows.csv";

    private static DataStore instance;

    private final List<User> users = new ArrayList<>();
    private final List<MovieShow> shows = new ArrayList<>();
    private final AtomicInteger userIdGenerator = new AtomicInteger(0);
    private final AtomicInteger showIdGenerator = new AtomicInteger(0);

    private DataStore() {
        reset();
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    public synchronized void reset() {
        users.clear();
        shows.clear();
        loadUsers();
        loadShows();
    }

    private void loadUsers() {
        int maxId = 0;
        try (InputStream is = DataStore.class.getResourceAsStream(USERS_CSV)) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file dữ liệu: " + USERS_CSV);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    int id = Integer.parseInt(parts[0].trim());
                    User user = new User(
                            id,
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim(),
                            Boolean.parseBoolean(parts[5].trim())
                    );
                    users.add(user);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc file " + USERS_CSV, e);
        }
        userIdGenerator.set(maxId);
    }

    private void loadShows() {
        int maxId = 0;
        try (InputStream is = DataStore.class.getResourceAsStream(SHOWS_CSV)) {
            if (is == null) {
                throw new IllegalStateException("Không tìm thấy file dữ liệu: " + SHOWS_CSV);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                boolean isHeader = true;
                while ((line = reader.readLine()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(",", -1);
                    int id = Integer.parseInt(parts[0].trim());
                    MovieShow show = new MovieShow(
                            id,
                            parts[1].trim(),
                            parts[2].trim(),
                            Double.parseDouble(parts[3].trim()),
                            Integer.parseInt(parts[4].trim()),
                            parts[5].trim()
                    );
                    shows.add(show);
                    if (id > maxId) {
                        maxId = id;
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi đọc file " + SHOWS_CSV, e);
        }
        showIdGenerator.set(maxId);
    }

    public synchronized List<User> findAllUsers() {
        List<User> copy = new ArrayList<>();
        for (User u : users) {
            copy.add(copyUser(u));
        }
        return copy;
    }

    public synchronized User findUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username.trim())) {
                return copyUser(u);
            }
        }
        return null;
    }

    public synchronized User findUserByEmail(String email) {
        if (email == null) {
            return null;
        }
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return copyUser(u);
            }
        }
        return null;
    }

    public synchronized User saveUser(User user) {
        if (user.getId() <= 0) {
            User created = new User(
                    userIdGenerator.incrementAndGet(),
                    user.getUsername(),
                    user.getEmail(),
                    user.getPassword(),
                    user.getRole(),
                    user.isActive()
            );
            users.add(created);
            return copyUser(created);
        }
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId() == user.getId()) {
                User updated = copyUser(user);
                users.set(i, updated);
                return copyUser(updated);
            }
        }
        users.add(copyUser(user));
        return copyUser(user);
    }

    public synchronized List<MovieShow> findAllShows() {
        List<MovieShow> copy = new ArrayList<>();
        for (MovieShow s : shows) {
            copy.add(copyShow(s));
        }
        return copy;
    }

    public synchronized MovieShow findShowById(int id) {
        for (MovieShow s : shows) {
            if (s.getId() == id) {
                return copyShow(s);
            }
        }
        return null;
    }

    public synchronized MovieShow findShowByCode(String code) {
        if (code == null) {
            return null;
        }
        for (MovieShow s : shows) {
            if (s.getCode().equalsIgnoreCase(code.trim())) {
                return copyShow(s);
            }
        }
        return null;
    }

    public synchronized MovieShow saveShow(MovieShow show) {
        if (show.getId() <= 0) {
            MovieShow created = new MovieShow(
                    showIdGenerator.incrementAndGet(),
                    show.getCode(),
                    show.getTitle(),
                    show.getTicketPrice(),
                    show.getSeats(),
                    show.getGenre()
            );
            shows.add(created);
            return copyShow(created);
        }
        for (int i = 0; i < shows.size(); i++) {
            if (shows.get(i).getId() == show.getId()) {
                MovieShow updated = copyShow(show);
                shows.set(i, updated);
                return copyShow(updated);
            }
        }
        shows.add(copyShow(show));
        return copyShow(show);
    }

    public synchronized boolean deleteShowById(int id) {
        for (int i = 0; i < shows.size(); i++) {
            if (shows.get(i).getId() == id) {
                shows.remove(i);
                return true;
            }
        }
        return false;
    }

    private User copyUser(User u) {
        return new User(u.getId(), u.getUsername(), u.getEmail(), u.getPassword(), u.getRole(), u.isActive());
    }

    private MovieShow copyShow(MovieShow s) {
        return new MovieShow(s.getId(), s.getCode(), s.getTitle(), s.getTicketPrice(), s.getSeats(), s.getGenre());
    }
}
