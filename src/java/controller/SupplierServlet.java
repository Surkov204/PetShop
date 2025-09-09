/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import model.Supplier;
import service.ISupplierService;
import service.SupplierService;

/**
 *
 * @author ASUS
 */
@WebServlet(name = "SupplierServlet", urlPatterns = {"/admin/SupplierServlet"})
public class SupplierServlet extends HttpServlet {

    private ISupplierService supplierService;

    @Override
    public void init() throws ServletException {
        supplierService = new SupplierService();
    }

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet SupplierServlet</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet SupplierServlet at " + request.getContextPath() + "</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        switch (action) {
            case "list":
                showAllSuppliers(request, response);
                break;

            case "search":
                searchSupplier(request, response);
                break;

            case "edit":
                editSupplier(request, response);
                break;

            case "delete":
                deleteSupplier(request, response);
                break;

            default:
                response.sendRedirect("SupplierServlet?action=list");
        }
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        switch (action) {
            case "create":
                createSupplier(request, response);
                break;
            case "edit":
                updateSupplier(request, response);
                break;
            default:
                response.sendRedirect("SupplierServlet?action=list");
        }
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

    private void showAllSuppliers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Supplier> suppliers = supplierService.getAllSuppliers();
        request.setAttribute("suppliers", suppliers);
        request.getRequestDispatcher("/admin/manage-supplier.jsp").forward(request, response);
    }

    private void searchSupplier(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("keyword");
        List<Supplier> results = supplierService.searchByKeyword(keyword);
        request.setAttribute("suppliers", results);
        request.getRequestDispatcher("/admin/manage-supplier.jsp").forward(request, response);
    }

    private void createSupplier(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String nameCompany = request.getParameter("nameCompany");
        String address = request.getParameter("address");
        String phone = request.getParameter("phone");

        Supplier s = new Supplier(0, nameCompany, address, phone);
        supplierService.insertSupplier(s);

        response.sendRedirect("SupplierServlet?action=list");
    }

    private void updateSupplier(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Integer.parseInt(request.getParameter("supplierId"));
        String nameCompany = request.getParameter("nameCompany");
        String address = request.getParameter("address");
        String phone = request.getParameter("phone");

        Supplier s = new Supplier(id, nameCompany, address, phone);
        supplierService.updateSupplier(s);

        response.sendRedirect("SupplierServlet?action=list");
    }
    private void editSupplier(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
    int id = Integer.parseInt(request.getParameter("id"));
    Supplier s = supplierService.getSupplierById(id);

    if (s != null) {
        request.setAttribute("supplier", s);
        request.getRequestDispatcher("/admin/edit-supplier.jsp").forward(request, response);
    } else {
        response.sendRedirect("SupplierServlet?action=list");
    }
}

    private void deleteSupplier(HttpServletRequest request, HttpServletResponse response)
        throws IOException {
    int id = Integer.parseInt(request.getParameter("id"));
    supplierService.deleteSupplier(id);

    response.sendRedirect("SupplierServlet?action=list");
}


}
