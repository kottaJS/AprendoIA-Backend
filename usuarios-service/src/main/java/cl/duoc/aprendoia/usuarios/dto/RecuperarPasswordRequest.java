package cl.duoc.aprendoia.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RecuperarPasswordRequest {

    @NotBlank(message = "El correo o alias es obligatorio")
    private String emailOrAlias;

    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Size(min = 3, message = "La contraseña debe tener al menos 3 caracteres")
    private String nuevaPassword;

    public RecuperarPasswordRequest() {
    }

    public RecuperarPasswordRequest(String emailOrAlias, String nuevaPassword) {
        this.emailOrAlias = emailOrAlias;
        this.nuevaPassword = nuevaPassword;
    }

    public String getEmailOrAlias() {
        return emailOrAlias;
    }

    public void setEmailOrAlias(String emailOrAlias) {
        this.emailOrAlias = emailOrAlias;
    }

    public String getNuevaPassword() {
        return nuevaPassword;
    }

    public void setNuevaPassword(String nuevaPassword) {
        this.nuevaPassword = nuevaPassword;
    }
}
