package com.avb.service;

import com.avb.model.Company;
import com.avb.model.AVBException;
import com.avb.model.CompanyWithUsersId;
import com.avb.model.User;
import com.avb.repository.AvbRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class CompanyService {
    private final String URL_USERS = "http://users/api";
    private static final Logger logger = LoggerFactory.getLogger(CompanyService.class);

    @Autowired
    private AvbRepository repository;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * Возвращает контроллеру список всех организаций
     */
    public List<Company> findAllCompanies() {
        return repository.findAllCompanies();
    }

    /**
     * Возвращает контроллеру организацию с заданным id
     *
     * @return Company
     */
    public Company findCompanyById(Integer id) {
        return repository.findCompanyById(id).orElse(null);
    }

    /**
     * Добавляет организацию в базу данных
     */
    public CompanyWithUsersId addCompany(CompanyWithUsersId company) {
        logger.info("Service company: {}", company);
        if (company.getId() != null) {
                       throw new AVBException("403",
                        "The operation was rejected! ID must be null for new company!");
        }

        if (company.getUsersId() == null) {
            company.setUsersId(new Integer[0]);
        }

        checkUsers(company);
        return repository.addCompany(company);
    }

    /**
     * Удаляет организацию из базы данных
     *
     * @return Company
     */
    //TODO
    //Необходимо проверить изменения в companyId в таблице users
    public Company deleteCompany(Integer id) {
        Optional<Company> companyOptional = repository.findCompanyById(id);
        if (companyOptional.isEmpty()) {
            throw new AVBException("404", "There is no company with id = " + id + "  in the database!");
        }
        repository.deleteCompanyById(id);
        return companyOptional.get();
    }

    /**
     * Изменяет атрибуты организации в базе данных
     *
     * @return Company
     */
    public CompanyWithUsersId editCompany(CompanyWithUsersId company) {

        if (company.getId() == null) {
            throw new AVBException("403", "To perform this operation, you must specify the company ID!");
        }

        Company companyRepo = findCompanyById(company.getId());
        if (companyRepo == null) {
            throw new AVBException("404", "There is no company with id = " +
                    company.getId() +
                    " in the database!");
        }

        //TODO

        checkUsers(company);
        return repository.save(company);
    }


    /**
     * Проверяет принадлежность работников к заданной организации
     */
    private void checkUsers(CompanyWithUsersId company) {
        logger.info("Company check ...");
        List<Integer> userListId = Arrays.asList(company.getUsersId());

        for (Integer id: userListId){
            User user = repository.findUserById(id);
            //TODO
            //Нужно проверить как работает ситуация когда пользователь не закреплен ни за одной организацией
            if (!Objects.equals(user.getCompanyId(), company.getId())){
                throw new AVBException("403", "The user with id = " +
                        id +
                        " works for another organization.");
            }
        }
    }

    /**
     * Перемещает работников из одной организации в другую
     *
     * @param idTransfer
     */
    public void transferUser(Map<String, Integer> idTransfer) {
        Integer idCompanyFrom = idTransfer.get("idCompanyFrom");
        Integer idCompanyTo = idTransfer.get("idCompanyTo");
        Integer idUser = idTransfer.get("idUser");
        Company companyFrom = null;
        Company companyTo = null;

        if (idCompanyFrom != 0) {
            companyFrom = findById(idCompanyFrom);
            if (companyFrom == null) {
                throw new AVBException("404", "There is no company with id = " +
                        idCompanyFrom +
                        " in the database!");
            }
        }

        if (idCompanyTo != 0) {
            companyTo = findById(idCompanyTo);
            if (companyTo == null) {
                throw new AVBException("404", "There is no company with id = " +
                        idCompanyTo +
                        " in the database!");
            }
        }

        Integer[] usersId;
        if (idCompanyTo != 0) {
            usersId = addToArray(companyTo.getUsersId(), idUser);
            companyTo.setUsersId(usersId);
            repository.save(companyTo);
        }

        if (idCompanyFrom != 0) {
            usersId = removeFromArray(companyFrom.getUsersId(), idUser);
            companyFrom.setUsersId(usersId);
            repository.save(companyFrom);
        }

    }

    /**
     * Добавляет работника в выбранную организацию
     */
    public void addUser(User user) {
        logger.info("addUser: {}", user);
        if (user.getCompanyId() == null) {
            return;
        }

        if (user.getCompanyId() == 0) {
            return;
        }

        Company company = findById(user.getCompanyId());
        if (company == null) {
            throw new AVBException("404", "There is no company with id = " +
                    user.getCompanyId() +
                    " in the database!");
        }

        Integer[] usersId = addToArray(company.getUsersId(), user.getId());
        company.setUsersId(usersId);
        repository.save(company);
    }

    /**
     * Удаляет id работника из массива id выбранной организации
     *
     * @param usersId
     * @param idUser
     * @return
     */
    private Integer[] removeFromArray(Integer[] usersId, Integer idUser) {
        List<Integer> listUsersId = new LinkedList<>(Arrays.stream(usersId).toList());
        listUsersId.remove(idUser);
        return listUsersId.toArray(new Integer[0]);
    }

    /**
     * Добавляет id в массив Integer
     *
     * @param usersId
     * @param idUser
     * @return
     */
    private Integer[] addToArray(Integer[] usersId, Integer idUser) {
        List<Integer> listUsersId = new LinkedList<>(Arrays.stream(usersId).toList());
        if (listUsersId.contains(idUser)) {
            return usersId;
        }
        listUsersId.add(idUser);
        return listUsersId.toArray(new Integer[0]);
    }

}
