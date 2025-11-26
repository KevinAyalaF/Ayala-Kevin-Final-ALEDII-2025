/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Model.Dao;

import Model.Entity.Repuesto;

public interface RepuestoDAO {
    java.util.List<Repuesto> findAll();
    Repuesto findById(int id);
}
