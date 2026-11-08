package com.urbantech.smartcity360.servlet;

import com.urbantech.smartcity360.service.StreetLightService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/streetlights")
public class StreetLightServlet extends HttpServlet {
    private final StreetLightService service = StreetLightService.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        req.setAttribute("flash", session.getAttribute("flash"));
        req.setAttribute("flashType", session.getAttribute("flashType"));
        session.removeAttribute("flash");
        session.removeAttribute("flashType");

        req.setAttribute("cmp", service.getLast());
        req.setAttribute("types", service.typeRows());
        req.setAttribute("sample", service.sample(10));
        req.setAttribute("fleetSize", service.fleetSize());
        req.setAttribute("lit", service.litCount());
        req.setAttribute("maxLights", StreetLightService.MAX_LIGHTS);
        req.getRequestDispatcher("/streetlights.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String action = req.getParameter("action");
        String message, type = "success";
        try {
            switch (action == null ? "" : action) {
                case "generate" -> {
                    int n;
                    try { n = Integer.parseInt(req.getParameter("count").trim()); }
                    catch (Exception e) { throw new IllegalArgumentException("Enter a whole number of lights"); }
                    var c = service.generate(n, req.getParameter("compare") != null);
                    message = "Generated " + c.getLights() + " lights sharing " + c.getTypes() + " type objects.";
                }
                case "allOn"  -> message = service.switchAll(true);
                case "allOff" -> message = service.switchAll(false);
                default -> throw new IllegalArgumentException("Unknown action");
            }
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
            type = "danger";
        }
        HttpSession session = req.getSession();
        session.setAttribute("flash", message);
        session.setAttribute("flashType", type);
        resp.sendRedirect(req.getContextPath() + "/streetlights");
    }
}
