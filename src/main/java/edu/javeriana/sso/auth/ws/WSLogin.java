package edu.javeriana.sso.auth.ws;

import edu.javeriana.sso.auth.service.SrvLogin;
import edu.javeriana.sso.auth.service.SrvLogin.Sesion;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class WSLogin {

    public record Login(String cedula, String password) {}

    private final SrvLogin srv;

    public WSLogin(SrvLogin srv) {
        this.srv = srv;
    }

    @PostMapping("/login")
    public Sesion login(@RequestBody Login body) {
        return srv.login(body.cedula(), body.password())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));
    }

    @PostMapping("/admin/login")
    public Sesion loginAdmin(@RequestBody Login body) {
        Sesion s = login(body);
        if (!"ADMIN".equals(s.rol())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No es administrador");
        }
        return s;
    }
}
