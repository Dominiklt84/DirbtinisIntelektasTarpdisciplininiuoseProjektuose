package com.autoservice.service;

import com.autoservice.entity.Client;
import com.autoservice.exception.ResourceNotFoundException;
import com.autoservice.repository.ClientRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public List<Client> findAll(boolean onlyActive) {
        return onlyActive ? clientRepository.findByActiveTrue() : clientRepository.findAll();
    }

    public Client findById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Klientas nerastas, id=" + id));
    }

    public Client create(Client client) {
        if (client.getEmail() != null && clientRepository.findByEmail(client.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Klientas su tokiu el. paštu jau egzistuoja");
        }
        client.setActive(true);
        return clientRepository.save(client);
    }

    public Client update(Long id, Client data) {
        Client existing = findById(id);
        existing.setFirstName(data.getFirstName());
        existing.setLastName(data.getLastName());
        existing.setPhone(data.getPhone());
        existing.setEmail(data.getEmail());
        existing.setAddress(data.getAddress());
        return clientRepository.save(existing);
    }

    /**
     * "Minkštas" trynimas — klientas deaktyvuojamas, bet jo automobilių
     * ir remontų istorija išlieka (DB pusėje tai užtikrina ON DELETE RESTRICT).
     */
    public Client deactivate(Long id) {
        Client existing = findById(id);
        existing.setActive(false);
        return clientRepository.save(existing);
    }

    public Client activate(Long id) {
        Client existing = findById(id);
        existing.setActive(true);
        return clientRepository.save(existing);
    }
}
