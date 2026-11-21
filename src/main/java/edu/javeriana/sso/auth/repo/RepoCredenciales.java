package edu.javeriana.sso.auth.repo;

import edu.javeriana.sso.auth.model.Credencial;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepoCredenciales extends JpaRepository<Credencial, String> {
}
