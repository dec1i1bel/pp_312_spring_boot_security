package ru.kata.spring.boot_security.demo.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RoleTest {

    @DisplayName("Role.getAuthority: adds ROLE_ prefix only when it is missing")
    @ParameterizedTest
    @CsvSource({
            "USER,       ROLE_USER",
            "ADMIN,      ROLE_ADMIN",
            "ROLE_USER,  ROLE_USER",
            "ROLE_ADMIN, ROLE_ADMIN"
    })
    void getAuthority_addsPrefixIfMissing(String name, String expectedAuthority) {
        assertEquals(expectedAuthority, new Role(name).getAuthority());
    }
}
