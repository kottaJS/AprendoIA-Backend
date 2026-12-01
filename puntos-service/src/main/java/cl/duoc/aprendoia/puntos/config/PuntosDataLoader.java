package cl.duoc.aprendoia.puntos.config;

import cl.duoc.aprendoia.puntos.model.PuntoInteres;
import cl.duoc.aprendoia.puntos.repository.PuntoInteresRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class PuntosDataLoader {

    private final PuntoInteresRepository puntoRepo;

    public PuntosDataLoader(PuntoInteresRepository puntoRepo) {
        this.puntoRepo = puntoRepo;
    }

    @PostConstruct
    public void initData() {
        if (puntoRepo.count() == 0) {
            PuntoInteres p1 = new PuntoInteres(
                    "Palacio de La Moneda",
                    "Sede del gobierno chileno. En este hito aprenderas sobre la etica en algoritmos publicos y gobernanza de IA.",
                    "Santiago Centro",
                    -33.4429,
                    -70.6539,
                    "Ética y Sociedad",
                    15,
                    "QR-MONEDA-IA-001",
                    "Ética en IA y Políticas Públicas",
                    "Gobernanza de Datos"
            );

            PuntoInteres p2 = new PuntoInteres(
                    "Plaza de Armas",
                    "El corazon historico de Santiago. Descubre como la vision artificial interpreta senales urbanas y flujo peatonal.",
                    "Santiago Centro",
                    -33.4372,
                    -70.6506,
                    "Visión Artificial",
                    20,
                    "QR-PLAZA-IA-002",
                    "Visión por Computadora Urbana",
                    "Reconocimiento de Patrones"
            );

            PuntoInteres p3 = new PuntoInteres(
                    "Parque Forestal",
                    "Pulmon verde urbano. Analiza como los Modelos de Lenguaje (LLMs) ayudan a procesar informacion ambiental.",
                    "Santiago Centro",
                    -33.4358,
                    -70.6415,
                    "Modelos de Lenguaje",
                    25,
                    "QR-FORESTAL-IA-003",
                    "Procesamiento de Lenguaje Natural",
                    "Modelos Generativos"
            );

            PuntoInteres p4 = new PuntoInteres(
                    "Sede Duoc UC CITT Alonso de Ovalle",
                    "Centro de Innovacion y Transferencia Tecnologica. Cuna de proyectos de robotica e IoT con IA aplicada.",
                    "Santiago Centro",
                    -33.4475,
                    -70.6558,
                    "Robótica e IA",
                    30,
                    "QR-DUOC-IA-004",
                    "Sistemas Embebidos y Robótica",
                    "Edge AI"
            );

            PuntoInteres p5 = new PuntoInteres(
                    "Cerro Santa Lucía",
                    "Monumento historico con miradores de la capital. Explora como la navegacion autonoma mapea terrenos en 3D.",
                    "Santiago Centro",
                    -33.4402,
                    -70.6439,
                    "Sistemas Autónomos",
                    20,
                    "QR-SANTALUCIA-IA-005",
                    "Geolocalización y Drones Autónomos",
                    "Mapeo Espacial"
            );

            PuntoInteres p6 = new PuntoInteres(
                    "Museo Nacional de Bellas Artes",
                    "Patrimonio artistico nacional. Experimenta con modelos de difusion y creacion multimedia generada por IA.",
                    "Santiago Centro",
                    -33.4351,
                    -70.6441,
                    "Arte y Generación",
                    25,
                    "QR-BELLASARTES-IA-006",
                    "Creatividad e Inteligencia Artificial",
                    "Modelos de Difusión"
            );

            puntoRepo.saveAll(List.of(p1, p2, p3, p4, p5, p6));
            System.out.println(">>> [puntos-service] 6 hitos iniciales de Santiago cargados en BD independiente puntos_db.");
        }
    }
}
