package cl.duoc.aprendoia.usuarios.config;

import cl.duoc.aprendoia.usuarios.model.Usuario;
import cl.duoc.aprendoia.usuarios.repository.UsuarioRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class UsuarioDataLoader {

    private final UsuarioRepository usuarioRepo;

    public UsuarioDataLoader(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    @PostConstruct
    public void initData() {
        if (usuarioRepo.count() == 0) {
            Usuario admin = new Usuario("admin@duocuc.cl", "Administrador CITT", "Admin", "123", "Admin");
            admin.setPuntaje(500);

            Usuario genCont = new Usuario("gencont@duocuc.cl", "Generador de Contenido", "GenCont", "123", "GenCont");
            genCont.setPuntaje(300);

            Usuario estudiante = new Usuario("estudiante@duocuc.cl", "Maximiliano Dinamarca", "Estudiante", "123", "Cliente");
            estudiante.setPuntaje(120);
            estudiante.setQrEncontrados(3);

            Usuario supervisor = new Usuario("supervisor@duocuc.cl", "Guía CITT Santiago", "Supervisor", "123", "Supervisor");
            supervisor.setPuntaje(250);
            supervisor.setQrEncontrados(5);

            usuarioRepo.saveAll(List.of(admin, genCont, estudiante, supervisor));
            System.out.println(">>> [usuarios-service] 4 usuarios iniciales cargados en BD independiente usuarios_db.");
        }
    }
}
