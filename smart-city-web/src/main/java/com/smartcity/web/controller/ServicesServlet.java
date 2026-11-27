package com.smartcity.web.controller;

import com.smartcity.exception.SmartCityException;
import com.smartcity.model.CityService;
import com.smartcity.web.util.CSRFUtil;
import com.smartcity.web.util.SessionUtil;
import com.smartcity.web.util.WebContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/** GET /services — list the city services catalog (available to any authenticated user). */
public class ServicesServlet extends HttpServlet {

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<CityService> services = WebContext.services().cityServiceService().getAllServices();
            long activeCount = services.stream()
                    .filter(s -> s.getStatus() == CityService.Availability.ACTIVE).count();
            req.setAttribute("services", services);
            req.setAttribute("activeCount", activeCount);
            req.setAttribute("maintenanceCount", services.size() - activeCount);
            req.setAttribute("user", SessionUtil.get(req));
            req.setAttribute("activeNav", "services");
            req.setAttribute("csrfToken", CSRFUtil.issue(req));
            req.getRequestDispatcher("/WEB-INF/jsp/services.jsp").forward(req, resp);
        } catch (SmartCityException ex) {
            req.setAttribute("error", ex.getMessage());
            req.getRequestDispatcher("/WEB-INF/jsp/error.jsp").forward(req, resp);
        }
    }
}
