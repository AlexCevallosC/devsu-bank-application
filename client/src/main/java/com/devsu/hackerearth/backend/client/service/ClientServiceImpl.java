package com.devsu.hackerearth.backend.client.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.client.exception.ResourceNotFoundException;
import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;
import com.devsu.hackerearth.backend.client.util.ClientMapper;

@Service
public class ClientServiceImpl implements ClientService {

	private final ClientMapper clientMapper;
	private final ClientRepository clientRepository;

	public ClientServiceImpl(ClientRepository clientRepository, ClientMapper clientMapper) {
		this.clientRepository = clientRepository;
		this.clientMapper = clientMapper;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ClientDto> getAll() {
		return clientRepository.findAll().stream()
				.map(clientMapper::toDto)
				.collect(Collectors.toList());
	}

	@Override
	@Transactional(readOnly = true)
	public ClientDto getById(Long id) {
		Client client = clientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + id));
		return clientMapper.toDto(client);
	}

	@Override
	@Transactional
	public ClientDto create(ClientDto clientDto) {
		Client client = clientMapper.toEntity(clientDto);
		Client savedClient = clientRepository.save(client);
		return clientMapper.toDto(savedClient);
	}

	@Override
	@Transactional
	public ClientDto update(ClientDto clientDto) {
		Client existingClient = clientRepository.findById(clientDto.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + clientDto.getId()));
		Client updatedClient = clientMapper.updateEntityFromDto(clientDto, existingClient);
		Client savedClient = clientRepository.save(updatedClient);
		return clientMapper.toDto(savedClient);
	}

	@Override
	@Transactional
	public ClientDto partialUpdate(Long id, PartialClientDto partialClientDto) {
		Client existingClient = clientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con ID: " + id));
		Client updatedClient = clientMapper.applyPartialUpdate(partialClientDto, existingClient);
		Client savedClient = clientRepository.save(updatedClient);
		return clientMapper.toDto(savedClient);
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		if (!clientRepository.existsById(id)) {
			throw new ResourceNotFoundException("Cliente no encontrado con ID: " + id);
		}
		clientRepository.deleteById(id);
	}
}
