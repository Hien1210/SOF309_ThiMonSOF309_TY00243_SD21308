package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.service.ShowService;
import com.demo.servlet.LoginServlet;
import com.demo.servlet.LogoutServlet;
import com.demo.servlet.RegisterServlet;
import com.demo.servlet.ShowServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ServletTestNG {
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private AuthService authService;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        authService = mock(AuthService.class);
        when(request.getContextPath()).thenReturn("");
    }

    @Test(groups = "smoke", description = "TC_NG_01 - unauthenticated GET /login forwards to JSP")
    public void tcNg01LoginPageWithoutSession() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        new LoginServlet(authService).doGet(request, response);

        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = "regression", description = "TC_NG_02 - logged-in GET /login redirects to shows")
    public void tcNg02LoginPageWithSession() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true));
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        new LoginServlet(authService).doGet(request, response);

        verify(response).sendRedirect("/shows");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = "smoke", description = "TC_NG_03 - successful POST /login stores user in session")
    public void tcNg03SuccessfulLogin() throws Exception {
        User user = new User(1, "admin", "admin@cinema.local", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(user);
        when(request.getSession(true)).thenReturn(session);

        new LoginServlet(authService).doPost(request, response);

        verify(session).setAttribute("currentUser", user);
        verify(response).sendRedirect("/shows");
    }

    @Test(groups = "regression", description = "TC_NG_04 - invalid POST /login shows error")
    public void tcNg04InvalidLogin() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Sai123");
        when(authService.login("admin", "Sai123")).thenReturn(null);
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        new LoginServlet(authService).doPost(request, response);

        verify(request).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(request, response);
        verify(request, never()).getSession(true);
    }

    @Test(groups = "smoke", description = "TC_NG_05 - successful POST /register shows login JSP")
    public void tcNg05SuccessfulRegistration() throws Exception {
        User user = new User(4, "newuser", "new@cinema.local", "Abc123", "USER", true);
        stubRegistrationParameters("newuser", "new@cinema.local", "Abc123", "Abc123");
        when(authService.register("newuser", "new@cinema.local", "Abc123", "Abc123")).thenReturn(user);
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        new RegisterServlet(authService).doPost(request, response);

        verify(request).setAttribute(eq("success"), anyString());
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = "regression", description = "TC_NG_06 - duplicate username preserves form input")
    public void tcNg06DuplicateUsername() throws Exception {
        stubRegistrationParameters("ADMIN", "new@cinema.local", "Abc123", "Abc123");
        when(authService.register("ADMIN", "new@cinema.local", "Abc123", "Abc123"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập đã tồn tại"));
        when(request.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);

        new RegisterServlet(authService).doPost(request, response);

        verify(request).setAttribute("error", "Tên đăng nhập đã tồn tại");
        verify(request).setAttribute("username", "ADMIN");
        verify(request).setAttribute("email", "new@cinema.local");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = "smoke", description = "TC_NG_07 - GET /logout invalidates session")
    public void tcNg07Logout() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        new LogoutServlet(authService).doGet(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect("/login");
    }

    @Test(groups = "regression", description = "TC_NG_08 - unauthenticated GET /shows does not read data")
    public void tcNg08ShowsRequireLogin() throws Exception {
        ShowService showService = mock(ShowService.class);
        when(request.getSession(false)).thenReturn(null);

        new ShowServlet(showService).doGet(request, response);

        verify(response).sendRedirect("/login");
        verifyNoInteractions(showService);
    }

    private void stubRegistrationParameters(String username, String email, String password, String confirmation) {
        when(request.getParameter("username")).thenReturn(username);
        when(request.getParameter("email")).thenReturn(email);
        when(request.getParameter("password")).thenReturn(password);
        when(request.getParameter("confirmPassword")).thenReturn(confirmation);
    }
}
