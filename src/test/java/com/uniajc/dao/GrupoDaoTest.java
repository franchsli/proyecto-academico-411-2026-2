package com.uniajc.dao;

import com.uniajc.db.ConexionDatabase;
import com.uniajc.db.DBDePrueba;
import com.uniajc.modelo.Docente;
import com.uniajc.modelo.Grupo;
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

class GrupoDaoTest {

    private GrupoDao grupoDao;
    private MateriaDao materiaDao;
    private DocenteDao docenteDao;

    @BeforeEach
    void preparar() {
        DBDePrueba.preparar();
        grupoDao = new GrupoDao();
        materiaDao = new MateriaDao();
        docenteDao = new DocenteDao();
    }

    @AfterEach
    void limpiar() {
        DBDePrueba.limpiar();
    }

    private void crearMateriaYDocenteBase() {
        materiaDao.guardar(new Materia("Programación II", 4));
        docenteDao.guardar(new Docente("Carlos Pérez", "Java"));
    }

    @Test
    @DisplayName("guardar() inserta un grupo cuando la materia y el docente existen")
    void guardarInsertaUnGrupoCuandoLaMateriaYElDocenteExisten() {
        crearMateriaYDocenteBase();
        grupoDao.guardar(new Grupo(1, 1, "B-201", "Lunes 8:00-10:00"));

        List<Grupo> grupos = grupoDao.obtenerTodos();
        assertEquals(1, grupos.size());
        assertEquals(1, grupos.get(0).getIdMateria());
        assertEquals(1, grupos.get(0).getIdDocente());
        assertEquals("B-201", grupos.get(0).getAula());
        assertEquals("Lunes 8:00-10:00", grupos.get(0).getHorario());
    }

    @Test
    @DisplayName("guardar() lanza RuntimeException cuando la materia o el docente no existen")
    void guardarLanzaRuntimeExceptionCuandoLaMateriaOElDocenteNoExisten() {
        Grupo invalido = new Grupo(999, 999, "B-201", "Lunes 8:00-10:00");
        assertThrows(RuntimeException.class, () -> grupoDao.guardar(invalido));
    }

    @Test
    @DisplayName("obtenerTodos() retorna una lista vacía cuando no hay grupos")
    void obtenerTodosRetornaUnaListaVaciaCuandoNoHayGrupos() {
        List<Grupo> grupos = grupoDao.obtenerTodos();
        assertTrue(grupos.isEmpty());
    }

    @Test
    @DisplayName("obtenerTodos() retorna todos los grupos registrados")
    void obtenerTodosRetornaTodosLosGruposRegistrados() {
        crearMateriaYDocenteBase();
        grupoDao.guardar(new Grupo(1, 1, "B-201", "Lunes 8:00-10:00"));
        grupoDao.guardar(new Grupo(1, 1, "C-105", "Miércoles 14:00-16:00"));

        List<Grupo> grupos = grupoDao.obtenerTodos();
        assertEquals(2, grupos.size());
    }

    @Test
    @DisplayName("buscarPorId() retorna el grupo cuando el id existe")
    void buscarPorIdRetornaElGrupoCuandoElIdExiste() {
        crearMateriaYDocenteBase();
        grupoDao.guardar(new Grupo(1, 1, "B-201", "Lunes 8:00-10:00"));

        Optional<Grupo> resultado = grupoDao.buscarPorId(1);
        assertTrue(resultado.isPresent());
        assertEquals("B-201", resultado.get().getAula());
        assertEquals("Lunes 8:00-10:00", resultado.get().getHorario());
    }

    @Test
    @DisplayName("buscarPorId() retorna Optional vacío cuando el id no existe")
    void buscarPorIdRetornaOptionalVacioCuandoElIdNoExiste() {
        Optional<Grupo> resultado = grupoDao.buscarPorId(999);
        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("actualizar() modifica los datos de un grupo existente")
    void actualizarModificaLosDatosDeUnGrupoExistente() {
        crearMateriaYDocenteBase();
        grupoDao.guardar(new Grupo(1, 1, "B-201", "Lunes 8:00-10:00"));

        Grupo actualizado = new Grupo(1, 1, 1, "A-302", "Viernes 10:00-12:00");
        grupoDao.actualizar(actualizado);

        Optional<Grupo> resultado = grupoDao.buscarPorId(1);
        assertTrue(resultado.isPresent());
        assertEquals("A-302", resultado.get().getAula());
        assertEquals("Viernes 10:00-12:00", resultado.get().getHorario());
    }

    @Test
    @DisplayName("actualizar() lanza RuntimeException cuando el id del grupo no existe")
    void actualizarLanzaRuntimeExceptionCuandoElIdDelGrupoNoExiste() {
        crearMateriaYDocenteBase();
        Grupo inexistente = new Grupo(999, 1, 1, "A-302", "Viernes 10:00-12:00");
        assertThrows(RuntimeException.class, () -> grupoDao.actualizar(inexistente));
    }

    @Test
    @DisplayName("eliminar() borra un grupo existente")
    void eliminarBorraUnGrupoExistente() {
        crearMateriaYDocenteBase();
        grupoDao.guardar(new Grupo(1, 1, "B-201", "Lunes 8:00-10:00"));

        grupoDao.eliminar(1);

        assertTrue(grupoDao.buscarPorId(1).isEmpty());
    }

    @Test
    @DisplayName("eliminar() lanza RuntimeException cuando el id del grupo no existe")
    void eliminarLanzaRuntimeExceptionCuandoElIdDelGrupoNoExiste() {
        assertThrows(RuntimeException.class, () -> grupoDao.eliminar(999));
    }

    @Test
    @DisplayName("guardar() no viola el singleton de la conexión")
    void guardarNoViolaElSingletonDeLaConexion() {
        crearMateriaYDocenteBase();

        Connection antes = ConexionDatabase.getConnection();
        grupoDao.guardar(new Grupo(1, 1, "B-201", "Lunes 8:00-10:00"));
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("obtenerTodos() no viola el singleton de la conexión")
    void obtenerTodosNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        grupoDao.obtenerTodos();
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("buscarPorId() no viola el singleton de la conexión")
    void buscarPorIdNoViolaElSingletonDeLaConexion() {
        Connection antes = ConexionDatabase.getConnection();
        grupoDao.buscarPorId(1);
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("actualizar() no viola el singleton de la conexión")
    void actualizarNoViolaElSingletonDeLaConexion() {
        crearMateriaYDocenteBase();
        grupoDao.guardar(new Grupo(1, 1, "B-201", "Lunes 8:00-10:00"));

        Connection antes = ConexionDatabase.getConnection();
        grupoDao.actualizar(new Grupo(1, 1, 1, "A-302", "Viernes 10:00-12:00"));
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }

    @Test
    @DisplayName("eliminar() no viola el singleton de la conexión")
    void eliminarNoViolaElSingletonDeLaConexion() {
        crearMateriaYDocenteBase();
        grupoDao.guardar(new Grupo(1, 1, "B-201", "Lunes 8:00-10:00"));

        Connection antes = ConexionDatabase.getConnection();
        grupoDao.eliminar(1);
        Connection despues = ConexionDatabase.getConnection();

        assertSame(antes, despues);
    }
}
