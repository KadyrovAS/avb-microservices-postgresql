package com.avb.service;

import com.avb.model.AVBException;
import com.avb.model.CompanyDTO;
import com.avb.model.UserDTO;
import com.avb.repository.UserRepo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final String URL_Company = "http://companies/api";

    @Autowired
    private UserRepo repository;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * Возвращает список всех работников, зарегистрированных в базе данных
     *
     * @return
     */
    public List<UserDTO> findAllUsers() {
        List<UserDTO> users = repository.findAll();
        if (users.isEmpty()) {
            throw new AVBException("404", "There are no users in the database!");
        }

        return users;
    }


    /**
     * Возвращает работника из базы данных с заданным id
     *
     * @param id
     * @return
     */
    public UserDTO findById(Integer id) {
        return repository.findById(id).orElse(null);
    }

    /**
     * Добавляет работника в базу данных
     *
     * @param user
     */
    public void addUser(UserDTO user) {
        logger.info("addUser: {}", user);
        if (user.getId() != null) {
            UserDTO userInDataBase = findById(user.getId());
            if (userInDataBase != null) {
                throw new AVBException("403",
                        "The operation was rejected! The user with id = " +
                                user.getId() +
                                " is already registered in the database!");
            }
        }

        if (user.getCompanyId() == null) {
            user.setCompanyId(0);
        }

        if (user.getCompanyId() != 0) {
            restTemplate.getForObject(
                    URL_Company + "/" + user.getCompanyId(),
                    CompanyDTO.class
            );
        }
            user = repository.save(user);

            restTemplate.postForObject(
                    URL_Company + "/addUser",
                    user,
                    UserDTO.class
            );
    }

    /**
     * Удаляет работника из базы данных
     *
     * @param id
     * @return
     */
    public UserDTO deleteUser(Integer id) {
        Optional<UserDTO> userOptional = repository.findById(id);
        if (userOptional.isEmpty()) {
            throw new AVBException("404", "There is no user with id = " + id + "  in the database!");
        }

        Map<String, Integer> idTransfer = new HashMap<>();
        idTransfer.put("idCompanyFrom", userOptional.get().getCompanyId());
        idTransfer.put("idCompanyTo", 0);
        idTransfer.put("idUser", userOptional.get().getId());
        restTemplate.postForObject(
                URL_Company + "/transferUser",
                idTransfer,
                HashMap.class
        );

        repository.deleteById(id);
        return userOptional.get();
    }

    /**
     * Удаляет работников из списков компании
     *
     * @param company
     * @return
     */
    public List<UserDTO> deleteUsersWithCompany(CompanyDTO company) {
        List<UserDTO> listUsers = new LinkedList<>();
        for (Integer userId : company.getUsersId()) {
            UserDTO user = findById(userId);
            user.setCompanyId(0);
            repository.save(user);
            listUsers.add(user);
        }
        return listUsers;
    }

    /**
     * Редактирует атрибуты работника
     *
     * @param user
     */
    public void edit(UserDTO user) {
        if (user.getId() == null) {
            throw new AVBException("404", "There is no user with id = null in the database!");
        }
        UserDTO userRepo = findById(user.getId());
        if (userRepo == null) {
            throw new AVBException("404", "There is no user with id = " + user.getId() + " in the database!");
        }

        if (!Objects.equals(user.getCompanyId(), userRepo.getCompanyId())) {
            Map<String, Integer> idTransfer = new HashMap<>();
            idTransfer.put("idCompanyFrom", userRepo.getCompanyId());
            idTransfer.put("idCompanyTo", user.getCompanyId());
            idTransfer.put("idUser", user.getId());
            restTemplate.postForObject(
                    URL_Company + "/transferUser",
                    idTransfer,
                    HashMap.class
            );
        }
        repository.save(user);
    }

    /**
     * Проверяет принадлежность работника к другим организациям
     *
     * @param company
     */
    public void checkUsers(CompanyDTO company) {
        Integer[] usersId = company.getUsersId();
        Integer companyId = company.getId();
        for (Integer id : usersId) {
            UserDTO user = findById(id);
            if (user == null) {
                throw new AVBException("404", "There is no user with id = " + id + " in the database!");
            } else if (!Objects.equals(user.getCompanyId(), companyId)) {
                throw new AVBException("403", "The user with id = " +
                        id +
                        " works for another organization.");
            }
        }
    }
}
