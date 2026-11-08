package com.urbantech.smartcity360.servlet;

import com.urbantech.smartcity360.chain.Complaint;
import com.urbantech.smartcity360.service.ComplaintService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/complaints")
public class ComplaintServlet extends HttpServlet {
    private final ComplaintService service = ComplaintService.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        req.setAttribute("flash", session.getAttribute("flash"));
        req.setAttribute("flashType", session.getAttribute("flashType"));
        session.removeAttribute("flash");
        session.removeAttribute("flashType");

        req.setAttribute("complaints", service.newestFirst());
        req.setAttribute("chain", service.chainDescription());
        req.setAttribute("stats", service.stats());
        req.setAttribute("localEnabled", service.isLocalEnabled());
        req.setAttribute("supervisorEnabled", service.isSupervisorEnabled());
        req.setAttribute("managerEnabled", service.isManagerEnabled());
        req.getRequestDispatcher("/complaints.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        String message, type = "success";
        try {
            if ("config".equals(action)) {
                service.configure(req.getParameter("local") != null,
                                  req.getParameter("supervisor") != null,
                                  req.getParameter("manager") != null);
                message = "Escalation path updated: " + service.chainDescription();
                type = "info";
            } else {
                Complaint c = service.submit(req.getParameter("resident"), req.getParameter("category"),
                        req.getParameter("description"), req.getParameter("severity"));
                message = "Complaint #" + c.getId() + " " + c.getStatus()
                        + (c.getStatus().name().equals("RESOLVED") ? " by " + c.getResolvedBy() : "") + ".";
                if (c.getStatus().name().equals("UNHANDLED")) type = "danger";
            }
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
            type = "danger";
        }
        HttpSession session = req.getSession();
        session.setAttribute("flash", message);
        session.setAttribute("flashType", type);
        resp.sendRedirect(req.getContextPath() + "/complaints");
    }
}
