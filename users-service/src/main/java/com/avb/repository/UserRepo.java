package com.avb.repository;

import com.avb.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepo extends JpaRepository<User, Integer>{
        List<User> findByCompanyId(Integer companyId);
}
