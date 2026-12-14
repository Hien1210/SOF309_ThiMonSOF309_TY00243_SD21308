package com.demo.servlet;

import com.demo.model.MovieShow;
import com.demo.service.ShowService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

public class ShowServlet extends HttpServlet {
    private final ShowService showService;

    public ShowServlet() {
        this(new ShowService());
    }

    public ShowServlet(ShowService showService) {
        this.showService = showService;
    }

    private boolean isAuthenticated(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null && session.getAttribute("currentUser") != null;
    }

    @Override
    public void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        String keyword = req.getParameter("keyword");
        List<MovieShow> shows = (keyword == null || keyword.trim().isEmpty())
                ? showService.findAll()
                : showService.search(keyword);
        req.setAttribute("shows", shows);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/shows.jsp").forward(req, resp);
    }

    @Override
    public void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");
        try {
            if ("delete".equalsIgnoreCase(action)) {
                int id = Integer.parseInt(req.getParameter("id"));
                showService.delete(id);
                req.setAttribute("success", "Đã xóa suất chiếu thành công");
            } else {
                String idParam = req.getParameter("id");
                String code = req.getParameter("code");
                String title = req.getParameter("title");
                String genre = req.getParameter("genre");

                double ticketPrice;
                int seats;
                try {
                    ticketPrice = Double.parseDouble(req.getParameter("ticketPrice"));
                    seats = Integer.parseInt(req.getParameter("seats"));
                } catch (NumberFormatException | NullPointerException e) {
                    throw new IllegalArgumentException("Giá vé và số ghế phải là số hợp lệ");
                }

                if (idParam == null || idParam.trim().isEmpty()) {
                    showService.create(code, title, ticketPrice, seats, genre);
                    req.setAttribute("success", "Thêm suất chiếu mới thành công");
                } else {
                    int id = Integer.parseInt(idParam.trim());
                    showService.update(id, code, title, ticketPrice, seats, genre);
                    req.setAttribute("success", "Cập nhật suất chiếu thành công");
                }
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }

        req.setAttribute("shows", showService.findAll());
        req.getRequestDispatcher("/WEB-INF/views/shows.jsp").forward(req, resp);
    }
}
