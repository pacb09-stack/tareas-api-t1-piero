package pe.edu.cibertec.tareas_api.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.cibertec.tareas_api.model.Proyecto;
import pe.edu.cibertec.tareas_api.model.Tarea;
import pe.edu.cibertec.tareas_api.model.Usuario;
import pe.edu.cibertec.tareas_api.repository.ProyectoRepository;
import pe.edu.cibertec.tareas_api.repository.TareaRepository;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TareaServiceTest {

    @Mock
    private TareaRepository tareaRepository;

    @Mock
    private ProyectoRepository proyectoRepository;

    @InjectMocks
    private TareaService tareaService;

    private final Usuario USUARIO_BASE = new Usuario(1L, "User Base", "u@c.c", "USER", true);
    private final Proyecto PROYECTO_ACTIVO = new Proyecto(1L, "P Activo", "D", LocalDate.now(), LocalDate.now().plusDays(10), USUARIO_BASE, true);

    @Test
    void listarTodos_DebeRetornarListaDeTareas() {
        Tarea tareaMock = new Tarea(1L, "T1", "D1", "PENDIENTE", "MEDIA", PROYECTO_ACTIVO, true);
        List<Tarea> listaMock = Arrays.asList(tareaMock);

        when(tareaRepository.findAll()).thenReturn(listaMock);

        List<Tarea> resultado = tareaService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(tareaRepository, times(1)).findAll();
    }

    @Test
    void crear_Exitoso_DebeGuardarLaTarea() {
        Long proyectoId = 2L;
        Proyecto proyectoActivoMock = new Proyecto(proyectoId, "P Activo", "D", LocalDate.now(), LocalDate.now().plusDays(10), USUARIO_BASE, true);

        Tarea tareaACrear = new Tarea(null, "T Nueva", "Detalle", "EN_PROGRESO", "ALTA", proyectoActivoMock, true);
        Tarea tareaGuardada = new Tarea(15L, "T Nueva", "Detalle", "EN_PROGRESO", "ALTA", proyectoActivoMock, true);

        when(proyectoRepository.findById(proyectoId)).thenReturn(Optional.of(proyectoActivoMock));
        when(tareaRepository.save(any(Tarea.class))).thenReturn(tareaGuardada);

        Tarea resultado = tareaService.crear(tareaACrear);

        assertNotNull(resultado);
        assertEquals(15L, resultado.getId());
        verify(proyectoRepository, times(1)).findById(proyectoId);
        verify(tareaRepository, times(1)).save(any(Tarea.class));
    }

    @Test
    void crear_EstadoInvalido_DebeLanzarRuntimeException() {
        Tarea tareaInvalida = new Tarea(null, "Inv", "D", "ESTADO_INVALIDO", "MEDIA", PROYECTO_ACTIVO, true);

        assertThrows(RuntimeException.class, () -> {
            tareaService.crear(tareaInvalida);
        });

        verify(proyectoRepository, never()).findById(anyLong());
        verify(tareaRepository, never()).save(any(Tarea.class));
    }
}