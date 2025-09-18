package com.avb.service;

import com.avb.model.Company;
import com.avb.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;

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
    public User addUser(User user) {
        user = restTemplate.postForObject(
                URL_USERS,
                user,
                User.class
        );
        return user;
    }

    /**
     * Возвращает всех работников, зарегистрированных в базе данных
     *
     * @return
     */
    public User[] getAllUsers() {
        return restTemplate.getForObject(
                URL_USERS,
                User[].class
        );
    }


    /**
     * Возвращает работника из базы данных с заданным id
     *
     * @param id
     * @return User
     */
    public User getUserById(Integer id) {
        return restTemplate.getForObject(
                URL_USERS + "/" + id,
                User.class
        );
    }


    /**
     * Удаляет работника из базы данных с заданным id
     *
     * @param id
     * @return
     */
    public User deleteUserById(Integer id) {
        User user = getUserById(id);
        restTemplate.delete(URL_USERS + "/" + id);
        deleteUserFromCompany(user);
        return user;
    }

    /**
     * Удаляет работника из списков организации
     *
     * @param user
     */
    private void deleteUserFromCompany(User user) {
        Company company = companyService.getCompanyById(user.getCompanyId());
        Integer[] usersId = company.getUsersId();
        company.setUsersId(
                Arrays.stream(usersId)
                        .filter(userId -> !userId.equals((user.getId())))
                        .toArray(Integer[]::new)
        );
        companyService.editCompany(company);
    }

//    private void addUserToCompany(User user) {
//        Integer companyId = user.getCompanyId();
//        Company company = companyService.getCompanyById(companyId);
//
//        addUserToCompany(company, user);
//    }

    /**
     * Добавляет работника в списки организации
     * @param user
     */

//    private void addUserToCompany(Company company, User user) {
//        for (Integer id : company.getUsersId()) {
//            if (id == user.getId()) {
//                return;
//            }
//        }
//
//        Integer[] usersIdOld = company.getUsersId();
//        Integer[] usersId = new Integer[usersIdOld.length + 1];
//        for (int i = 0; i < usersId.length - 1; i++) {
//            usersId[i] = usersIdOld[i];
//        }
//        usersId[usersIdOld.length] = user.getId();
//
//        company.setUsersId(usersId);
//        companyService.editCompany(company);
//    }

    /**
     * Редактирует атрибуты работника в базе данных
     *
     * @param user
     * @return
     */
    public User editUser(User user) {
        ResponseEntity<User> response = restTemplate.exchange(
                URL_USERS,
                HttpMethod.PUT,
                new HttpEntity<>(user),
                User.class
        );
        return response.getBody();
    }
}
