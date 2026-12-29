package smart_pg_manager.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import smart_pg_manager.model.Owner;
import smart_pg_manager.repository.OwnerRepository;

@Service
public class OwnerService {

    private final OwnerRepository ownerRepository;
    private final PasswordEncoder passwordEncoder;

    public OwnerService(
            OwnerRepository ownerRepository,
            PasswordEncoder passwordEncoder) {

        this.ownerRepository = ownerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Owner registerOwner(Owner owner) {

        if (ownerRepository.existsByEmail(owner.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        if (owner.getPassword() == null ||
            owner.getPassword().isBlank()) {

            throw new RuntimeException("Password is required");
        }

        owner.setPassword(
                passwordEncoder.encode(owner.getPassword())
        );

        return ownerRepository.save(owner);
    }

    public Owner loginOwner(String email, String password) {

        Owner owner = ownerRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Invalid email or password"));

        if (owner.getPassword() == null ||
            !passwordEncoder.matches(
                    password,
                    owner.getPassword())) {

            throw new RuntimeException("Invalid email or password");
        }

        return owner;
    }
}