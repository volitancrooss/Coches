/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.alexander.coches;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 *
 * @author Alumno
 */
public class AccesoDatos {
  private static final String URL = "jdbc:mysql://localhost:3306/DatosCoches";
  private static final String USER = "root";
  private static final String PASS = "root";
  private Connection conexion;
  
  
  public void abrirConexion() {
        try {
            conexion = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("Se ha Conectado a la BD 'DatosCoches' enhorabuena.");
        } catch (SQLException e) {
            System.err.println("[x] No se ha podido conectar a la BD!: " + e.getMessage());
        }
  }
  public void mostrarDatosCoches() {
        String sql = "SELECT Matricula, Marca, Precio, DNI FROM Coches ORDER BY Precio DESC";
        System.out.println("\n[*] Lista de Coches (Precio descendente:)");
        try (Statement st = conexion.createStatement(); 
             ResultSet rs = st.executeQuery(sql)) {
            
            while (rs.next()) {
                String matricula = rs.getString("Matricula");
                String marca = rs.getString("Marca");
                int precio = rs.getInt("Precio");
                String dni = rs.getString("DNI");
                System.out.printf("  - Matricula: %-8s | Marca: %-8s | Precio: %5d euros | DNI Propietario: %s%n", 
                                   matricula, marca, precio, dni);
            }
        } catch (SQLException e) {
            System.err.println("[x] Error al mostrar datos de coches: " + e.getMessage());
        }
  }
  public void modificarCoche(String matricula, int precio) {
        String sql = "UPDATE Coches SET Precio = ? WHERE Matricula = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, precio);
            ps.setString(2, matricula);
            
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.printf("El coche con matrícula %s  ha sido modificado. Nuevo precio: %d euros %n ", matricula, precio);
            } else {
                System.out.printf("No se pudo encontrar el coche con matrícula %s para modificar.%n", matricula);
            }
        } catch (SQLException e) {
            System.err.println("[x] Error al modificar el coche: " + e.getMessage());
        }
  }
  public void borrarCoche(String matricula) {
        
        String sql = "DELETE FROM Coches WHERE Matricula = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, matricula);
            
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.printf("El coche con matrícula %s borrado.%n", matricula);
            } else {
                System.out.printf("[x] No se encontró el coche con matrícula %s para borrarlo.%n", matricula);
            }
        } catch (SQLException e) {
            System.err.println("[x] Error al borrar coche: " + e.getMessage());
        }
  }
  private boolean existePropietario(String dni) throws SQLException {
        String sql = "SELECT DNI FROM Propietarios WHERE DNI = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); 
            }
        }
  }
  
  public void insertarCoche(String matricula, String marca, int precio, String dni) {
        try {
            if (!existePropietario(dni)) {
                System.err.printf("[x] Error en la inserción: El dni del propietario '%s' no existe en la tabla Propietarios.%n", dni);
                return;
            }
            
            String sql = "INSERT INTO Coches (Matricula, Marca, Precio, DNI) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                ps.setString(1, matricula);
                ps.setString(2, marca);
                ps.setInt(3, precio);
                ps.setString(4, dni);
                
                ps.executeUpdate();
                System.out.printf("El Coche %s (%s) fue insertado correctamente para el DNI %s.%n", marca, matricula, dni);
            }
        } catch (SQLException e) {
            
                System.err.println("[x] Error al insertar coche: " + e.getMessage());
        }
  }
  public void insertarPropietario(String dni, String nombre, int edad) {
        String sql = "INSERT INTO Propietarios (DNI, Nombre, Edad) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, dni);
            ps.setString(2, nombre);
            ps.setInt(3, edad);
            
            ps.executeUpdate();
            System.out.printf("El Propietario %s (%s) se ha insertado correctamente.%n", nombre, dni);
        } catch (SQLException e) {
            if (e.getSQLState().equals("23000")) { 
                System.err.printf("[x] Error al insertar propietario %s: El DNI %s ya existe (o hay un error de clave).%n", nombre, dni);
            } else {
                System.err.println("[x] Error al insertar propietario: " + e.getMessage());
            }
        }
    }
  public void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
                System.out.println("[!] Conexión cerrada.");
            }
        } catch (SQLException e) {
            System.err.println("[x] ERROR al cerrar la conexión: " + e.getMessage());
        }
    }
}
