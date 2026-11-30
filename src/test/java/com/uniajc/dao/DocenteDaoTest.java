package com.uniajc.dao;

import com.uniajc.db.ConexionDatabase;
import com.uniajc.db.DBDePrueba;
import com.uniajc.modelo.Docente;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocenteDaoTest {

    private DocenteDao docenteDao;

    @BeforeEach
    void preparar() {
        DBDePrueba.preparar();
        docenteDao = new DocenteDao();
    }

    @AfterEach
    void limpiar() {
        DBDePrueba.limpiar();
    }

    @Test
    @DisplayName("guardar() inserta un docente en la base de datos")
    void guardarInsertaUnDocenteEnLaBaseDeDatos() {
        docenteDao.guardar(new Docente("Carlos Pérez", "Bases de Datos"));

        List<Docente> docentes = docenteDao.obtenerTodos();
        assertEquals(1, docentes.size());
        assertEquals("Carlos Pérez", docentes.get(0).getNombre());
        assertEquals("Bases de Datos", docentes.get(0).getEspecialidad());
    }

    @Test
    @DisplayName("obtenerTodos() retorna una lista vacía cuando no hay docentes")
    void obtenerTodosRetornaUnaListaVaciaCuandoNoHayDocentes() {
        List<Docente> docentes = docenteDao.obtenerTodos();
        assertTrue(docentes.isEmpty());
    }

    @Test
    @DisplayName("obtenerTodos() retorna todos los docentes registrados")
    void obtenerTodosRetornaTodosLosDocentesRegistrados() {
        docenteDao.guardar(new Docente("Carlos Pérez", "Bases de Datos"));
        docenteDao.guardar(new Docente("Ana Gómez", "Programación"));

        List<Docente> docentes = docenteDao.obtenerTodos();
        assertEquals(2, docentes.size());
    }

    @Test
    @DisplayName("buscarPorId() retorna el docente cuando el id existe")
    void buscarPorIdRetornaElDocenteCuandoElIdExiste() {
        docenteDao.guardar(new Docente("Carlos Pérez", "Bases de Datos"));

        Optional<Docente> resultado = docenteDao.buscarPorId(1);
        assertTrue(resultado.isPresent());
        assertEquals("Carlos Pérez", resultado.get().getNombre());
        assertEquals("Bases de Datos", resultado.get().getEspecialidad());
    }

    @Test
    @DisplayName("buscarPorId() retorna Optional vacío cuando el id no existe")
    void buscarPorIdRetornaOptionalVacioCuandoElIdNoExiste() {
        Optional<Docente> resultado = docenteDao.buscarPorId(999);
        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("actualizar() modifica los datos de un docente existente")
    void actualizarModificaLosDatosDeUnDocenteExistente() {
        docenteDao.guardar(new Docente("Carlos Pérez", "Bases de Datos"));

        Docente actualizado = new Docente(1, "Carlos Alberto Pérez", "Arquitectura de Software");
        docenteDao.actualizar(actualizado);

        Optional<Docente> resultado = docenteDao.buscarPorId(1);
        assertTrue(resultado.isPresent());
        assertEquals("Carlos Alberto Pérez", resultado.get().getNombre());
        assertEquals("Arquitectura de Software", resultado.get().getEspecialidad());
    }

    @Test
    @DisplayName("actualizar() lanza RuntimeException cuando el id del docente no existe")
    void actualizarLanzaRuntimeExceptionCuandoElIdDelDocenteNoExiste() {
        Docente inexistente = new Docente(999, "Nadie", "Ninguna");
        assertThrows(RuntimeException.class, () -> docenteDao.actualizar(inexistente));
    }

    @Test
    @DisplayName("eliminar() borra un docente existente")
    void eliminarBorraUnDocenteExistente() {
        docenteDao.guardar(new Docente("Carlos Pérez", "Bases de Datos"));

        docenteDao.eliminar(1);

        assertTrue(docenteDao.buscarPorId(1).isEmpty());
    }

    @Test
    @DisplayName("eliminar() lanza RuntimeException cuando el id del docente no existe")
    void eliminarLanzaRuntimeExceptionCuandoElIdDelDocenteNoExiste() {
        assertThrows(RuntimeException.class, () -> docenteDao.eliminar(999));
    }

    @Test
    @DisplayName("guardar() no viola el singleton de la conexión")
    void guardarNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        docenteDao.guardar(new Docente("Carlos Pérez", "Bases de Datos"));
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("obtenerTodos() no viola el singleton de la conexión")
    void obtenerTodosNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        docenteDao.obtenerTodos();
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("buscarPorId() no viola el singleton de la conexión")
    void buscarPorIdNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        docenteDao.buscarPorId(1);
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("actualizar() no viola el singleton de la conexión")
    void actualizarNoViolaElSingletonDeLaConexion() {
        docenteDao.guardar(new Docente("Carlos Pérez", "Bases de Datos"));

        Connection antes = ConexionDatabase.getConnection();
        docenteDao.actualizar(new Docente(1, "Carlos Alberto Pérez", "Redes"));
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("eliminar() no viola el singleton de la conexión")
    void eliminarNoViolaElSingletonDeLaConexion() {
        docenteDao.guardar(new Docente("Carlos Pérez", "Bases de Datos"));

        Connection antes = ConexionDatabase.getConnection();
        docenteDao.eliminar(1);
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }
}
