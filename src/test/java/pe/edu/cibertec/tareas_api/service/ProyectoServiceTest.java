package pe.edu.cibertec.tareas_api.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.cibertec.tareas_api.model.Proyecto;
import pe.edu.cibertec.tareas_api.model.Usuario;
import pe.edu.cibertec.tareas_api.repository.ProyectoRepository;
import pe.edu.cibertec.tareas_api.repository.UsuarioRepository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProyectoServiceTest {

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ProyectoService proyectoService;

    private final Usuario USUARIO_ACTIVO = new Usuario(1L, "Test User", "test@cibertec.edu.pe", "USER", true);

    @Test
    void listarTodos_DebeRetornarListaDeProyectos() {
        LocalDate hoy = LocalDate.now();
        Proyecto proyectoMock = new Proyecto(1L, "P1", "D", hoy, hoy.plusDays(10), USUARIO_ACTIVO, true);
        List<Proyecto> listaMock = Arrays.asList(proyectoMock);

        when(proyectoRepository.findAll()).thenReturn(listaMock);

        List<Proyecto> resultado = proyectoService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(proyectoRepository, times(1)).findAll();
    }

    @Test
    void buscarPorId_Exitoso_DebeVerificarNombreCorrecto() {
        Long idBusqueda = 5L;
        String nombreEsperado = "Proyecto Alpha";
        LocalDate hoy = LocalDate.now();
        Proyecto proyectoEncontrado = new Proyecto(idBusqueda, nombreEsperado, "D", hoy, hoy.plusDays(10), USUARIO_ACTIVO, true);

        when(proyectoRepository.findById(idBusqueda)).thenReturn(Optional.of(proyectoEncontrado));

        Optional<Proyecto> resultado = proyectoService.buscarPorId(idBusqueda);

        assertTrue(resultado.isPresent());
        assertEquals(nombreEsperado, resultado.get().getNombre());
        verify(proyectoRepository, times(1)).findById(idBusqueda);
    }

    @Test
    void crear_Exitoso_DebeGuardarElProyecto() {
        Long usuarioId = 1L;
        LocalDate inicio = LocalDate.now();
        LocalDate fin = inicio.plusDays(10);

        Proyecto proyectoACrear = new Proyecto(null, "Nuevo Proyecto", "D", inicio, fin, USUARIO_ACTIVO, true);
        Proyecto proyectoGuardado = new Proyecto(10L, "Nuevo Proyecto", "D", inicio, fin, USUARIO_ACTIVO, true);

        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(USUARIO_ACTIVO));
        when(proyectoRepository.save(any(Proyecto.class))).thenReturn(proyectoGuardado);

        Proyecto resultado = proyectoService.crear(proyectoACrear);

        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        verify(usuarioRepository, times(1)).findById(usuarioId);
        verify(proyectoRepository, times(1)).save(any(Proyecto.class));
    }

    @Test
    void crear_FechaInvalida_DebeLanzarRuntimeException() {
        LocalDate inicio = LocalDate.now().plusDays(5);
        LocalDate fin = LocalDate.now();

        Proyecto proyectoInvalido = new Proyecto(null, "Inv", "D", inicio, fin, USUARIO_ACTIVO, true);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            proyectoService.crear(proyectoInvalido);
        });

        assertEquals("La fecha de fin debe ser mayor a la fecha de inicio", exception.getMessage());
        verify(proyectoRepository, never()).save(any(Proyecto.class));
        verify(usuarioRepository, never()).findById(anyLong());
    }
}