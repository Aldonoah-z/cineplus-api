package pe.cineplus.api.security;

/** Nombres de rol (sin el prefijo ROLE_). Se usan en @PreAuthorize("hasRole('ADMIN')"). */
public final class Roles {
    private Roles() {}
    public static final String CLIENTE = "CLIENTE";
    public static final String VENDEDOR = "VENDEDOR";
    public static final String ENCARGADO = "ENCARGADO";
    public static final String GERENTE = "GERENTE";
    public static final String ADMIN = "ADMIN";
}