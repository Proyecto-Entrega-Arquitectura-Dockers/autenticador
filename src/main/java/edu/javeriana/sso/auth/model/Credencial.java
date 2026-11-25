package edu.javeriana.sso.auth.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Usuario en DB_AUTH. passwordHash = PBKDF2 (salt:hash en base64). */
@Entity
public class Credencial {
    @Id
    private String cedula;
    private String passwordHash;
    private String nombre;
    private String rol;        // CLIENTE | ADMIN
    private String correo;
    private String celular;
    private String direccion;

    protected Credencial() {}

    public Credencial(String cedula, String passwordHash, String nombre, String rol,
                      String correo, String celular, String direccion) {
        this.cedula = cedula; this.passwordHash = passwordHash; this.nombre = nombre; this.rol = rol;
        this.correo = correo; this.celular = celular; this.direccion = direccion;
    }

    public String getCedula() { return cedula; }
    public String getPasswordHash() { return passwordHash; }
    public String getNombre() { return nombre; }
    public String getRol() { return rol; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getCelular() { return celular; }
    public String getDireccion() { return direccion; }
}
