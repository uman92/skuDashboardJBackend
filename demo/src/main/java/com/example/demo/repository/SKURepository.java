package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.SKUEntity;

public interface SKURepository extends JpaRepository<SKUEntity, String> {
}


