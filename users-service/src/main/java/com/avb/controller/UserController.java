package com.avb.controller;

import com.avb.model.AVBException;
import com.avb.model.Company;
import com.avb.model.User;
import com.avb.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    @Autowired
    private UserService service;

    /**
     * Возвращает список всех работников из базы данных
     *
     * @return
     */
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = service.findAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * Возвращает работника из базы данных по заданному id
     *
     * @param id
     * @return
     */
    @GetMapping("{id}")
    public ResponseEntity<User> getUser(@PathVariable Integer id) {
        User user = service.findById(id);
        if (user == null) {
            throw new AVBException("404", "There is no user with id = " + id + "  in the database!");
        }
        return ResponseEntity.ok(user);
    }

    /**
     * Осуществляет проверку принадлежности работника к другой организации
     *
     * @param company
     */
//    @PostMapping("/check")
//    public void checkUsers(@RequestBody Company company) {
//        service.checkUsers(company);
//    }

    /**
     * Добавляет работника в базу данных
     *
     * @param user
     * @return
     */
    @PostMapping
    public ResponseEntity<User> addUser(@RequestBody User user) {
        service.addUser(user);
        return ResponseEntity.ok(user);
    }

    /**
     * Удаляет работника с заданным id из базы данных
     *
     * @param id
     * @return
     */
    @DeleteMapping("{id}")
    public ResponseEntity<User> deleteUser(@PathVariable int id) {
        User user = service.deleteUser(id);
        return ResponseEntity.ok(user);
    }

    /**
     * Удаляет работника из списков организации
     *
     * @param company
     * @return
     */
//    @DeleteMapping("/company")
//    public ResponseEntity<List<User>> deleteUsersWithCompany(@RequestBody Company company) {
//        logger.info("@DeleteMapping company: {}", company);
//        List<User> users = service.deleteUsersWithCompany(company);
//        return ResponseEntity.ok(users);
//    }

    /**
     * Редактирует атрибуты работника с заданным id
     *
     * @param user
     * @return
     */
    @PutMapping
    public ResponseEntity<User> editUser(@RequestBody User user) {
        logger.info("@PutMapping user: {}", user);
        service.edit(user);
        return ResponseEntity.ok(user);
    }
}
