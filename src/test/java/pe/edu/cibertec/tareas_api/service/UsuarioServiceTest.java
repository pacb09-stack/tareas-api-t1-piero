package pe.edu.cibertec.tareas_api.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.edu.cibertec.tareas_api.model.Usuario;
import pe.edu.cibertec.tareas_api.repository.UsuarioRepository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void listarTodos_DebeRetornarListaDeUsuarios_YVerificarLlamada() {
        Usuario usuarioMock = new Usuario(1L, "Alice Test", "alice@cibertec.edu.pe", "USER", true);
        List<Usuario> listaMock = Arrays.asList(usuarioMock);

        when(usuarioRepository.findAll()).thenReturn(listaMock);

        List<Usuario> resultado = usuarioService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(usuarioRepository, times(1)).findAll();
        assertEquals("Alice Test", resultado.get(0).getNombre());
    }

    @Test
    void buscarPorId_Exitoso_DebeRetornarUsuarioPresente() {
        Long idBusqueda = 5L;
        Usuario usuarioEncontrado = new Usuario(idBusqueda, "Bob Test", "bob@cibertec.edu.pe", "USER", true);

        when(usuarioRepository.findById(idBusqueda)).thenReturn(Optional.of(usuarioEncontrado));

        Optional<Usuario> resultado = usuarioService.buscarPorId(idBusqueda);

        assertTrue(resultado.isPresent());
        assertEquals(idBusqueda, resultado.get().getId());
        verify(usuarioRepository, times(1)).findById(idBusqueda);
    }

    @Test
    void crear_Exitoso_DebeRetornarUsuarioGuardado() {
        Usuario usuarioACrear = new Usuario(null, "Charlie Test", "charlie@cibertec.edu.pe", "USER", true);
        Usuario usuarioGuardado = new Usuario(10L, "Charlie Test", "charlie@cibertec.edu.pe", "USER", true);

        when(usuarioRepository.existsByEmail(usuarioACrear.getEmail())).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioGuardado);

        Usuario resultado = usuarioService.crear(usuarioACrear);

        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        verify(usuarioRepository, times(1)).existsByEmail(anyString());
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }
}