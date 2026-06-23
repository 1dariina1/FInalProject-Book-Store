package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;

import java.util.List;

public interface ClientService {

    List<ClientDTO> getAllClients();
    ClientDTO getClientByEmail(String email);
    ClientDTO updateClientByEmail(String email, ClientDTO client);
    void deleteClientByEmail(String email);
    ClientDTO addClient(ClientDTO client);

    ClientDTO getMyProfile(String email);
    ClientDTO updateMyProfile(String email, ClientDTO client);
    void deleteMyAccount(String email);
    void blockClient(String email);
    void unblockClient(String email);
}
