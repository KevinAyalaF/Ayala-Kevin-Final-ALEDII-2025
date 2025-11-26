/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model.Dao;

import Model.Entity.Vehiculo;

public interface VehiculoDAO {
    void insert (Vehiculo v);
    void update (Vehiculo v);
    void delete (String dominio);
    java.util.List<Vehiculo> findAll();
    boolean exists(String dominio);
}
