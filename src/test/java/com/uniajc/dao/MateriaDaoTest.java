package com.uniajc.dao;

import com.uniajc.db.ConexionDatabase;
import com.uniajc.db.DBDePrueba;
import com.uniajc.modelo.Materia;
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

class MateriaDaoTest {

    private MateriaDao materiaDao;

    @BeforeEach
    void preparar() {
        DBDePrueba.preparar();
        materiaDao = new MateriaDao();
    }

    @AfterEach
    void limpiar() {
        DBDePrueba.limpiar();
    }

    @Test
    @DisplayName("guardar() inserta una materia en la base de datos")
    void guardarInsertaUnaMateriaEnLaBaseDeDatos() {
        materiaDao.guardar(new Materia("Programación II", 4));

        List<Materia> materias = materiaDao.obtenerTodos();
        assertEquals(1, materias.size());
        assertEquals("Programación II", materias.get(0).getNombre());
        assertEquals(4, materias.get(0).getCreditos());
    }

    @Test
    @DisplayName("obtenerTodos() retorna una lista vacía cuando no hay materias")
    void obtenerTodosRetornaUnaListaVaciaCuandoNoHayMaterias() {
        List<Materia> materias = materiaDao.obtenerTodos();
        assertTrue(materias.isEmpty());
    }

    @Test
    @DisplayName("obtenerTodos() retorna todas las materias registradas")
    void obtenerTodosRetornaTodasLasMateriasRegistradas() {
        materiaDao.guardar(new Materia("Programación II", 4));
        materiaDao.guardar(new Materia("Bases de Datos", 3));

        List<Materia> materias = materiaDao.obtenerTodos();
        assertEquals(2, materias.size());
    }

    @Test
    @DisplayName("buscarPorId() retorna la materia cuando el id existe")
    void buscarPorIdRetornaLaMateriaCuandoElIdExiste() {
        materiaDao.guardar(new Materia("Programación II", 4));

        Optional<Materia> resultado = materiaDao.buscarPorId(1);
        assertTrue(resultado.isPresent());
        assertEquals("Programación II", resultado.get().getNombre());
        assertEquals(4, resultado.get().getCreditos());
    }

    @Test
    @DisplayName("buscarPorId() retorna Optional vacío cuando el id no existe")
    void buscarPorIdRetornaOptionalVacioCuandoElIdNoExiste() {
        Optional<Materia> resultado = materiaDao.buscarPorId(999);
        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("actualizar() modifica los datos de una materia existente")
    void actualizarModificaLosDatosDeUnaMateriaExistente() {
        materiaDao.guardar(new Materia("Programación II", 4));

        Materia actualizada = new Materia(1, "Programación Orientada a Objetos", 5);
        materiaDao.actualizar(actualizada);

        Optional<Materia> resultado = materiaDao.buscarPorId(1);
        assertTrue(resultado.isPresent());
        assertEquals("Programación Orientada a Objetos", resultado.get().getNombre());
        assertEquals(5, resultado.get().getCreditos());
    }

    @Test
    @DisplayName("actualizar() lanza RuntimeException cuando el id de la materia no existe")
    void actualizarLanzaRuntimeExceptionCuandoElIdDeLaMateriaNoExiste() {
        Materia inexistente = new Materia(999, "Inexistente", 2);
        assertThrows(RuntimeException.class, () -> materiaDao.actualizar(inexistente));
    }

    @Test
    @DisplayName("eliminar() borra una materia existente")
    void eliminarBorraUnaMateriaExistente() {
        materiaDao.guardar(new Materia("Programación II", 4));

        materiaDao.eliminar(1);

        assertTrue(materiaDao.buscarPorId(1).isEmpty());
    }

    @Test
    @DisplayName("eliminar() lanza RuntimeException cuando el id de la materia no existe")
    void eliminarLanzaRuntimeExceptionCuandoElIdDeLaMateriaNoExiste() {
        assertThrows(RuntimeException.class, () -> materiaDao.eliminar(999));
    }

    @Test
    @DisplayName("guardar() no viola el singleton de la conexión")
    void guardarNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        materiaDao.guardar(new Materia("Programación II", 4));
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("obtenerTodos() no viola el singleton de la conexión")
    void obtenerTodosNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        materiaDao.obtenerTodos();
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("buscarPorId() no viola el singleton de la conexión")
    void buscarPorIdNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        materiaDao.buscarPorId(1);
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("actualizar() no viola el singleton de la conexión")
    void actualizarNoViolaElSingletonDeLaConexion() {
        materiaDao.guardar(new Materia("Programación II", 4));

        Connection antes = ConexionDatabase.getConnection();
        materiaDao.actualizar(new Materia(1, "Programación Orientada a Objetos", 5));
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("eliminar() no viola el singleton de la conexión")
    void eliminarNoViolaElSingletonDeLaConexion() {
        materiaDao.guardar(new Materia("Programación II", 4));

        Connection antes = ConexionDatabase.getConnection();
        materiaDao.eliminar(1);
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }
}
