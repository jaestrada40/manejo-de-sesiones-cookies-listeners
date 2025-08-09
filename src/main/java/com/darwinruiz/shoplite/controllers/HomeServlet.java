package com.darwinruiz.shoplite.controllers;

import com.darwinruiz.shoplite.models.Product;
import com.darwinruiz.shoplite.repositories.ProductRepository;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private final ProductRepository repo = new ProductRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Product> all = repo.findAll();

        // Paginación básica por query string (?page, ?size)
        int total = all.size();
        int page = 1;
        int size = 10;
        try {
            String pageParam = req.getParameter("page");
            String sizeParam = req.getParameter("size");
            if (pageParam != null) page = Math.max(1, Integer.parseInt(pageParam));
            if (sizeParam != null) size = Math.max(1, Integer.parseInt(sizeParam));
        } catch (NumberFormatException ignored) { }

        int fromIndex = Math.max(0, (page - 1) * size);
        int toIndex = Math.min(total, fromIndex + size);
        if (fromIndex >= total) {
            
            page = Math.max(1, (int) Math.ceil(total / (double) size));
            fromIndex = Math.max(0, (page - 1) * size);
            toIndex = Math.min(total, fromIndex + size);
        }

        List<Product> items = all.subList(fromIndex, toIndex);
        req.setAttribute("items", items);
        req.setAttribute("page", page);
        req.setAttribute("size", size);
        req.setAttribute("total", total);

        try {
            req.getRequestDispatcher("/home.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }
}
