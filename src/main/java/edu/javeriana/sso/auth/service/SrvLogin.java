package edu.javeriana.sso.auth.service;

import edu.javeriana.sso.auth.model.Credencial;
import edu.javeriana.sso.auth.repo.RepoCredenciales;
import edu.javeriana.sso.auth.seguridad.Claims;
import edu.javeriana.sso.auth.seguridad.TokenUtil;
import java.time.Instant;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SrvLogin {

    public record Sesion(String token, String nombre, String rol, long expiraEn) {}

    private final IntegraAD ad;
    private final RepoCredenciales repo;
    private final String secreto;
    private final long minutos;

    public SrvLogin(IntegraAD ad, RepoCredenciales repo,
                    @Value("${sso.seguridad.secreto}") String secreto,
                    @Value("${sso.seguridad.token-minutos}") long minutos) {
        this.ad = ad;
        this.repo = repo;
        this.secreto = secreto;
        this.minutos = minutos;
    }

    /** Vacío si las credenciales son inválidas (no se distingue usuario inexistente de clave errada). */
    public Optional<Sesion> login(String cedula, String password) {
        if (cedula == null || password == null || !ad.autenticar(cedula, password)) {
            return Optional.empty();
        }
        Optional<Credencial> perfil = repo.findById(cedula);
        if (perfil.isEmpty()) {
            return Optional.empty();   // autenticado en AD pero sin perfil en DB_AUTH
        }
        Credencial c = perfil.get();
        long exp = Instant.now().plusSeconds(minutos * 60).getEpochSecond();
        String token = TokenUtil.firmar(new Claims(c.getCedula(), c.getNombre(), c.getRol(),
                c.getCorreo(), c.getCelular(), c.getDireccion(), exp), secreto);
        return Optional.of(new Sesion(token, c.getNombre(), c.getRol(), exp));
    }
}
