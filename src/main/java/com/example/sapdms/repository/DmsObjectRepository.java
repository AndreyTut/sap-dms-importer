package com.example.sapdms.repository;

import com.example.sapdms.entity.DmsObject;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DmsObjectRepository extends JpaRepository<DmsObject, String> {
}
