package com.urbantech.smartcity360.servlet;

import com.urbantech.smartcity360.service.ZoneService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/zones")
public class ZoneServlet extends HttpServlet {
    private final ZoneService service = ZoneService.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        // Flash message: survive one redirect, then disappear (Post/Redirect/Get)
        req.setAttribute("flash", session.getAttribute("flash"));
        req.setAttribute("flashType", session.getAttribute("flashType"));
        session.removeAttribute("flash");
        session.removeAttribute("flashType");

        req.setAttribute("rows", service.rows());
        req.setAttribute("parents", service.parentOptions());
        req.getRequestDispatcher("/zones.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        String id = req.getParameter("id");
        String message, type = "success";
        try {
            message = switch (action == null ? "" : action) {
                case "shutdown" -> service.shutdown(id);
                case "restore"  -> service.restore(id);
                case "report"   -> { type = "info"; yield service.report(id); }
                case "remove"   -> service.remove(id);
                case "add"      -> service.add(req.getParameter("parentId"),
                                               req.getParameter("name"), req.getParameter("usage"));
                default -> throw new IllegalArgumentException("Unknown action");
            };
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
            type = "danger";
        }
        HttpSession session = req.getSession();
        session.setAttribute("flash", message);
        session.setAttribute("flashType", type);
        resp.sendRedirect(req.getContextPath() + "/zones");
    }
}
