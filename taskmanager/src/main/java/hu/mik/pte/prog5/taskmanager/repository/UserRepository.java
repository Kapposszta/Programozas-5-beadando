package hu.mik.pte.prog5.taskmanager.repository;

import hu.mik.pte.prog5.taskmanager.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
}
