package com.fca.desarrollo.unitarias.unitcrud.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fca.desarrollo.unitarias.unitcrud.dao.IDAOUsuario;
import com.fca.desarrollo.unitarias.unitcrud.dao.modelo.Usuario;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias con Mockito para UsuarioServicio")
public class UsuarioServicioTest {

    @Mock
    private IDAOUsuario dao;

    @InjectMocks
    private UsuarioServicio usuarioServicio;

    @Test
    @DisplayName("1. Crear un usuario - camino feliz")
    void crearUsuarioCaminoFeliz() {
        when(dao.findUserByEmail("ana@correo.com")).thenReturn(null);
        when(dao.save(any(Usuario.class))).thenReturn(10);

        Usuario resultado = usuarioServicio.createUser("Ana Lopez", "ana@correo.com", "clave12345");

        assertNotNull(resultado);
        assertEquals(10, resultado.getId());
        assertEquals("Ana Lopez", resultado.getNombre());
        assertEquals("ana@correo.com", resultado.getEmail());
        assertEquals("clave12345", resultado.getPassword());
        verify(dao).findUserByEmail("ana@correo.com");
        verify(dao).save(any(Usuario.class));
    }

    @Test
    @DisplayName("2. Crear usuario - con correo que ya existe - no feliz")
    void crearUsuarioCorreoExistenteNoFeliz() {
        Usuario existente = new Usuario("Ana Original", "ana@correo.com", "password12", 5);
        when(dao.findUserByEmail("ana@correo.com")).thenReturn(existente);

        Usuario resultado = usuarioServicio.createUser("Ana Nueva", "ana@correo.com", "otraClave99");

        assertSame(existente, resultado);
        verify(dao).findUserByEmail("ana@correo.com");
        verify(dao, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("3. Borrar usuario - camino feliz")
    void borrarUsuarioCaminoFeliz() {
        Usuario existente = new Usuario("Ana Lopez", "ana@correo.com", "clave1234", 1);
        when(dao.findById(1)).thenReturn(existente);
        when(dao.deleteById(1)).thenReturn(true);

        boolean resultado = usuarioServicio.deleteUser(1);

        assertTrue(resultado);
        verify(dao).findById(1);
        verify(dao).deleteById(1);
    }

    @Test
    @DisplayName("4. Borrar usuario - no feliz (no existe)")
    void borrarUsuarioNoFeliz() {
        when(dao.findById(99)).thenReturn(null);

        boolean resultado = usuarioServicio.deleteUser(99);

        assertFalse(resultado);
        verify(dao).findById(99);
        verify(dao, never()).deleteById(anyInt());
    }

    @Test
    @DisplayName("5. Actualizar password - camino feliz")
    void actualizarPasswordCaminoFeliz() {
        Usuario existente = new Usuario("Ana Lopez", "ana@correo.com", "claveAntigua", 1);
        Usuario cambios = new Usuario(null, "ana@correo.com", "claveNueva16", 1);

        when(dao.findById(1)).thenReturn(existente);
        when(dao.update(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = usuarioServicio.updateUser(cambios);

        assertNotNull(resultado);
        assertEquals("Ana Lopez", resultado.getNombre());
        assertEquals("claveNueva16", resultado.getPassword());
        verify(dao).findById(1);
        verify(dao).update(existente);
    }

    @Test
    @DisplayName("6. Actualizar password - no feliz (no existe)")
    void actualizarPasswordNoFeliz() {
        Usuario cambios = new Usuario("Ana Lopez", "ana@correo.com", "claveNueva16", 404);
        when(dao.findById(404)).thenReturn(null);

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioServicio.updateUser(cambios));

        assertEquals("No existe un usuario con id: 404", excepcion.getMessage());
        verify(dao).findById(404);
        verify(dao, never()).update(any(Usuario.class));
    }

    @Test
    @DisplayName("7. Buscar por email")
    void buscarPorEmail() {
        Usuario esperado = new Usuario("Ana Lopez", "ana@correo.com", "clave1234", 1);
        when(dao.findUserByEmail("ana@correo.com")).thenReturn(esperado);

        Usuario resultado = usuarioServicio.findUserByEmail("ana@correo.com");

        assertSame(esperado, resultado);
        verify(dao).findUserByEmail("ana@correo.com");
    }

    @Test
    @DisplayName("8. Buscar por id")
    void buscarPorId() {
        Usuario esperado = new Usuario("Luis Perez", "luis@correo.com", "clave5678", 2);
        when(dao.findById(2)).thenReturn(esperado);

        Usuario resultado = usuarioServicio.findUserById(2);

        assertSame(esperado, resultado);
        verify(dao).findById(2);
    }

    @Test
    @DisplayName("9. Buscar todos")
    void buscarTodos() {
        Usuario usuarioUno = new Usuario("Ana Lopez", "ana@correo.com", "clave1234", 1);
        Usuario usuarioDos = new Usuario("Luis Perez", "luis@correo.com", "clave5678", 2);
        when(dao.findAll()).thenReturn(Arrays.asList(usuarioUno, usuarioDos));

        List<Usuario> resultado = usuarioServicio.findAllUsers();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertSame(usuarioUno, resultado.get(0));
        assertSame(usuarioDos, resultado.get(1));
        verify(dao).findAll();
    }
}
