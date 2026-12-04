
package com.hireflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.hireflow.entity.Job;

public interface JobRepository extends JpaRepository<Job, Long> {
}
