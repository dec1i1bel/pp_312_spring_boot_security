package ru.kata.spring.boot_security.demo.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Service;
import ru.kata.spring.boot_security.demo.model.Role;

import java.util.Optional;

@Service
public interface RoleRepository extends CrudRepository<Role, Long> {
//    CrudRepository подтянет типовые CRUD-методы через Spring Data вместе с реализацией

//    Благодаря соглашению об именовании методов CrudRepository поймёт, что мы хотим найти сущность по имени
    Optional<Role> findByName(String name);
}
