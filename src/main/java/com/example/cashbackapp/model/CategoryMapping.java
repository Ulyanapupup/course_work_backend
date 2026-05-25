package com.example.cashbackapp.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class CategoryMapping {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Category productCategory;

    @ManyToOne
    private Category cashbackCategory;
}
