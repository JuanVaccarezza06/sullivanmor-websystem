package com.sullivan.agency.sullivan_api_service.models.interfaces;

import java.util.List;

public interface IServiceFindByEmail <T>{
    T findByEmail(String email);

}
