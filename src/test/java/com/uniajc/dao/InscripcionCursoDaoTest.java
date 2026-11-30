package com.uniajc.dao;

import com.uniajc.db.ConexionDatabase;
import com.uniajc.db.DBDePrueba;
import com.uniajc.modelo.Docente;
import com.uniajc.modelo.Estudiante;
import com.uniajc.modelo.Grupo;
import com.uniajc.modelo.Materia;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InscripcionCursoDaoTest {

    private InscripcionCursoDao inscripcionDao;
    private EstudianteDao estudianteDao;
    private MateriaDao materiaDao;
    private DocenteDao docenteDao;
    private GrupoDao grupoDao;

    @BeforeEach
    void preparar() {
        DBDePrueba.preparar();
        inscripcionDao = new InscripcionCursoDao();
        estudianteDao = new EstudianteDao();
        materiaDao = new MateriaDao();
        docenteDao = new DocenteDao();
        grupoDao = new GrupoDao();
    }

    @AfterEach
    void limpiar() {
        DBDePrueba.limpiar();
    }

    private void crearPrerrequisitos() {
        estudianteDao.guardar(new Estudiante("Laura", "Martínez", "laura@uniajc.edu.co"));
        materiaDao.guardar(new Materia("Programación II", 4));
        docenteDao.guardar(new Docente("Carlos Pérez", "Java"));
        grupoDao.guardar(new Grupo(1, 1, "B-201", "Lunes 8:00-10:00"));
    }

    @Test
    @DisplayName("guardar() inserta una inscripción cuando el estudiante y el grupo existen")
    void guardarInsertaUnaInscripcionCuandoElEstudianteYElGrupoExisten() {
        crearPrerrequisitos();
        inscripcionDao.guardar(new InscripcionCursoDao(0, 1, 1, new BigDecimal("4.5"), "ACTIVO"));

        List<InscripcionCursoDao> inscripciones = inscripcionDao.obtenerTodos();
        assertEquals(1, inscripciones.size());
        assertEquals(1, inscripciones.get(0).getIdEstudiante());
        assertEquals(1, inscripciones.get(0).getIdGrupo());
        assertEquals(0, new BigDecimal("4.5").compareTo(inscripciones.get(0).getNotaFinal()));
        assertEquals("ACTIVO", inscripciones.get(0).getEstado());
    }

    @Test
    @DisplayName("guardar() lanza RuntimeException cuando el estudiante o el grupo no existen")
    void guardarLanzaRuntimeExceptionCuandoElEstudianteOElGrupoNoExisten() {
        InscripcionCursoDao invalida = new InscripcionCursoDao(0, 999, 999, new BigDecimal("4.0"), "ACTIVO");
        assertThrows(RuntimeException.class, () -> inscripcionDao.guardar(invalida));
    }

    @Test
    @DisplayName("guardar() lanza RuntimeException cuando la nota final está fuera del rango permitido")
    void guardarLanzaRuntimeExceptionCuandoLaNotaFinalEstaFueraDelRangoPermitido() {
        crearPrerrequisitos();
        InscripcionCursoDao notaInvalida = new InscripcionCursoDao(0, 1, 1, new BigDecimal("5.5"), "ACTIVO");
        assertThrows(RuntimeException.class, () -> inscripcionDao.guardar(notaInvalida));
    }

    @Test
    @DisplayName("obtenerTodos() retorna una lista vacía cuando no hay inscripciones")
    void obtenerTodosRetornaUnaListaVaciaCuandoNoHayInscripciones() {
        List<InscripcionCursoDao> inscripciones = inscripcionDao.obtenerTodos();
        assertTrue(inscripciones.isEmpty());
    }

    @Test
    @DisplayName("obtenerTodos() retorna todas las inscripciones registradas")
    void obtenerTodosRetornaTodasLasInscripcionesRegistradas() {
        crearPrerrequisitos();
        inscripcionDao.guardar(new InscripcionCursoDao(0, 1, 1, new BigDecimal("4.5"), "ACTIVO"));
        inscripcionDao.guardar(new InscripcionCursoDao(0, 1, 1, new BigDecimal("3.8"), "APROBADO"));

        List<InscripcionCursoDao> inscripciones = inscripcionDao.obtenerTodos();
        assertEquals(2, inscripciones.size());
    }

    @Test
    @DisplayName("buscarPorId() retorna la inscripción cuando el id existe")
    void buscarPorIdRetornaLaInscripcionCuandoElIdExiste() {
        crearPrerrequisitos();
        inscripcionDao.guardar(new InscripcionCursoDao(0, 1, 1, new BigDecimal("4.5"), "ACTIVO"));

        Optional<InscripcionCursoDao> resultado = inscripcionDao.buscarPorId(1);
        assertTrue(resultado.isPresent());
        assertEquals(1, resultado.get().getIdEstudiante());
        assertEquals(1, resultado.get().getIdGrupo());
        assertEquals(0, new BigDecimal("4.5").compareTo(resultado.get().getNotaFinal()));
        assertEquals("ACTIVO", resultado.get().getEstado());
    }

    @Test
    @DisplayName("buscarPorId() retorna Optional vacío cuando el id no existe")
    void buscarPorIdRetornaOptionalVacioCuandoElIdNoExiste() {
        Optional<InscripcionCursoDao> resultado = inscripcionDao.buscarPorId(999);
        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("actualizar() modifica los datos de una inscripción existente")
    void actualizarModificaLosDatosDeUnaInscripcionExistente() {
        crearPrerrequisitos();
        inscripcionDao.guardar(new InscripcionCursoDao(0, 1, 1, new BigDecimal("3.0"), "ACTIVO"));

        InscripcionCursoDao actualizada = new InscripcionCursoDao(1, 1, 1, new BigDecimal("4.8"), "APROBADO");
        inscripcionDao.actualizar(actualizada);

        Optional<InscripcionCursoDao> resultado = inscripcionDao.buscarPorId(1);
        assertTrue(resultado.isPresent());
        assertEquals(0, new BigDecimal("4.8").compareTo(resultado.get().getNotaFinal()));
        assertEquals("APROBADO", resultado.get().getEstado());
    }

    @Test
    @DisplayName("actualizar() lanza RuntimeException cuando el id de la inscripción no existe")
    void actualizarLanzaRuntimeExceptionCuandoElIdDeLaInscripcionNoExiste() {
        crearPrerrequisitos();
        InscripcionCursoDao inexistente = new InscripcionCursoDao(999, 1, 1, new BigDecimal("4.0"), "ACTIVO");
        assertThrows(RuntimeException.class, () -> inscripcionDao.actualizar(inexistente));
    }

    @Test
    @DisplayName("eliminar() borra una inscripción existente")
    void eliminarBorraUnaInscripcionExistente() {
        crearPrerrequisitos();
        inscripcionDao.guardar(new InscripcionCursoDao(0, 1, 1, new BigDecimal("4.5"), "ACTIVO"));

        inscripcionDao.eliminar(1);

        assertTrue(inscripcionDao.buscarPorId(1).isEmpty());
    }

    @Test
    @DisplayName("eliminar() lanza RuntimeException cuando el id de la inscripción no existe")
    void eliminarLanzaRuntimeExceptionCuandoElIdDeLaInscripcionNoExiste() {
        assertThrows(RuntimeException.class, () -> inscripcionDao.eliminar(999));
    }

    @Test
    @DisplayName("guardar() no viola el singleton de la conexión")
    void guardarNoViolaElSingletonDeLaConexion() {
        crearPrerrequisitos();

        Connection antes = ConexionDatabase.getConnection();
        inscripcionDao.guardar(new InscripcionCursoDao(0, 1, 1, new BigDecimal("4.5"), "ACTIVO"));
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("obtenerTodos() no viola el singleton de la conexión")
    void obtenerTodosNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        inscripcionDao.obtenerTodos();
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("buscarPorId() no viola el singleton de la conexión")
    void buscarPorIdNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        inscripcionDao.buscarPorId(1);
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("actualizar() no viola el singleton de la conexión")
    void actualizarNoViolaElSingletonDeLaConexion() {
        crearPrerrequisitos();
        inscripcionDao.guardar(new InscripcionCursoDao(0, 1, 1, new BigDecimal("3.0"), "ACTIVO"));

        Connection antes = ConexionDatabase.getConnection();
        inscripcionDao.actualizar(new InscripcionCursoDao(1, 1, 1, new BigDecimal("4.8"), "APROBADO"));
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("eliminar() no viola el singleton de la conexión")
    void eliminarNoViolaElSingletonDeLaConexion() {
        crearPrerrequisitos();
        inscripcionDao.guardar(new InscripcionCursoDao(0, 1, 1, new BigDecimal("4.5"), "ACTIVO"));

        Connection antes = ConexionDatabase.getConnection();
        inscripcionDao.eliminar(1);
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }
}
