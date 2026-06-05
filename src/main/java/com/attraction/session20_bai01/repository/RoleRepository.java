package com.attraction.session20_bai01.repository;

import com.attraction.session20_bai01.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
}