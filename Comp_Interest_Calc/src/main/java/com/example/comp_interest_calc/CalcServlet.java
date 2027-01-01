package com.example.comp_interest_calc;

import java.io.*;
import java.util.logging.Logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import org.junit.platform.commons.logging.LoggerFactory;

/** Handles calculator form submissions and forwards results to the JSP view. */
@WebServlet(name = "CalcServlet", urlPatterns = "/Calculate")
public class CalcServlet extends HttpServlet {

    public void init() {
    }

    /** Renders the calculator view when the route is opened directly. */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        getServletContext()
                .getRequestDispatcher("/index.jsp")
                .forward(request, response);
    }

    /**
     * Is called when user Submits the FORM
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        // Read submitted form values.
        String principle = request.getParameter("principle");
        String interest = request.getParameter("interest");
        String years = request.getParameter("years");
        String perYear = request.getParameter("perYear");
        String history = request.getParameter("history");
        String delete = request.getParameter("delete");

        // Validate the required fields before calculating.
        if (Utils.checkInput(principle, interest, years, perYear)) {
            double compoundInterest = Utils.calculateInterest(principle, interest, years, perYear);
            request.setAttribute("compoundInterest", "Result: " + compoundInterest);
            retainInput(request, principle, interest, years, perYear);

            showHistory(request, history);
            deleteHistory(delete);
        }
        else {
            request.setAttribute("incomplete","Incomplete Form");
            retainInput(request, principle, interest, years, perYear);
        }

        // Forward the request and its result attributes to the view.
        getServletContext()
                .getRequestDispatcher("/index.jsp")
                .forward(request, response);
    }

    /** Preserves submitted values in request attributes for the next rendering. */
    protected void retainInput(HttpServletRequest request, String principle, String interest, String years, String perYear) throws ServletException, IOException{
        request.setAttribute("rPrinciple", principle);
        request.setAttribute("rInterest", interest);
        request.setAttribute("rYears", years);
        request.setAttribute("rPerYear", perYear);
    }

    /** Sets the view's history visibility flag based on the form checkbox. */
    protected void showHistory(HttpServletRequest request, String history) throws ServletException, IOException {
        // Shows Calculation History if the checkbox is checked
        if (history != null && history.equals("on")) {
            request.setAttribute("showHistory", true);  // Set an attribute to indicate history should be shown
        } else {
            request.setAttribute("showHistory", false); // Ensure history is not shown if checkbox is unchecked
        }
    }

    /** Clears stored calculation history when a delete parameter is supplied. */
    protected void deleteHistory(String delete) throws ServletException, IOException {

        if (delete != null) {
            HistoryItemRepo.clearHistory();
        }
    }

    /**
     * Clears calculation history when the servlet is destroyed.
     */
    public void destroy() {
        HistoryItemRepo.clearHistory();
    }
}
