/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.alexander.coches;

/**
 *
 * @author Alumno
 */
public class PruebaAccesoDatos {
  public static void main(String[] args) {
    AccesoDatos acceso = new AccesoDatos();
    acceso.abrirConexion();
    acceso.mostrarDatosCoches();
    acceso.insertarPropietario("2D", "Fernando", 25);
    acceso.modificarCoche("MA-1111", 6000);
    acceso.insertarCoche("CC-5555", "Renault", 7250, "2D");
    acceso.borrarCoche("MA-2222");
    acceso.cerrarConexion();

  }
}
