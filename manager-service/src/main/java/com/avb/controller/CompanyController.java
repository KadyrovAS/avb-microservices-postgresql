package com.avb.controller;

import com.avb.model.CompanyDTO;
import com.avb.service.CompanyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/company")
public class CompanyController {
    private static final Logger logger = LoggerFactory.getLogger(CompanyController.class);

    @Autowired
    private CompanyService service;

    @Autowired
    private DiscoveryClient discoveryClient;

    /**
     * Возвращает список всех компаний из базы данных
     *
     * @return
     */
    @GetMapping
    public List<CompanyDTO> getAllCompanies() {
        logger.info("getAllCompanies was called");
        List<CompanyDTO> companies = service.getAllCompanies();
        return companies;
    }

    /**
     * Добавляет компанию в базу данных
     *
     * @param company
     * @return Company
     */
    @PostMapping
    public CompanyDTO addCompany(@RequestBody CompanyDTO company) {
        logger.info("addCompany was called: " + company);
        CompanyDTO createCompany = service.addCompany(company);
        return createCompany;
    }


    /**
     * Возвращает компанию с заданным id
     *
     * @param id
     * @return Company
     */
    @GetMapping("{id}")
    public CompanyDTO getCompanyById(@PathVariable Integer id) {
        logger.info("getCompanyById was called: id = " + id);
        CompanyDTO company = service.getCompanyById(id);
        return company;
    }

    /**
     * Удаляет компанию с заданным id
     *
     * @param id
     * @return Company
     */
    @DeleteMapping("{id}")
    public CompanyDTO deleteCompanyById(@PathVariable Integer id) {
        logger.info("deleteCompanyById was called: id = " + id);
        CompanyDTO company = service.deleteCompanyById(id);
        return company;
    }

    /**
     * Изменяет атрибуты компании в базе данных
     *
     * @param company
     * @return Company
     */
    @PutMapping
    public CompanyDTO editCompany(@RequestBody CompanyDTO company) {
        logger.info("editCompany was called: " + company);
        CompanyDTO companyAfterEdit = service.editCompany(company);
        return companyAfterEdit;
    }
}
