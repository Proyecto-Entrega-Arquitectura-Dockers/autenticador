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
            crear(repo, "1012345678", "cliente123", "Ana Pérez", "CLIENTE", correo("CORREO_ANA", "ana@correo.com"), "3001112233", "Cra 7 # 40-62, Bogotá");
            crear(repo, "1020304050", "cliente123", "Luis Gómez", "CLIENTE", correo("CORREO_LUIS", "luis@correo.com"), "3004445566", "Cll 80 # 15-20, Bogotá");
            crear(repo, "1000000001", "cliente123", "Cliente OFAC Rechazado", "CLIENTE", correo("CORREO_RECHAZADO", "rechazado@correo.com"), "3007778899", "Cll 1 # 1-1, Bogotá");
            crear(repo, "9000000001", "cliente123", "Cliente OFAC En Proceso", "CLIENTE", correo("CORREO_ENPROCESO", "enproceso@correo.com"), "3001230000", "Cll 2 # 2-2, Bogotá");
            extras(repo);
            crear(repo, "1111111111", "admin123", "Administrador SSO", "ADMIN", correo("CORREO_ADMIN", "admin@sso.com"), "3000000000", "Sede SSO");
        };
    }

    /**
     * Clientes adicionales con correo real. Formato de USUARIOS_EXTRA (separados por ';'):
     * cedula|nombre|correo|celular   Ej: 1030405060|Marta Ruiz|marta@gmail.com|3001234567
     * Contraseña inicial: cliente123.
     */
    private void extras(RepoCredenciales repo) {
        String v = System.getenv("USUARIOS_EXTRA");
        if (v == null || v.isBlank()) return;
        for (String u : v.split(";")) {
            String[] f = u.trim().split("\\|");
            if (f.length < 3) continue;
            crear(repo, f[0].trim(), "cliente123", f[1].trim(), "CLIENTE", f[2].trim(),
                    f.length > 3 ? f[3].trim() : "3000000000", "Bogotá");
        }
    }

    private void crear(RepoCredenciales repo, String cedula, String pass, String nombre, String rol,
                       String correo, String celular, String direccion) {
        Credencial existente = repo.findById(cedula).orElse(null);
        if (existente == null) {
            repo.save(new Credencial(cedula, Passwords.hash(pass), nombre, rol, correo, celular, direccion));
        } else if (!java.util.Objects.equals(existente.getCorreo(), correo)) {
            existente.setCorreo(correo);   // permite cambiar a un correo real con variables de entorno
            repo.save(existente);
        }
    }

    /** Correo del usuario de prueba: variable de entorno si existe, si no el valor por defecto. */
    private static String correo(String variable, String porDefecto) {
        String v = System.getenv(variable);
        return v == null || v.isBlank() ? porDefecto : v.trim();
    }
}
