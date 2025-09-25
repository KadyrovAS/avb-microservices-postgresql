package com.avb.controller;

import com.avb.model.UserDTO;
import com.avb.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    private static final Logger logger = LoggerFactory.getLogger(CompanyController.class);

    @Autowired
    private UserService service;

    @Autowired
    private DiscoveryClient discoveryClient;

    /**
     * Добавляет работника в базу данных
     *
     * @param user
     * @return
     */
    @PostMapping
    public UserDTO addUser(@RequestBody UserDTO user) {
        logger.info("addUser was called: " + user);
        UserDTO userCreated = service.addUser(user);
        return userCreated;
    }

    /**
     * Возвращает список всех работников из базы данных
     *
     * @return
     */
    @GetMapping
    public List<UserDTO> getAllUsers() {
        logger.info("getAllUsers was called");
        List<UserDTO> users = service.getAllUsers();
        return users;
    }

    /**
     * Возвращает работника из базы данных с заданным id
     *
     * @param id
     * @return User
     */
    @GetMapping("{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Integer id) {
        UserDTO user = service.getUserById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * Удаляет работника из базы данных с заданным id
     *
     * @param id
     * @return User
     */
    @DeleteMapping("{id}")
    public ResponseEntity<UserDTO> deleteUserById(@PathVariable Integer id) {
        UserDTO user = service.deleteUserById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * Изменяет атрибуты работника
     *
     * @param user
     * @return
     */
    @PutMapping
    public ResponseEntity<UserDTO> editUser(@RequestBody UserDTO user) {
        UserDTO userAfterEdit = service.editUser(user);
        return ResponseEntity.ok(user);
    }
}
