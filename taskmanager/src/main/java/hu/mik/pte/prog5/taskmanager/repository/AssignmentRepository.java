package hu.mik.pte.prog5.taskmanager.repository;

import hu.mik.pte.prog5.taskmanager.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByArchivedFalse();
    List<Assignment> findByArchivedFalseAndCreatedBy_Id(Long instructorId);
}
