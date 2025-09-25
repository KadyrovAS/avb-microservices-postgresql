package com.avb.service;

import com.avb.model.CompanyDTO;
import com.avb.model.UserDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class UserService {
    private final String URL_USERS = "http://users/api";
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private CompanyService companyService;

    /**
     * Добавляет работника в базу данных
     *
     * @param user
     * @return
     */
    public UserDTO addUser(UserDTO user) {
        user = restTemplate.postForObject(
                URL_USERS,
                user,
                UserDTO.class
        );
        logger.info("addUser: " + user);
        return user;
    }

    /**
     * Возвращает всех работников, зарегистрированных в базе данных
     *
     * @return
     */
    public List<UserDTO> getAllUsers() {
        ResponseEntity<List<UserDTO>> response = restTemplate.exchange(
                URL_USERS,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<UserDTO>>() {}
        );
        logger.info("getAllUsers: " + response.getBody());
        return response.getBody();
    }


    /**
     * Возвращает работника из базы данных с заданным id
     *
     * @param id
     * @return User
     */
    public UserDTO getUserById(Integer id) {
        return restTemplate.getForObject(
                URL_USERS + "/" + id,
                UserDTO.class
        );
    }


    /**
     * Удаляет работника из базы данных с заданным id
     *
     * @param id
     * @return
     */
    public UserDTO deleteUserById(Integer id) {
        UserDTO user = getUserById(id);
        restTemplate.delete(URL_USERS + "/" + id);
        deleteUserFromCompany(user);
        return user;
    }

    /**
     * Удаляет работника из списков организации
     *
     * @param user
     */
    private void deleteUserFromCompany(UserDTO user) {
        CompanyDTO company = companyService.getCompanyById(user.getCompanyId());
        List<Integer> usersId = company.getUsersId();
        company.setUsersId(
                        usersId.stream()
                        .filter(userId -> !userId.equals((user.getId())))
                        .toList()
        );
        logger.info("deleteUserFromCompany: id = " + user.getId());
        companyService.editCompany(company);
    }

    /**
     * Редактирует атрибуты работника в базе данных
     *
     * @param user
     * @return
     */
    public UserDTO editUser(UserDTO user) {
        ResponseEntity<UserDTO> response = restTemplate.exchange(
                URL_USERS,
                HttpMethod.PUT,
                new HttpEntity<>(user),
                UserDTO.class
        );
        return response.getBody();
    }
}
