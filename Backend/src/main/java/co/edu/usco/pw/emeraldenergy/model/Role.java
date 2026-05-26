package co.edu.usco.pw.emeraldenergy.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Entidad que representa un rol de usuario en el sistema.
 * Roles disponibles: ADMIN, VENDEDOR, CLIENTE.
 */
@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String nombre;

    public Role(String nombre) {
        this.nombre = nombre;
    }
}
