package com.devsu.hackerearth.backend.account.gateway;

import com.devsu.hackerearth.backend.account.model.dto.ClientLookupDto;

public interface ClientServiceGateway {
    ClientLookupDto getClientDetails(Long clientId);
}
