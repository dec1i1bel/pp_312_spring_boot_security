package ru.kata.spring.boot_security.demo.configs;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.repository.UserRepository;

import java.util.HashSet;
import java.util.Set;

/**
 * Заполнение таблиц тестовыми данными происходит после их создания Hibernate
 */
@Component
public class TestDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public TestDataInitializer(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));
        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_USER")));

        createIfAbsent("Admin", "+79990000000", "admin@mail.ru", Set.of(adminRole, userRole), "admin");
        createIfAbsent("User 1", "+79990000001", "user1@mail.ru", Set.of(userRole), "user1");
        createIfAbsent("User 2", "+79990000002", "user2@mail.ru", Set.of(userRole), "user2");
    }

    private void createIfAbsent(String name, String phone, String email, Set<Role> roles, String rawPassword) {
        if (userRepository.findByEmail(email).isPresent()) {
            return;
        }
        User user = new User(name, phone, email);
        user.setRoles(new HashSet<>(roles));
        user.setPassword(passwordEncoder.encode(rawPassword));
        userRepository.save(user);
    }
}
