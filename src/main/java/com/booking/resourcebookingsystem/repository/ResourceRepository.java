package com.booking.resourcebookingsystem.repository;

import com.booking.resourcebookingsystem.entity.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResourceRepository extends JpaRepository<Resource, Long> {
    Page<Resource> findByAvailable(boolean available, Pageable pageable);
}
