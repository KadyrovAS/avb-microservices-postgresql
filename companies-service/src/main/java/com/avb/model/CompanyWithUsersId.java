package com.avb.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompanyWithUsersId{
    private Integer id;
    private String name;
    private double budget;
    private Integer[] usersId;
}
