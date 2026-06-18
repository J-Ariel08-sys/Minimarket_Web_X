package com.minimarketx.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "roles")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rol")
    private Integer idRol;

    @Column(name = "nombre", nullable = false, unique = true, length = 50)
    private String nombre;

    @Column(name = "descripcion", length = 200)
    private String descripcion;

    @Column(name = "permiso_ventas")
    private Boolean permisoVentas = false;

    @Column(name = "permiso_inventario")
    private Boolean permisoInventario = false;

    @Column(name = "permiso_clientes")
    private Boolean permisoClientes = false;

    @Column(name = "permiso_compras")
    private Boolean permisoCompras = false;

    @Column(name = "permiso_proveedores")
    private Boolean permisoProveedores = false;

    @Column(name = "permiso_reportes")
    private Boolean permisoReportes = false;

    @Column(name = "permiso_empleados")
    private Boolean permisoEmpleados = false;

    // ===== Getters y Setters =====
    public Integer getIdRol() { return idRol; }
    public void setIdRol(Integer idRol) { this.idRol = idRol; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Boolean getPermisoVentas() { return permisoVentas; }
    public void setPermisoVentas(Boolean permisoVentas) { this.permisoVentas = permisoVentas; }

    public Boolean getPermisoInventario() { return permisoInventario; }
    public void setPermisoInventario(Boolean permisoInventario) { this.permisoInventario = permisoInventario; }

    public Boolean getPermisoClientes() { return permisoClientes; }
    public void setPermisoClientes(Boolean permisoClientes) { this.permisoClientes = permisoClientes; }

    public Boolean getPermisoCompras() { return permisoCompras; }
    public void setPermisoCompras(Boolean permisoCompras) { this.permisoCompras = permisoCompras; }

    public Boolean getPermisoProveedores() { return permisoProveedores; }
    public void setPermisoProveedores(Boolean permisoProveedores) { this.permisoProveedores = permisoProveedores; }

    public Boolean getPermisoReportes() { return permisoReportes; }
    public void setPermisoReportes(Boolean permisoReportes) { this.permisoReportes = permisoReportes; }

    public Boolean getPermisoEmpleados() { return permisoEmpleados; }
    public void setPermisoEmpleados(Boolean permisoEmpleados) { this.permisoEmpleados = permisoEmpleados; }

    public boolean tienePermisoVentas() { return Boolean.TRUE.equals(permisoVentas); }
    public boolean tienePermisoInventario() { return Boolean.TRUE.equals(permisoInventario); }
    public boolean tienePermisoClientes() { return Boolean.TRUE.equals(permisoClientes); }
    public boolean tienePermisoCompras() { return Boolean.TRUE.equals(permisoCompras); }
    public boolean tienePermisoProveedores() { return Boolean.TRUE.equals(permisoProveedores); }
    public boolean tienePermisoReportes() { return Boolean.TRUE.equals(permisoReportes); }
    public boolean tienePermisoEmpleados() { return Boolean.TRUE.equals(permisoEmpleados); }
}
