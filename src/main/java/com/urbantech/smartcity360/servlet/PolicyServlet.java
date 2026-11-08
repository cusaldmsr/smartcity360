package com.urbantech.smartcity360.servlet;

import com.urbantech.smartcity360.interpreter.PolicyRule;
import com.urbantech.smartcity360.service.PolicyService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/policies")
public class PolicyServlet extends HttpServlet {
    private final PolicyService service = PolicyService.getInstance();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        req.setAttribute("flash", session.getAttribute("flash"));
        req.setAttribute("flashType", session.getAttribute("flashType"));
        session.removeAttribute("flash");
        session.removeAttribute("flashType");

        String rule = PolicyService.DEFAULT_RULE, context = PolicyService.DEFAULT_CONTEXT;
        String load = req.getParameter("load");
        if (load != null) {
            PolicyRule p = service.find(load);
            if (p != null) { rule = p.getRuleText(); context = p.getSampleContext(); }
        }
        req.setAttribute("rule", rule);
        req.setAttribute("context", context);
        show(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action") == null ? "" : req.getParameter("action");
        String rule = req.getParameter("rule"), context = req.getParameter("context");

        if (action.equals("evaluate") || action.equals("checkall")) {
            // No redirect here: we want to show the result of this exact input.
            req.setAttribute("rule", rule);
            req.setAttribute("context", context);
            try {
                if (action.equals("evaluate")) req.setAttribute("eval", service.evaluate(rule, context));
                else req.setAttribute("checkRows", service.checkAll(context));
            } catch (IllegalArgumentException e) {
                req.setAttribute("flash", e.getMessage());
                req.setAttribute("flashType", "danger");
            }
            show(req, resp);
            return;
        }

        String message, type = "success";
        try {
            message = switch (action) {
                case "save"   -> service.save(req.getParameter("name"), req.getParameter("ruleText"), req.getParameter("description"));
                case "delete" -> service.delete(req.getParameter("name"));
                default -> throw new IllegalArgumentException("Unknown action");
            };
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
            type = "danger";
        }
        HttpSession session = req.getSession();
        session.setAttribute("flash", message);
        session.setAttribute("flashType", type);
        resp.sendRedirect(req.getContextPath() + "/policies");
    }

    private void show(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("policies", service.list());
        req.getRequestDispatcher("/policies.jsp").forward(req, resp);
    }
}
