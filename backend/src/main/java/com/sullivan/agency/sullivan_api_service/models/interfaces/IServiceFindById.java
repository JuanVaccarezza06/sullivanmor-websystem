package com.sullivan.agency.sullivan_api_service.models.interfaces;

public interface IServiceFindById<T> {
    T findById(Long id);
}
