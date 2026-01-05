package hu.mik.pte.prog5.taskmanager.controller;

import hu.mik.pte.prog5.taskmanager.security.AppUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class MeController {

    @GetMapping("/api/me")
    public MeDTO me(@AuthenticationPrincipal AppUserDetails current) {
        return new MeDTO(
                current.getUserId(),
                current.getUser().getName(),
                current.getUsername(),
                current.getRole().name()
        );
    }

    public record MeDTO(Long id, String name, String email, String role) {}
}
