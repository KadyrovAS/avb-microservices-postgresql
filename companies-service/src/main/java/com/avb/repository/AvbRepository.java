package com.avb.repository;

import com.avb.model.AVBException;
import com.avb.model.CompanyDTO;
import com.avb.model.CompanyWithUsersId;
import com.avb.model.UserDTO;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class AvbRepository{
    private final JdbcTemplate jdbcTemplate;

    public AvbRepository(@Qualifier("avbJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    public List<CompanyDTO> findAllCompanies() {
        List<CompanyDTO> companies = jdbcTemplate.query(
                "SELECT * FROM COMPANIES",
                (rs, rowNow) -> new CompanyDTO(
                        rs.getInt("ID"),
                        rs.getString("NAME"),
                        rs.getDouble("BUDGET")
                )
        );
        return companies;
    }

    public Optional<CompanyDTO> findCompanyById(Integer id) {
        try {
            return Optional.of(jdbcTemplate.queryForObject(
                            "SELECT * FROM COMPANIES WHERE ID = ?",
                            (rs, rowNow) -> new CompanyDTO(
                                    rs.getInt("ID"),
                                    rs.getString("NAME"),
                                    rs.getDouble("BUDGET")
                            ),
                            id
                    )
            );
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }

    }

    public UserDTO findUserById(Integer id) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT * FROM USERS WHERE ID = ?",
                    (rs, rowNow) -> new UserDTO(
                            rs.getInt("ID"),
                            rs.getString("NAME"),
                            rs.getString("FAM"),
                            rs.getString("PHONE_NUMBER"),
                            rs.getInt("COMPANY_ID")
                    ),
                    id
            );
        } catch (EmptyResultDataAccessException e) {
            throw new AVBException("404", "There is no user with id = " + id + " in the database!");
        }
    }

    public CompanyWithUsersId addCompany(CompanyWithUsersId company) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
                    PreparedStatement ps = connection.prepareStatement(
                            "INSERT INTO COMPANY (NAME, BUDGET) VALUES(?, ?)",
                            Statement.RETURN_GENERATED_KEYS
                    );
                    ps.setString(1, company.getName());
                    ps.setDouble(2, company.getBudget());
                    return ps;
                },
                keyHolder);

        company.setId(keyHolder.getKey().intValue());
        return company;
    }

    public void deleteCompanyById(Integer id) {
        jdbcTemplate.update(
                "DELETE FROM COMPANIES WHERE ID = ?",
                    id
        );
    }
}
