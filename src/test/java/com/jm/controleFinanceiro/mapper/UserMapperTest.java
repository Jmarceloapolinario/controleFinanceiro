package com.jm.controleFinanceiro.mapper;

import com.jm.controleFinanceiro.controller.request.UserRequest;
import com.jm.controleFinanceiro.controller.response.UserResponse;
import com.jm.controleFinanceiro.model.Users;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    @Test
    @DisplayName("toUserResponse should map Users to UserResponse correctly")
    void toUserResponse() {

        Users users = Users.builder()
                .id(1L)
                .name("Test User")
                .email("test@test.com")
                .password("testpassword")
                .build();

        UserResponse userResponse = mapper.toUserResponse(users);

        assertNotNull(userResponse);
        assertEquals(users.getId(), userResponse.getId());
        assertEquals(users.getName(), userResponse.getName());
        assertEquals(users.getEmail(), userResponse.getEmail());



    }

    @Test
    @DisplayName("toUser should map UserRequest to Users correctly")
    void toUser() {

        UserRequest userRequest = UserRequest.builder()
                .name("Test User")
                .email("test@test.com")
                .password("testpassword")
                .build();

        Users users = mapper.toUser(userRequest);

        assertNotNull(users);
        assertEquals(userRequest.getName(), users.getName());
        assertEquals(userRequest.getEmail(), users.getEmail());
        assertEquals(userRequest.getPassword(), users.getPassword());
    }
}