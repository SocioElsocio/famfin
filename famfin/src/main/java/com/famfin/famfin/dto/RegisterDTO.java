package com.famfin.famfin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDTO {

    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    private String password;

    @NotBlank(message = "El nombre real es obligatorio")
    @Size(max = 100, message = "El nombre real no puede superar 100 caracteres")
    private String realName;

    @NotBlank(message = "El nombre de la familia es obligatorio")
    @Size(max = 100, message = "El nombre de la familia no puede superar 100 caracteres")
    private String familyName;
}