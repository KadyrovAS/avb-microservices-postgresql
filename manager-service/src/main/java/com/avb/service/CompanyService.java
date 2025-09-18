package com.avb.service;

import com.avb.controller.CompanyController;
import com.avb.model.Company;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class CompanyService {
    private final String URL_Company = "http://companies/api";
    private final String URL_USERS = "http://users/api";

    private static final Logger logger = LoggerFactory.getLogger(CompanyController.class);

    @Autowired
    private RestTemplate restTemplate;

    /**
     * Добавляет компанию в базу данных
     *
     * @param company
     * @return
     */
    public Company addCompany(Company company) {
        return restTemplate.postForObject(
                URL_Company,
                company,
                Company.class
        );
    }

    /**
     * Возвращает список всех компаний из базы данных
     *
     * @return
     */
    public Company[] getAllCompanies() {
        return restTemplate.getForObject(
                URL_Company,
                Company[].class
        );
    }

    /**
     * Возвращает компанию из базы данных по заданному id
     *
     * @param id
     * @return
     */
    public Company getCompanyById(Integer id) {
        return restTemplate.getForObject(
                URL_Company + "/" + id,
                Company.class
        );
    }

    /**
     * Удаляет компанию из базы данных
     *
     * @param id
     * @return
     */
    public Company deleteCompanyById(Integer id) {
        Company company = getCompanyById(id);
        restTemplate.delete(URL_Company + "/" + id);
        return company;
    }


    /**
     * Редактирует атрибуты компании в базе данных
     *
     * @param company
     * @return Company
     */
    public Company editCompany(Company company) {
        ResponseEntity<Company> response = restTemplate.exchange(
                URL_Company,
                HttpMethod.PUT,
                new HttpEntity<>(company),
                Company.class
        );
        return response.getBody();
    }
}
