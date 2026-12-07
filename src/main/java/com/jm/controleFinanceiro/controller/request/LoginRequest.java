package com.jm.controleFinanceiro.controller.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class LoginRequest {

    @NotBlank
    private String email;
    @NotBlank
    @Size(min = 6, max = 255)
    private String password;
}
