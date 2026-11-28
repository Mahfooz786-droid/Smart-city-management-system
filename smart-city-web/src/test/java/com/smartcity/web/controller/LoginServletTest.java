package com.smartcity.web.controller;

import com.smartcity.interfaces.AdminRepository;
import com.smartcity.model.Administrator;
import com.smartcity.security.PasswordHasher;
import com.smartcity.service.AdminAuthService;
import com.smartcity.util.SessionUser;
import com.smartcity.web.util.SessionUtil;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginServletTest {

    private static class Harness {
        final HttpServletRequest req = mock(HttpServletRequest.class);
        final HttpServletResponse resp = mock(HttpServletResponse.class);
        final HttpSession session = mock(HttpSession.class);
        final RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        final Map<String, Object> sessionAttrs = new HashMap<>();
        final Map<String, Object> reqAttrs = new HashMap<>();

        Harness() {
            when(req.getContextPath()).thenReturn("/smart-city-web");
            when(req.getSession()).thenReturn(session);
            when(req.getSession(false)).thenReturn(session);
            when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
            when(session.getAttribute(anyString())).thenAnswer(i -> sessionAttrs.get(i.getArgument(0)));
            doAnswer(i -> {
                sessionAttrs.put(i.getArgument(0), i.getArgument(1));
                return null;
            }).when(session).setAttribute(anyString(), any());
            doAnswer(i -> sessionAttrs.remove(i.getArgument(0)))
                    .when(session).removeAttribute(anyString());
            doAnswer(i -> {
                reqAttrs.put(i.getArgument(0), i.getArgument(1));
                return null;
            }).when(req).setAttribute(anyString(), any());
        }
    }

    @Test
    void get_issuesCsrfTokenAndForwardsToLoginJsp() throws Exception {
        Harness h = new Harness();
        new LoginServlet().doGet(h.req, h.resp);

        assertThat(h.reqAttrs.get("csrfToken")).isInstanceOf(String.class);
        verify(h.req).getRequestDispatcher("/WEB-INF/jsp/login.jsp");
        verify(h.dispatcher).forward(h.req, h.resp);
    }

    /** Stub repository so the servlet test needs no database. */
    private static AdminRepository adminRepositoryWith(String username, String password) {
        Administrator admin = new Administrator(1, username, "Administrator",
                username + "@smartcity.local", PasswordHasher.hash(password));
        return new AdminRepository() {
            @Override public Optional<Administrator> findByUsername(String u) {
                return username.equals(u) ? Optional.of(admin) : Optional.empty();
            }
            @Override public boolean existsAny() { return true; }
            @Override public void save(Administrator a) { throw new UnsupportedOperationException(); }
        };
    }

    private static LoginServlet servletWithAdmin(String username, String password) {
        AdminAuthService auth = new AdminAuthService(adminRepositoryWith(username, password));
        return new LoginServlet() {
            @Override protected AdminAuthService adminAuth() { return auth; }
        };
    }

    @Test
    void post_adminLoginSuccess_rotatesSessionAndRedirects() throws Exception {
        Harness h = new Harness();
        when(h.req.getParameter("role")).thenReturn("admin");
        when(h.req.getParameter("username")).thenReturn("root.admin");
        when(h.req.getParameter("password")).thenReturn("Adm1n!Bootstrap");

        servletWithAdmin("root.admin", "Adm1n!Bootstrap").doPost(h.req, h.resp);

        verify(h.req).changeSessionId();
        SessionUser user = (SessionUser) h.sessionAttrs.get(SessionUtil.SESSION_KEY);
        assertThat(user).isNotNull();
        assertThat(user.isAdmin()).isTrue();
        verify(h.resp).sendRedirect("/smart-city-web/citizens");
    }

    @Test
    void post_adminLoginFailure_rendersLoginJspWithError() throws Exception {
        Harness h = new Harness();
        when(h.req.getParameter("role")).thenReturn("admin");
        when(h.req.getParameter("username")).thenReturn("root.admin");
        when(h.req.getParameter("password")).thenReturn("wrongpass");

        servletWithAdmin("root.admin", "Adm1n!Bootstrap").doPost(h.req, h.resp);

        assertThat(h.reqAttrs.get("error")).isNotNull();
        verify(h.req).getRequestDispatcher("/WEB-INF/jsp/login.jsp");
        verify(h.dispatcher).forward(h.req, h.resp);
    }
}
