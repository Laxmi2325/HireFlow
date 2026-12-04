
package com.hireflow.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.hireflow.entity.Evaluation;

public interface EvaluationRepository extends JpaRepository<Evaluation, Long> {

    List<Evaluation> findByCandidateId(Long candidateId);

}
