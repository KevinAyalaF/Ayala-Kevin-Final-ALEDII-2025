/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Service;

import Model.Dao.UsuarioDAO;
import Model.Entity.Usuario;

public class AuthService {
    private final UsuarioDAO dao = new UsuarioDAO();
    
    public Usuario login(String username, String password) throws Exception {
        if (username.isBlank() || password.isBlank()){
            throw new Exception ("Debe ingresar usuario y contraseña, para continuar");
        }
        
        Usuario u = dao.buscarPorUsername(username);
        if (u==null) throw new Exception ("Usuario o contraseña incorrectos");
        if (!u.getPassword().equals(password)) throw new Exception ("Usuario o Contraseña incorrectos");
        return u;
    }
    
}
