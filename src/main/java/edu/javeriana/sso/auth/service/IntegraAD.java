package edu.javeriana.sso.auth.service;

import edu.javeriana.sso.auth.repo.RepoCredenciales;
import java.text.MessageFormat;
import java.util.Hashtable;
import javax.naming.Context;
import javax.naming.NamingException;
import javax.naming.directory.InitialDirContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Integración con Active Directory por LDAP. En modo simulado el "directorio" es DB_AUTH. */
@Component
public class IntegraAD {

    private static final Logger log = LoggerFactory.getLogger(IntegraAD.class);

    private final RepoCredenciales repo;
    private final String modo;
    private final String url;
    private final String dnTemplate;

    public IntegraAD(RepoCredenciales repo,
                     @Value("${auth.ad.modo}") String modo,
                     @Value("${auth.ad.url}") String url,
                     @Value("${auth.ad.dn-template}") String dnTemplate) {
        this.repo = repo;
        this.modo = modo;
        this.url = url;
        this.dnTemplate = dnTemplate;
    }

    public boolean autenticar(String cedula, String password) {
        if ("ldap".equalsIgnoreCase(modo)) {
            return bindLdap(cedula, password);
        }
        return repo.findById(cedula).map(c -> Passwords.verificar(password, c.getPasswordHash())).orElse(false);
    }

    private boolean bindLdap(String cedula, String password) {
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        env.put(Context.PROVIDER_URL, url);
        env.put(Context.SECURITY_AUTHENTICATION, "simple");
        env.put(Context.SECURITY_PRINCIPAL, MessageFormat.format(dnTemplate, cedula));
        env.put(Context.SECURITY_CREDENTIALS, password);
        env.put("com.sun.jndi.ldap.connect.timeout", "3000");
        try {
            new InitialDirContext(env).close();
            return true;
        } catch (NamingException e) {
            log.warn("LDAP rechazó o no respondió para {}: {}", cedula, e.getMessage());
            return false;
        }
    }
}
