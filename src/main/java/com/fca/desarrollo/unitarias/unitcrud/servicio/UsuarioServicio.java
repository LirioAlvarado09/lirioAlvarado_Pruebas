package com.fca.desarrollo.unitarias.unitcrud.servicio;

import java.util.ArrayList;
import java.util.List;

import com.fca.desarrollo.unitarias.unitcrud.dao.IDAOUsuario;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;

public class UsuarioServicio {

    private IDAOUsuario dao;

    public UsuarioServicio(IDAOUsuario dao) {
        this.dao = dao;
    }

    public Usuario createUser(String name, String email, String password) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }

        if (email == null || !email.contains("@")) {
            return null;
        }

        if (password == null || password.length() < 8 || password.length() > 16) {
            return null;
        }

        Usuario existente = dao.findUserByEmail(email);
        if (existente != null) {
            return existente;
        }

        Usuario user = new Usuario(name, email, password);
        int id = dao.save(user);
        user.setId(id);
        return user;
    }

    public List<Usuario> findAllUsers() {
        List<Usuario> users = dao.findAll();
        return users != null ? users : new ArrayList<>();
    }

    public Usuario findUserByEmail(String email) {
        return dao.findUserByEmail(email);
    }

    public Usuario findUserById(int id) {
        return dao.findById(id);
    }

    public Usuario updateUser(Usuario user) {
        Usuario userOld = dao.findById(user.getId());

        if (userOld == null) {
            throw new IllegalArgumentException(
                    "No existe un usuario con id: " + user.getId());
        }

        if (user.getNombre() != null && !user.getNombre().trim().isEmpty()) {
            userOld.setNombre(user.getNombre());
        }

        if (user.getPassword() != null
                && user.getPassword().length() >= 8
                && user.getPassword().length() <= 16) {
            userOld.setPassword(user.getPassword());
        }

        return dao.update(userOld);
    }

    public boolean deleteUser(int id) {
        Usuario user = dao.findById(id);
        if (user == null) {
            return false;
        }
        return dao.deleteById(id);
    }
}
