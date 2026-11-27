package com.sullivan.agency.sullivan_api_service.models.interfaces;

import org.springframework.http.ResponseEntity;

public interface IServiceDeleteById <T>{
    ResponseEntity<T> deleteById(Long id);
}
