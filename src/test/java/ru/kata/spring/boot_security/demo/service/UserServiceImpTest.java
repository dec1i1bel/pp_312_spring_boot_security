package ru.kata.spring.boot_security.demo.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import ru.kata.spring.boot_security.demo.dao.UserDao;
import ru.kata.spring.boot_security.demo.model.User;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Сервис только делегирует вызовы в DAO, поэтому проверяем:
 * 1) DAO вызван с нужными аргументами;
 * 2) сервис вернул ровно то, что отдал DAO;
 * 3) исключения DAO не проглатываются.
 * Уникальность email/phone обеспечивает БД, валидацию полей проверяет UserValidationTest.
 */
@ExtendWith(MockitoExtension.class)
public class UserServiceImpTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserServiceImp userService;

    private String validEmail;
    private User validUser;
    private User expectedUser;

    @BeforeEach
    void setUp() {
        String validName = "Тест Тестов";
        String validPhone = "+79112223344";
        validEmail = "test@mail.ru";
        String validPassword = "$2a$04$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
        validUser = new User(validName, validPhone, validEmail, validPassword);
        expectedUser = new User(1L, validName, validPhone, validEmail, validPassword);
    }

    @DisplayName("User add: delegates to DAO")
    @Test
    void addUser_delegatesToDao() {
        userService.add(validUser);
        verify(userDao, times(1)).add(validUser);
    }

    @DisplayName("User add: propagates DataIntegrityViolationException from DAO")
    @Test
    void addUser_propagatesDaoException() {
        doThrow(new DataIntegrityViolationException("Duplicate entry")).when(userDao).add(validUser);

        assertThrows(DataIntegrityViolationException.class, () -> userService.add(validUser));
    }

    @DisplayName("User update: delegates to DAO")
    @Test
    void updateUser_delegatesToDao() {
        userService.update(expectedUser);
        verify(userDao, times(1)).update(expectedUser);
    }

    @DisplayName("User update: propagates DataIntegrityViolationException from DAO")
    @Test
    void updateUser_propagatesDaoException() {
        doThrow(new DataIntegrityViolationException("Duplicate entry")).when(userDao).update(expectedUser);

        assertThrows(DataIntegrityViolationException.class, () -> userService.update(expectedUser));
    }

    @DisplayName("User delete: delegates to DAO with the same id")
    @Test
    void deleteUser_delegatesToDao() {
        userService.delete(1L);
        verify(userDao, times(1)).delete(1L);
    }

    @DisplayName("User findById: found, returns User from DAO")
    @Test
    void findById_userFound() {
        when(userDao.findById(1L)).thenReturn(expectedUser);

        User actual = userService.findById(1L);

        assertSame(expectedUser, actual);
        verify(userDao, times(1)).findById(1L);
    }

    @DisplayName("User findById: not found, returns null")
    @Test
    void findById_userNotFound() {
        when(userDao.findById(999L)).thenReturn(null);

        User actual = userService.findById(999L);

        assertNull(actual);
        verify(userDao, times(1)).findById(999L);
    }

    @DisplayName("User findByEmail: found, returns User from DAO")
    @Test
    void findByEmail_userFound() {
        when(userDao.findByEmail(validEmail)).thenReturn(expectedUser);

        User actual = userService.findByEmail(validEmail);

        assertSame(expectedUser, actual);
        verify(userDao, times(1)).findByEmail(validEmail);
    }

    @DisplayName("User findByEmail: not found, returns null")
    @Test
    void findByEmail_userNotFound() {
        String emailNotExists = "not_existed@mail.ru";
        when(userDao.findByEmail(emailNotExists)).thenReturn(null);

        User actual = userService.findByEmail(emailNotExists);

        assertNull(actual);
        verify(userDao, times(1)).findByEmail(emailNotExists);
    }

    @DisplayName("User findAll: returns the list from DAO")
    @Test
    void findAll_usersFound() {
        List<User> users = List.of(expectedUser, new User(2L, "Тест 2", "+79887776655", "test2@mail.ru"));
        when(userDao.findAll()).thenReturn(users);

        List<User> actual = userService.findAll();

        assertSame(users, actual);
        verify(userDao, times(1)).findAll();
    }

    @DisplayName("User findAll: returns empty list when DAO has none")
    @Test
    void findAll_usersNotFound() {
        when(userDao.findAll()).thenReturn(Collections.emptyList());

        List<User> actual = userService.findAll();

        assertTrue(actual.isEmpty());
        verify(userDao, times(1)).findAll();
    }
}
