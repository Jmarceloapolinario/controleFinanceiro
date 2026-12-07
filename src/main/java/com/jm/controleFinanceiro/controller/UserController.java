package com.jm.controleFinanceiro.controller;

import com.jm.controleFinanceiro.controller.request.UserRequest;
import com.jm.controleFinanceiro.controller.response.UserResponse;
import com.jm.controleFinanceiro.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    @SecurityRequirements
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserRequest userRequest){
        return userService.create(userRequest);
    }


}
