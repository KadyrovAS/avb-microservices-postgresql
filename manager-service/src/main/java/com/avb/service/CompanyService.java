package com.avb.service;

import com.avb.controller.CompanyController;
import com.avb.model.CompanyDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class CompanyService{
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
    public CompanyDTO addCompany(CompanyDTO company) {
        return restTemplate.postForObject(
                URL_Company,
                company,
                CompanyDTO.class
        );
    }

    /**
     * Возвращает список всех компаний из базы данных
     *
     * @return
     */
    public List<CompanyDTO> getAllCompanies() {
        ResponseEntity<List<CompanyDTO>> response = restTemplate.exchange(
                URL_Company,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<CompanyDTO>>(){
                }
        );
        logger.info("getAllCompanies: " + response.getBody());
        return response.getBody();
    }

    /**
     * Возвращает компанию из базы данных по заданному id
     *
     * @param id
     * @return
     */
    public CompanyDTO getCompanyById(Integer id) {
        CompanyDTO company = restTemplate.getForObject(
                URL_Company + "/" + id,
                CompanyDTO.class
        );
        logger.info("getCompanyById: id = {} {}", id, company);
        return company;
    }

    /**
     * Удаляет компанию из базы данных
     *
     * @param id
     * @return
     */
    public CompanyDTO deleteCompanyById(Integer id) {
        CompanyDTO company = getCompanyById(id);
        restTemplate.delete(URL_Company + "/" + id);
        return company;
    }


    /**
     * Редактирует атрибуты компании в базе данных
     *
     * @param company
     * @return Company
     */
    public CompanyDTO editCompany(CompanyDTO company) {
        ResponseEntity<CompanyDTO> response = restTemplate.exchange(
                URL_Company,
                HttpMethod.PUT,
                new HttpEntity<>(company),
                CompanyDTO.class
        );
        return response.getBody();
    }
}
