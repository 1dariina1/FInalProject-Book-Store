package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.impl.ClientServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client client;
    private ClientDTO clientDTO;

    @BeforeEach
    void setUp() {
        client = new Client(1L, "test@test.com", "hashed", "Test User", BigDecimal.valueOf(100), Role.CUSTOMER);
        clientDTO = new ClientDTO();
        clientDTO.setEmail("test@test.com");
        clientDTO.setName("Test User");
        clientDTO.setBalance(BigDecimal.valueOf(100));
    }

    @Test
    void getAllClients_returnsList() {
        when(clientRepository.findAll()).thenReturn(List.of(client));
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(clientDTO);

        List<ClientDTO> result = clientService.getAllClients();

        assertEquals(1, result.size());
    }

    @Test
    void getClientByEmail_found_returnsDTO() {
        when(clientRepository.getClientByEmail("test@test.com")).thenReturn(Optional.of(client));
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(clientDTO);

        ClientDTO result = clientService.getClientByEmail("test@test.com");

        assertNotNull(result);
        assertEquals("test@test.com", result.getEmail());
    }

    @Test
    void getClientByEmail_notFound_throwsNotFoundException() {
        when(clientRepository.getClientByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> clientService.getClientByEmail("unknown@test.com"));
    }

    @Test
    void addClient_newClient_returnsSavedDTO() {
        when(clientRepository.getClientByEmail(clientDTO.getEmail())).thenReturn(Optional.empty());
        when(modelMapper.map(clientDTO, Client.class)).thenReturn(client);
        when(clientRepository.save(client)).thenReturn(client);
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(clientDTO);

        ClientDTO result = clientService.addClient(clientDTO);

        assertNotNull(result);
        verify(clientRepository).save(client);
    }

    @Test
    void addClient_existingClient_throwsAlreadyExistException() {
        when(clientRepository.getClientByEmail(clientDTO.getEmail())).thenReturn(Optional.of(client));

        assertThrows(AlreadyExistException.class, () -> clientService.addClient(clientDTO));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void updateClientByEmail_updatesNameAndBalance() {
        when(clientRepository.getClientByEmail("test@test.com")).thenReturn(Optional.of(client));
        when(clientRepository.save(client)).thenReturn(client);
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(clientDTO);

        ClientDTO result = clientService.updateClientByEmail("test@test.com", clientDTO);

        assertNotNull(result);
        verify(clientRepository).save(client);
    }

    @Test
    void updateClientByEmail_notFound_throwsNotFoundException() {
        when(clientRepository.getClientByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> clientService.updateClientByEmail("unknown@test.com", clientDTO));
    }

    @Test
    void deleteClientByEmail_deletesOrdersThenClient() {
        when(orderRepository.getOrdersByClientEmail("test@test.com")).thenReturn(List.of());

        clientService.deleteClientByEmail("test@test.com");

        verify(orderRepository).deleteAll(List.of());
        verify(clientRepository).deleteClientByEmail("test@test.com");
    }

    @Test
    void blockClient_found_setsBlocked() {
        when(clientRepository.getClientByEmail("test@test.com")).thenReturn(Optional.of(client));

        clientService.blockClient("test@test.com");

        assertTrue(client.isBlocked());
        verify(clientRepository).save(client);
    }

    @Test
    void blockClient_notFound_throwsNotFoundException() {
        when(clientRepository.getClientByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> clientService.blockClient("unknown@test.com"));
    }

    @Test
    void unblockClient_found_setsUnblocked() {
        client.setBlocked(true);
        when(clientRepository.getClientByEmail("test@test.com")).thenReturn(Optional.of(client));

        clientService.unblockClient("test@test.com");

        assertFalse(client.isBlocked());
        verify(clientRepository).save(client);
    }

    @Test
    void unblockClient_notFound_throwsNotFoundException() {
        when(clientRepository.getClientByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> clientService.unblockClient("unknown@test.com"));
    }

    @Test
    void getMyProfile_returnsClientDTO() {
        when(clientRepository.getClientByEmail("test@test.com")).thenReturn(Optional.of(client));
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(clientDTO);

        ClientDTO result = clientService.getMyProfile("test@test.com");

        assertNotNull(result);
        assertEquals("test@test.com", result.getEmail());
    }

    @Test
    void updateMyProfile_delegatesToUpdateClientByEmail() {
        clientDTO.setPassword(null);
        when(clientRepository.getClientByEmail("test@test.com")).thenReturn(Optional.of(client));
        when(clientRepository.save(client)).thenReturn(client);
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(clientDTO);

        ClientDTO result = clientService.updateMyProfile("test@test.com", clientDTO);

        assertNotNull(result);
        verify(clientRepository).save(client);
    }

    @Test
    void deleteMyAccount_deletesOrdersThenClient() {
        when(orderRepository.getOrdersByClientEmail("test@test.com")).thenReturn(List.of());

        clientService.deleteMyAccount("test@test.com");

        verify(orderRepository).deleteAll(List.of());
        verify(clientRepository).deleteClientByEmail("test@test.com");
    }

}
