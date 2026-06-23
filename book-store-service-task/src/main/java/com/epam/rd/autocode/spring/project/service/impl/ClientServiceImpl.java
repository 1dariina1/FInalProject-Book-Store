package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final OrderRepository orderRepository;
    private final ModelMapper modelMapper;

    @Override
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public List<ClientDTO> getAllClients() {
        return clientRepository.findAll()
                .stream()
                .map(e -> modelMapper.map(e, ClientDTO.class))
                .toList();
    }

    @Override
    public ClientDTO getClientByEmail(String email) {
        Client client = clientRepository.getClientByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found"));
        return modelMapper.map(client, ClientDTO.class);
    }

    @Override
    public ClientDTO updateClientByEmail(String email, ClientDTO client) {
        Client existing = clientRepository.getClientByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found"));

        existing.setEmail(client.getEmail());
        existing.setName(client.getName());
        existing.setBalance(client.getBalance());

        return modelMapper.map(clientRepository.save(existing), ClientDTO.class);
    }

    @Override
    @Transactional
    public void deleteClientByEmail(String email) {
        orderRepository.deleteAll(orderRepository.getOrdersByClientEmail(email));
        clientRepository.deleteClientByEmail(email);
    }

    @Override
    public ClientDTO addClient(ClientDTO client) {
        if (clientRepository.getClientByEmail(client.getEmail()).isPresent()) {
            throw new AlreadyExistException("Client already exists: " + client.getEmail());
        }
        Client newClient = modelMapper.map(client, Client.class);
        return modelMapper.map(clientRepository.save(newClient), ClientDTO.class);
    }

    @Override
    public ClientDTO getMyProfile(String email) {
        return getClientByEmail(email);
    }

    @Override
    public ClientDTO updateMyProfile(String email, ClientDTO client) {
        return updateClientByEmail(email, client);
    }

    @Override
    @Transactional
    public void deleteMyAccount(String email) {
        orderRepository.deleteAll(orderRepository.getOrdersByClientEmail(email));
        clientRepository.deleteClientByEmail(email);
    }

    @Override
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public void blockClient(String email) {
        Client client = clientRepository.getClientByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found"));
        client.setBlocked(true);
        clientRepository.save(client);
    }

    @Override
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public void unblockClient(String email) {
        Client client = clientRepository.getClientByEmail(email)
                .orElseThrow(() -> new NotFoundException("Client not found"));
        client.setBlocked(false);
        clientRepository.save(client);
    }
}
