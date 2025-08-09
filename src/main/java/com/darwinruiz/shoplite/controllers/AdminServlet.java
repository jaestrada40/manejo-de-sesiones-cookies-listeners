package com.darwinruiz.shoplite.controllers;

import com.darwinruiz.shoplite.models.Product;
import com.darwinruiz.shoplite.repositories.ProductRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Requisito (POST): validar y crear un nuevo producto en memoria y redirigir a /home.
 */
@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private final ProductRepository repo = new ProductRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            req.getRequestDispatcher("/admin.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String name = req.getParameter("name");
        String priceParam = req.getParameter("price");

        double price;
        boolean valido = name != null && !name.trim().isEmpty();
        try {
            price = Double.parseDouble(priceParam);
            valido = valido && price > 0.0d;
        } catch (Exception e) {
            price = 0.0d;
            valido = false;
        }

        if (!valido) {
            resp.sendRedirect(req.getContextPath() + "/admin?err=1");
            return;
        }

        long id = repo.nextId();
        Product p = new Product(id, name.trim(), price);
        repo.add(p);

        resp.sendRedirect(req.getContextPath() + "/home");
    }
}