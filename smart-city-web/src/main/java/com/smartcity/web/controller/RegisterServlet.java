package com.smartcity.web.controller;

import com.smartcity.exception.SmartCityException;
import com.smartcity.web.util.CSRFUtil;
import com.smartcity.web.util.SessionUtil;
import com.smartcity.web.util.WebContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Public self-registration endpoint for new citizens.
 *
 * <p>GET  /register -> renders the citizen registration form with CSRF token
 * <p>POST /register -> validates fields via {@link com.smartcity.service.CitizenService#addCitizen},
 *                      hashes password with BCrypt, and redirects to /login?role=citizen
 */
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("csrfToken", CSRFUtil.issue(req));
        req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String name     = param(req, "name");
        String email    = param(req, "email");
        String phone    = param(req, "phone");
        String password = req.getParameter("password");
        String address  = param(req, "address");

        try {
            WebContext.services().citizenService().addCitizen(name, email, phone, password, address);
            SessionUtil.setFlashSuccess(req, "Account created for " + email + ". Please sign in.");
            resp.sendRedirect(req.getContextPath() + "/login?role=citizen");
        } catch (SmartCityException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("name", name);
            req.setAttribute("email", email);
            req.setAttribute("phone", phone);
            req.setAttribute("address", address);
            req.setAttribute("csrfToken", CSRFUtil.issue(req));
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
        }
    }

    private static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
