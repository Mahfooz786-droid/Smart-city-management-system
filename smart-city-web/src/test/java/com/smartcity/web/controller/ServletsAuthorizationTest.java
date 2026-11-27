package com.smartcity.web.controller;

import com.smartcity.util.SessionUser;
import com.smartcity.web.filter.AuthFilter;
import com.smartcity.web.filter.CSRFFilter;
import com.smartcity.web.util.CSRFUtil;
import com.smartcity.web.util.SessionUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ServletsAuthorizationTest {

    private HttpServletRequest requestWithUser(SessionUser user) {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        when(req.getSession(false)).thenReturn(session);
        when(req.getSession()).thenReturn(session);
        when(session.getAttribute(SessionUtil.SESSION_KEY)).thenReturn(user);
        return req;
    }

    @Test
    void citizensServlet_forbidsCitizenRole() throws Exception {
        HttpServletRequest req = requestWithUser(new SessionUser(1, "Aarav", SessionUser.Role.CITIZEN));
        HttpServletResponse resp = mock(HttpServletResponse.class);

        new CitizensServlet().doGet(req, resp);
        verify(resp).sendError(eq(HttpServletResponse.SC_FORBIDDEN), anyString());
    }

    @Test
    void complaintStatusServlet_forbidsCitizenRole() throws Exception {
        HttpServletRequest req = requestWithUser(new SessionUser(1, "Aarav", SessionUser.Role.CITIZEN));
        HttpServletResponse resp = mock(HttpServletResponse.class);

        new ComplaintStatusServlet().doPost(req, resp);
        verify(resp).sendError(eq(HttpServletResponse.SC_FORBIDDEN), anyString());
    }

    @Test
    void complaintsServlet_forbidsAdminFilingComplaint() throws Exception {
        HttpServletRequest req = requestWithUser(new SessionUser(0, "Administrator", SessionUser.Role.ADMIN));
        HttpServletResponse resp = mock(HttpServletResponse.class);

        new ComplaintsServlet().doPost(req, resp);
        verify(resp).sendError(eq(HttpServletResponse.SC_FORBIDDEN), anyString());
    }

    @Test
    void feedbackServlet_forbidsAdminSubmittingFeedback() throws Exception {
        HttpServletRequest req = requestWithUser(new SessionUser(0, "Administrator", SessionUser.Role.ADMIN));
        HttpServletResponse resp = mock(HttpServletResponse.class);

        new FeedbackServlet().doPost(req, resp);
        verify(resp).sendError(eq(HttpServletResponse.SC_FORBIDDEN), anyString());
    }

    @Test
    void authFilter_redirectsUnauthenticatedRequestsToLogin() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getSession(false)).thenReturn(null);
        when(req.getSession()).thenReturn(session);
        when(req.getRequestURI()).thenReturn("/smart-city-web/complaints");
        when(req.getContextPath()).thenReturn("/smart-city-web");

        new AuthFilter().doFilter(req, resp, chain);

        verify(resp).sendRedirect("/smart-city-web/login");
        verify(chain, never()).doFilter(req, resp);
    }

    @Test
    void csrfFilter_blocksPostWithoutValidToken() throws Exception {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse resp = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getMethod()).thenReturn("POST");
        when(req.getParameter(CSRFUtil.FORM_FIELD)).thenReturn("invalid");
        when(req.getSession(false)).thenReturn(null);

        new CSRFFilter().doFilter(req, resp, chain);

        verify(resp).sendError(eq(HttpServletResponse.SC_FORBIDDEN), anyString());
        verify(chain, never()).doFilter(req, resp);
    }
}
