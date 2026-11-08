package com.urbantech.smartcity360.servlet;

import com.urbantech.smartcity360.service.EnergyStreamService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/energy")
public class EnergyServlet extends HttpServlet {
    private final EnergyStreamService service = new EnergyStreamService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/energy.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String meterId = trim(req.getParameter("meterId"), "MTR-001");
        String reading = trim(req.getParameter("reading"), "0");

        boolean compress = req.getParameter("compress") != null;
        boolean encrypt  = req.getParameter("encrypt") != null;
        boolean auth     = req.getParameter("authenticate") != null;

        req.setAttribute("meterId", meterId);
        req.setAttribute("reading", reading);
        req.setAttribute("compress", compress);
        req.setAttribute("encrypt", encrypt);
        req.setAttribute("authenticate", auth);
        req.setAttribute("result", service.run(meterId, reading, compress, encrypt, auth));
        req.getRequestDispatcher("/energy.jsp").forward(req, resp);
    }

    private static String trim(String s, String fallback) {
        return (s == null || s.isBlank()) ? fallback : s.trim();
    }
}
