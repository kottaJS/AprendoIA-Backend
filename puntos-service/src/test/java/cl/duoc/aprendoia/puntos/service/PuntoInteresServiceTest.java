package cl.duoc.aprendoia.puntos.service;

import cl.duoc.aprendoia.puntos.model.PuntoInteres;
import cl.duoc.aprendoia.puntos.repository.PuntoInteresRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PuntoInteresServiceTest {

    @Mock
    private PuntoInteresRepository repository;

    @InjectMocks
    private PuntoInteresService service;

    private PuntoInteres puntoPrueba;

    @BeforeEach
    void setUp() {
        puntoPrueba = new PuntoInteres(
                "Palacio de La Moneda",
                "Sede de gobierno",
                "Santiago Centro",
                -33.4429,
                -70.6539,
                "Ética",
                15,
                "QR-MONEDA-01",
                "Intro IA",
                "Ética"
        );
        puntoPrueba.setId(1L);
    }

    @Test
    @DisplayName("Debe listar todos los puntos de interés")
    void testObtenerTodos() {
        when(repository.findAll()).thenReturn(List.of(puntoPrueba));

        List<PuntoInteres> resultado = service.obtenerTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Palacio de La Moneda", resultado.get(0).getNombre());
        verify(repository, times(1)).findAll();
    }

    @Test
    @DisplayName("Debe buscar un punto por su ID o código QR correctamente")
    void testObtenerPorIdYQrExitoso() {
        when(repository.findById(1L)).thenReturn(Optional.of(puntoPrueba));
        when(repository.findByCodigoQR("QR-MONEDA-01")).thenReturn(Optional.of(puntoPrueba));

        Optional<PuntoInteres> resId = service.obtenerPorId(1L);
        Optional<PuntoInteres> resQr = service.obtenerPorQr("QR-MONEDA-01");

        assertTrue(resId.isPresent());
        assertEquals(1L, resId.get().getId());
        assertTrue(resQr.isPresent());
        assertEquals("Palacio de La Moneda", resQr.get().getNombre());
    }

    @Test
    @DisplayName("Debe filtrar puntos por comuna y categoría IA")
    void testFiltrarPorComunaYCategoria() {
        when(repository.findByComunaIgnoreCase("Santiago Centro")).thenReturn(List.of(puntoPrueba));
        when(repository.findByCategoriaIAIgnoreCase("Ética")).thenReturn(List.of(puntoPrueba));

        assertEquals(1, service.filtrarPorComuna("Santiago Centro").size());
        assertEquals(1, service.filtrarPorCategoria("Ética").size());
    }

    @Test
    @DisplayName("Debe crear un punto y autogenerar QR si viene nulo")
    void testCrearPuntoConQrAutogenerado() {
        PuntoInteres nuevo = new PuntoInteres();
        nuevo.setNombre("Cerro San Cristóbal");
        nuevo.setCodigoQR(null);

        when(repository.save(any(PuntoInteres.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PuntoInteres guardado = service.crear(nuevo);

        assertNotNull(guardado.getCodigoQR());
        assertTrue(guardado.getCodigoQR().startsWith("QR-AUTO-"));
        verify(repository, times(1)).save(nuevo);
    }

    @Test
    @DisplayName("Debe actualizar cápsula y datos del punto existente")
    void testActualizarPuntoYCapsula() {
        when(repository.findById(1L)).thenReturn(Optional.of(puntoPrueba));
        when(repository.save(any(PuntoInteres.class))).thenAnswer(inv -> inv.getArgument(0));

        PuntoInteres cambios = new PuntoInteres();
        cambios.setNombre("Palacio de La Moneda");
        cambios.setDescripcion("Actualizado");
        cambios.setComuna("Santiago Centro");
        cambios.setLatitud(-33.4429);
        cambios.setLongitud(-70.6539);
        cambios.setCategoriaIA("Visión Artificial");
        cambios.setVideoTitulo("Nueva Cápsula IA");
        cambios.setUrlVideo("https://www.youtube.com/watch?v=test");

        Optional<PuntoInteres> res = service.actualizar(1L, cambios);

        assertTrue(res.isPresent());
        assertEquals("Visión Artificial", res.get().getCategoriaIA());
        assertEquals("Nueva Cápsula IA", res.get().getVideoTitulo());
    }

    @Test
    @DisplayName("Debe eliminar un punto si existe")
    void testEliminarExistente() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        boolean eliminado = service.eliminar(1L);

        assertTrue(eliminado);
        verify(repository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Debe marcar completado un punto")
    void testMarcarCompletado() {
        when(repository.findById(1L)).thenReturn(Optional.of(puntoPrueba));
        when(repository.save(any(PuntoInteres.class))).thenReturn(puntoPrueba);

        Optional<PuntoInteres> res = service.marcarCompletado(1L, true);

        assertTrue(res.isPresent());
        assertTrue(res.get().getCompletada());
        assertTrue(res.get().getSelfieTomada());
    }

    @Test
    @DisplayName("Debe demostrar polimorfismo de EntidadBase en obtenerResumen")
    void testPolimorfismoEntidadBase() {
        String resumen = puntoPrueba.obtenerResumen();
        assertTrue(resumen.contains("Palacio de La Moneda"));
        assertTrue(resumen.contains("Santiago Centro"));
    }
}
