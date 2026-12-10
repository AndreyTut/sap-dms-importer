package com.example.sapdms.repository;

import com.example.sapdms.entity.SapObject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SapObjectRepository extends JpaRepository<SapObject, String> {
}
