package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    public ResponseEntity<List<ClientDTO>> getAllClients() {
        return ResponseEntity.ok(clientService.getAllClients());
    }

    @GetMapping("/me")
    public ResponseEntity<ClientDTO> getMyProfile(Principal principal) {
        return ResponseEntity.ok(clientService.getMyProfile(principal.getName()));
    }

    @PutMapping("/me")
    public ResponseEntity<ClientDTO> updateMyProfile(@RequestBody @Valid ClientDTO client, Principal principal) {
        return ResponseEntity.ok(clientService.updateMyProfile(principal.getName(), client));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMyAccount(Principal principal) {
        clientService.deleteMyAccount(principal.getName());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{email}/block")
    public ResponseEntity<Void> blockClient(@PathVariable String email) {
        clientService.blockClient(email);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{email}/unblock")
    public ResponseEntity<Void> unblockClient(@PathVariable String email) {
        clientService.unblockClient(email);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{email}")
    public ResponseEntity<ClientDTO> getClientByEmail(@PathVariable String email) {
        return ResponseEntity.ok(clientService.getClientByEmail(email));
    }

    @PutMapping("/{email}")
    public ResponseEntity<ClientDTO> updateClientByEmail(@PathVariable String email, @RequestBody @Valid ClientDTO client) {
        return ResponseEntity.ok(clientService.updateClientByEmail(email, client));
    }

    @DeleteMapping("/{email}")
    public ResponseEntity<Void> deleteClientByEmail(@PathVariable String email) {
        clientService.deleteClientByEmail(email);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<ClientDTO> addClient(@RequestBody @Valid ClientDTO client) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.addClient(client));
    }
}
