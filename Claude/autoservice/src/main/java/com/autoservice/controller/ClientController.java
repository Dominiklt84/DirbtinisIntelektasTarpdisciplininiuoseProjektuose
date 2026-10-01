package com.autoservice.controller;

import com.autoservice.entity.Client;
import com.autoservice.service.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public List<Client> getAll(@RequestParam(defaultValue = "true") boolean onlyActive) {
        return clientService.findAll(onlyActive);
    }

    @GetMapping("/{id}")
    public Client getById(@PathVariable Long id) {
        return clientService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Client create(@Valid @RequestBody Client client) {
        return clientService.create(client);
    }

    @PutMapping("/{id}")
    public Client update(@PathVariable Long id, @Valid @RequestBody Client client) {
        return clientService.update(id, client);
    }

    /** Deaktyvuoja klientą; istoriniai duomenys išlieka. */
    @PatchMapping("/{id}/deactivate")
    public Client deactivate(@PathVariable Long id) {
        return clientService.deactivate(id);
    }

    @PatchMapping("/{id}/activate")
    public Client activate(@PathVariable Long id) {
        return clientService.activate(id);
    }
}
