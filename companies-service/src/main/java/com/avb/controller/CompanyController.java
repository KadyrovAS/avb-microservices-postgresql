package com.avb.controller;

import com.avb.model.CompanyDTO;
import com.avb.model.AVBException;
import com.avb.model.CompanyWithUsersId;
import com.avb.model.UserDTO;
import com.avb.service.CompanyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CompanyController {
    private static final Logger logger = LoggerFactory.getLogger(CompanyController.class);
    @Autowired
    private CompanyService service;

    /**
     * Возвращает все компании, зарегистрированные в базе данных
     *
     * @return List<Company>
     */
    @GetMapping
    public ResponseEntity<List<CompanyDTO>> getCompanies() {
        logger.info("@GetMapping findAllCompanies...");
        List<CompanyDTO> companies = service.findAllCompanies();
        if (companies.isEmpty()) {
            throw new AVBException("404", "There are no companies in the database!");
        }
        return ResponseEntity.ok(companies);
    }

    /**
     * Возвращает компанию с заданным id
     *
     * @param id - id Компании
     * @return Company
     */
    @GetMapping("{id}")
    public ResponseEntity<CompanyDTO> getCompany(@PathVariable Integer id) {
        CompanyDTO company = service.findCompanyById(id);
        if (company == null) {
            throw new AVBException("404", "There is no company with id = " + id + "  in the database!");
        }
        return ResponseEntity.ok(company);
    }

    /**
     * Добавление компании в базу данных
     *
     * @return Company
     */
    @PostMapping
    public ResponseEntity<CompanyWithUsersId> addCompany(@RequestBody CompanyWithUsersId company) {
        logger.info("PostMapping company: {}", company);
        service.addCompany(company);
        return ResponseEntity.ok(company);
    }

    /**
     * Удаление компании с заданным id из базы данных
     *
     * @return Company
     */
    @DeleteMapping("{id}")
    public ResponseEntity<CompanyDTO> deleteCompany(@PathVariable int id) {
        CompanyDTO company = service.deleteCompany(id);
        return ResponseEntity.ok(company);
    }

    /**
     * Редактирование компании в базе данных
     *
     * @return Company
     */
    @PutMapping
    public ResponseEntity<CompanyDTO> editCompany(@RequestBody CompanyDTO company) {
        CompanyDTO com = service.editCompany(company);
        return ResponseEntity.ok(com);
    }


    /**
     * Перемещение user из одной компании в другую
     */
    @PostMapping("/transferUser")
    public void transferUser(@RequestBody Map<String, Integer> idTransfer) {
        service.transferUser(idTransfer);
    }

    /**
     * Добавление работника в компанию
     */
    @PostMapping("/addUser")
    public void addUser(@RequestBody UserDTO user) {
        service.addUser(user);
    }

}