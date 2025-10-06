package com.devsu.hackerearth.backend.client.util;


import org.springframework.stereotype.Component;

import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;

@Component
public class ClientMapper {

    public ClientDto toDto(Client client) {
        ClientDto dto = new ClientDto(
            client.getId(),
            client.getDni(),
            client.getName(),
            client.getPassword(),
            client.getGender(),
            client.getAge(),
            client.getAddress(),
            client.getPhone(),
            client.isActive()
        );
        return dto;
    }

    public Client toEntity(ClientDto dto) {
        Client client = new Client();
        client.setId(dto.getId());
        client.setDni(dto.getDni());
        client.setName(dto.getName());
        client.setPassword(dto.getPassword());
        client.setGender(dto.getGender());
        client.setAge(dto.getAge());
        client.setAddress(dto.getAddress());
        client.setPhone(dto.getPhone());
        client.setActive(dto.isActive());
        return client;
    }

    public Client updateEntityFromDto(ClientDto dto, Client entity) {
        // Campos de Person/Base
        entity.setDni(dto.getDni());
        entity.setName(dto.getName());
        entity.setGender(dto.getGender());
        entity.setAge(dto.getAge());
        entity.setAddress(dto.getAddress());
        entity.setPhone(dto.getPhone());

        // Campos de Client
        entity.setPassword(dto.getPassword());
        entity.setActive(dto.isActive());
        
        return entity;
    }
    
    public Client applyPartialUpdate(PartialClientDto partialDto, Client entity) {
        entity.setActive(partialDto.isActive());
        return entity;
    }
}