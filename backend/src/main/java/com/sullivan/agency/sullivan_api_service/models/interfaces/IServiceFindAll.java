package com.sullivan.agency.sullivan_api_service.models.interfaces;

import java.util.List;

public interface IServiceFindAll<T> {
    List<T> findAll();
}
