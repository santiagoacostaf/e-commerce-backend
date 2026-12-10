package io.com.ecommercethomas.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TopUserDTO {
    private Long id;
    private String correo;
    private String nombre;
    private String apellidos;
}
