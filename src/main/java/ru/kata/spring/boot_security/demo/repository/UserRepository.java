package ru.kata.spring.boot_security.demo.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Service;
import ru.kata.spring.boot_security.demo.model.User;

import java.util.Optional;

@Service
public interface UserRepository extends CrudRepository<User, Long> {
//    Spring Data через CrudRepository поймёт, что мы ищем юзера по email благодаря соглашению об именовании методов
    Optional<User> findByEmail(String email);
}
