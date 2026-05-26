package com.minimarketx.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Integer idCliente;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "apellido", length = 100)
    private String apellido;

    @Column(name = "ci", unique = true, length = 20)
    private String ci;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "credito_disponible", precision = 10, scale = 2)
    private BigDecimal creditoDisponible = BigDecimal.ZERO;

    @Column(name = "deuda_total", precision = 10, scale = 2)
    private BigDecimal deudaTotal = BigDecimal.ZERO;

    @Column(name = "activo")
    private Boolean activo = true;

    // Getter nombre completo
    public String getNombreCompleto() {
        return nombre + (apellido != null ? " " + apellido : "");
    }

    // Getters y Setters
    public Integer getIdCliente() { return idCliente; }
    public void setIdCliente(Integer idCliente) { this.idCliente = idCliente; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getCi() { return ci; }
    public void setCi(String ci) { this.ci = ci; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public BigDecimal getCreditoDisponible() { return creditoDisponible; }
    public void setCreditoDisponible(BigDecimal creditoDisponible) { this.creditoDisponible = creditoDisponible; }

    public BigDecimal getDeudaTotal() { return deudaTotal; }
    public void setDeudaTotal(BigDecimal deudaTotal) { this.deudaTotal = deudaTotal; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
