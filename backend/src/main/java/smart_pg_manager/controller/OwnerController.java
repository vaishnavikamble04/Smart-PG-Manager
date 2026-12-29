package smart_pg_manager.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import smart_pg_manager.model.Owner;
import smart_pg_manager.service.OwnerService;

@RestController
@RequestMapping("/api/owners")
@CrossOrigin(origins = "*")
public class OwnerController {

    private final OwnerService ownerService;

    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Owner owner) {

        try {

            Owner savedOwner =
                    ownerService.registerOwner(owner);

            return ResponseEntity.ok(savedOwner);

        } catch (Exception e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Owner owner) {

        try {

            Owner loggedInOwner =
                    ownerService.loginOwner(
                            owner.getEmail(),
                            owner.getPassword()
                    );

            return ResponseEntity.ok(loggedInOwner);

        } catch (Exception e) {

            return ResponseEntity
                    .status(401)
                    .body(e.getMessage());
        }
    }
}