package com.avb.repository;

import com.avb.model.UserDTO;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepo extends JpaRepository<UserDTO, Integer>{
        List<UserDTO> findByCompanyId(Integer companyId);
}
