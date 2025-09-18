package com.avb.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Company {
    private Integer id;

    private String name;
    private double budget;
    Integer[] usersId;
}
