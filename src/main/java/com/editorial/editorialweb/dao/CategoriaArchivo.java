package com.editorial.editorialweb.dao;

import com.editorial.editorialweb.beans.Categoria;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaArchivo {
    private static final String RUTA = "categorias.txt";

    public static List<Categoria> listarCategorias() {
        List<Categoria> lista = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(RUTA))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split("\\|");
                if (partes.length == 2) {
                    Categoria c = new Categoria();
                    c.setId(Integer.parseInt(partes[0]));
                    c.setNombre(partes[1]);
                    lista.add(c);
                }
            }
        } catch (IOException e) {
            System.out.println(">>> Archivo no encontrado, se creará al guardar.");
        }
        return lista;
    }

    public static void guardar(List<Categoria> lista) {
        System.out.println(">>> Intentando guardar en archivo: " + RUTA);
        try {
            File archivo = new File(RUTA);
            if (!archivo.exists()) {
                boolean creado = archivo.createNewFile();
                System.out.println(creado ? ">>> Archivo creado correctamente." : ">>> No se pudo crear el archivo.");
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo))) {
                for (Categoria c : lista) {
                    bw.write(c.getId() + "|" + c.getNombre());
                    bw.newLine();
                }
            }

            System.out.println(">>> Guardado exitoso. Total categorías: " + lista.size());
        } catch (IOException e) {
            System.out.println(">>> Error al guardar archivo: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
