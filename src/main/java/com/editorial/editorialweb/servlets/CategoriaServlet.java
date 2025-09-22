package com.editorial.editorialweb.servlets;

import com.editorial.editorialweb.beans.Categoria;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import com.editorial.editorialweb.dao.CategoriaArchivo;

@WebServlet("/CategoriaServlet")
public class CategoriaServlet extends HttpServlet {

    // Simulación en memoria
    private static List<Categoria> categoriasSimuladas = CategoriaArchivo.listarCategorias();
    private static int contadorId = categoriasSimuladas.stream()
            .mapToInt(Categoria::getId)
            .max()
            .orElse(0) + 1;

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");

        if ("listar".equals(action)) {
            System.out.println(">>> Tamaño de lista de categorías: " + categoriasSimuladas.size());
            request.setAttribute("categorias", categoriasSimuladas);
            request.getRequestDispatcher("/categoria/listar.jsp").forward(request, response);

        } else if ("editar".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            Categoria categoria = null;
            for (Categoria c : categoriasSimuladas) {
                if (c.getId() == id) {
                    categoria = c;
                    break;
                }
            }
            request.setAttribute("categoria", categoria);
            request.getRequestDispatcher("/categoria/formulario.jsp").forward(request, response);

        } else if ("eliminar".equals(action)) {
            int id = Integer.parseInt(request.getParameter("id"));
            categoriasSimuladas.removeIf(c -> c.getId() == id);
            CategoriaArchivo.guardar(categoriasSimuladas);
            response.sendRedirect("CategoriaServlet?action=listar");

        } else if ("nuevo".equals(action)) {
            request.setAttribute("categoria", new Categoria());
            request.getRequestDispatcher("/categoria/formulario.jsp").forward(request, response);

        } else {
            response.sendRedirect("CategoriaServlet?action=listar");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        System.out.println(">>> doPost ejecutado con nombre: " + request.getParameter("nombre"));

        String idStr = request.getParameter("id");
        String nombre = request.getParameter("nombre");

        if (nombre == null || nombre.trim().isEmpty()) {
            request.setAttribute("error", "El nombre es obligatorio.");
            Categoria categoria = new Categoria();
            categoria.setNombre(nombre);
            request.setAttribute("categoria", categoria);
            request.getRequestDispatcher("/categoria/formulario.jsp").forward(request, response);
            return;
        }

        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);

        if (idStr == null || idStr.isEmpty()) {
            categoria.setId(contadorId++);
            categoriasSimuladas.add(categoria);

            System.out.println(">>> Categoría agregada: " + categoria.getId() + " - " + categoria.getNombre());
            System.out.println(">>> Total en lista antes de guardar: " + categoriasSimuladas.size());
        } else {
            int id = Integer.parseInt(idStr);
            categoria.setId(id);
            for (int i = 0; i < categoriasSimuladas.size(); i++) {
                if (categoriasSimuladas.get(i).getId() == id) {
                    categoriasSimuladas.set(i, categoria);
                    break;
                }
            }
        }

        CategoriaArchivo.guardar(categoriasSimuladas);
        response.sendRedirect("CategoriaServlet?action=listar");
    }
}