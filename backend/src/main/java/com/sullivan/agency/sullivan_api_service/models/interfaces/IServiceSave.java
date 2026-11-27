package com.sullivan.agency.sullivan_api_service.models.interfaces;


public interface IServiceSave<T,R> {
    T save(R dto);

}
