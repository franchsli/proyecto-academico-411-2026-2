package com.uniajc.dao;

import com.uniajc.db.ConexionDatabase;
import com.uniajc.db.DBDePrueba;
import com.uniajc.modelo.Estudiante;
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

class EstudianteDaoTest {

    private EstudianteDao estudianteDao;

    @BeforeEach
    void preparar() {
        DBDePrueba.preparar();
        estudianteDao = new EstudianteDao();
    }

    @AfterEach
    void limpiar() {
        DBDePrueba.limpiar();
    }

    @Test
    @DisplayName("guardar() inserta un estudiante en la base de datos")
    void guardarInsertaUnEstudianteEnLaBaseDeDatos() {
        estudianteDao.guardar(new Estudiante("Laura", "Martínez", "laura@uniajc.edu.co"));

        List<Estudiante> estudiantes = estudianteDao.obtenerTodos();
        assertEquals(1, estudiantes.size());
        assertEquals("Laura", estudiantes.get(0).getNombre());
        assertEquals("Martínez", estudiantes.get(0).getApellido());
        assertEquals("laura@uniajc.edu.co", estudiantes.get(0).getEmail());
    }

    @Test
    @DisplayName("guardar() lanza RuntimeException cuando el email ya está registrado")
    void guardarLanzaRuntimeExceptionCuandoElEmailYaEstaRegistrado() {
        estudianteDao.guardar(new Estudiante("Laura", "Martínez", "laura@uniajc.edu.co"));

        Estudiante duplicado = new Estudiante("Otra", "Persona", "laura@uniajc.edu.co");
        assertThrows(RuntimeException.class, () -> estudianteDao.guardar(duplicado));
    }

    @Test
    @DisplayName("obtenerTodos() retorna una lista vacía cuando no hay estudiantes")
    void obtenerTodosRetornaUnaListaVaciaCuandoNoHayEstudiantes() {
        List<Estudiante> estudiantes = estudianteDao.obtenerTodos();
        assertTrue(estudiantes.isEmpty());
    }

    @Test
    @DisplayName("obtenerTodos() retorna todos los estudiantes registrados")
    void obtenerTodosRetornaTodosLosEstudiantesRegistrados() {
        estudianteDao.guardar(new Estudiante("Laura", "Martínez", "laura@uniajc.edu.co"));
        estudianteDao.guardar(new Estudiante("Juan", "López", "juan@uniajc.edu.co"));

        List<Estudiante> estudiantes = estudianteDao.obtenerTodos();
        assertEquals(2, estudiantes.size());
    }

    @Test
    @DisplayName("buscarPorId() retorna el estudiante cuando el id existe")
    void buscarPorIdRetornaElEstudianteCuandoElIdExiste() {
        estudianteDao.guardar(new Estudiante("Laura", "Martínez", "laura@uniajc.edu.co"));

        Optional<Estudiante> resultado = estudianteDao.buscarPorId(1);
        assertTrue(resultado.isPresent());
        assertEquals("Laura", resultado.get().getNombre());
        assertEquals("Martínez", resultado.get().getApellido());
        assertEquals("laura@uniajc.edu.co", resultado.get().getEmail());
    }

    @Test
    @DisplayName("buscarPorId() retorna Optional vacío cuando el id no existe")
    void buscarPorIdRetornaOptionalVacioCuandoElIdNoExiste() {
        Optional<Estudiante> resultado = estudianteDao.buscarPorId(999);
        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("actualizar() modifica los datos de un estudiante existente")
    void actualizarModificaLosDatosDeUnEstudianteExistente() {
        estudianteDao.guardar(new Estudiante("Laura", "Martínez", "laura@uniajc.edu.co"));

        Estudiante actualizado = new Estudiante(1, "Laura Sofía", "Martínez", "laura.sofia@uniajc.edu.co");
        estudianteDao.actualizar(actualizado);

        Optional<Estudiante> resultado = estudianteDao.buscarPorId(1);
        assertTrue(resultado.isPresent());
        assertEquals("Laura Sofía", resultado.get().getNombre());
        assertEquals("laura.sofia@uniajc.edu.co", resultado.get().getEmail());
    }

    @Test
    @DisplayName("actualizar() lanza RuntimeException cuando el id del estudiante no existe")
    void actualizarLanzaRuntimeExceptionCuandoElIdDelEstudianteNoExiste() {
        Estudiante inexistente = new Estudiante(999, "Nadie", "Nada", "nadie@uniajc.edu.co");
        assertThrows(RuntimeException.class, () -> estudianteDao.actualizar(inexistente));
    }

    @Test
    @DisplayName("eliminar() borra un estudiante existente")
    void eliminarBorraUnEstudianteExistente() {
        estudianteDao.guardar(new Estudiante("Laura", "Martínez", "laura@uniajc.edu.co"));

        estudianteDao.eliminar(1);

        assertTrue(estudianteDao.buscarPorId(1).isEmpty());
    }

    @Test
    @DisplayName("eliminar() lanza RuntimeException cuando el id del estudiante no existe")
    void eliminarLanzaRuntimeExceptionCuandoElIdDelEstudianteNoExiste() {
        assertThrows(RuntimeException.class, () -> estudianteDao.eliminar(999));
    }

    @Test
    @DisplayName("guardar() no viola el singleton de la conexión")
    void guardarNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        estudianteDao.guardar(new Estudiante("Laura", "Martínez", "laura@uniajc.edu.co"));
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("obtenerTodos() no viola el singleton de la conexión")
    void obtenerTodosNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        estudianteDao.obtenerTodos();
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("buscarPorId() no viola el singleton de la conexión")
    void buscarPorIdNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        estudianteDao.buscarPorId(1);
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("actualizar() no viola el singleton de la conexión")
    void actualizarNoViolaElSingletonDeLaConexion() {
        estudianteDao.guardar(new Estudiante("Laura", "Martínez", "laura@uniajc.edu.co"));

        Connection antes = ConexionDatabase.getConnection();
        estudianteDao.actualizar(new Estudiante(1, "Laura Sofía", "Martínez", "laura.sofia@uniajc.edu.co"));
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("eliminar() no viola el singleton de la conexión")
    void eliminarNoViolaElSingletonDeLaConexion() {
        estudianteDao.guardar(new Estudiante("Laura", "Martínez", "laura@uniajc.edu.co"));

        Connection antes = ConexionDatabase.getConnection();
        estudianteDao.eliminar(1);
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }
}
