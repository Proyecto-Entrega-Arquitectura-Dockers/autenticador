package edu.javeriana.sso.auth.config;

import edu.javeriana.sso.auth.model.Credencial;
import edu.javeriana.sso.auth.repo.RepoCredenciales;
import edu.javeriana.sso.auth.service.Passwords;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Usuarios de prueba. Contraseñas: clientes = cliente123, admin = admin123. */
@Configuration
public class DatosIniciales {

    @Bean
    CommandLineRunner usuariosDePrueba(RepoCredenciales repo) {
        return args -> {
            crear(repo, "1012345678", "cliente123", "Ana Pérez", "CLIENTE", "ana@correo.com", "3001112233", "Cra 7 # 40-62, Bogotá");
            crear(repo, "1020304050", "cliente123", "Luis Gómez", "CLIENTE", "luis@correo.com", "3004445566", "Cll 80 # 15-20, Bogotá");
            crear(repo, "1000000001", "cliente123", "Cliente OFAC Rechazado", "CLIENTE", "rechazado@correo.com", "3007778899", "Cll 1 # 1-1, Bogotá");
            crear(repo, "9000000001", "cliente123", "Cliente OFAC En Proceso", "CLIENTE", "enproceso@correo.com", "3001230000", "Cll 2 # 2-2, Bogotá");
            crear(repo, "1111111111", "admin123", "Administrador SSO", "ADMIN", "admin@sso.com", "3000000000", "Sede SSO");
        };
    }

    private void crear(RepoCredenciales repo, String cedula, String pass, String nombre, String rol,
                       String correo, String celular, String direccion) {
        if (!repo.existsById(cedula)) {
            repo.save(new Credencial(cedula, Passwords.hash(pass), nombre, rol, correo, celular, direccion));
        }
    }
}
