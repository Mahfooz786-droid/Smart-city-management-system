package com.smartcity.web.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CSRFUtilTest {

    private HttpServletRequest mockRequestWithSession() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpSession session = mock(HttpSession.class);
        Map<String, Object> attrs = new HashMap<>();

        when(req.getSession()).thenReturn(session);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(anyString())).thenAnswer(inv -> attrs.get(inv.getArgument(0)));
        doAnswer(inv -> {
            attrs.put(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(session).setAttribute(anyString(), any());
        return req;
    }

    @Test
    void issue_generatesNonEmptyTokenAndStoresInSession() {
        HttpServletRequest req = mockRequestWithSession();
        String token = CSRFUtil.issue(req);

        assertThat(token).isNotBlank();
        assertThat(CSRFUtil.current(req)).isEqualTo(token);
    }

    @Test
    void verify_returnsTrueWhenTokenMatches() {
        HttpServletRequest req = mockRequestWithSession();
        String token = CSRFUtil.issue(req);

        assertThat(CSRFUtil.verify(req, token)).isTrue();
    }

    @Test
    void verify_rejectsMismatchOrNullOrEmpty() {
        HttpServletRequest req = mockRequestWithSession();
        CSRFUtil.issue(req);

        assertThat(CSRFUtil.verify(req, "wrong-token")).isFalse();
        assertThat(CSRFUtil.verify(req, "")).isFalse();
        assertThat(CSRFUtil.verify(req, null)).isFalse();
    }

    @Test
    void verify_rejectsWhenSessionHasNoToken() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getSession(false)).thenReturn(null);

        assertThat(CSRFUtil.verify(req, "any-token")).isFalse();
    }
}
