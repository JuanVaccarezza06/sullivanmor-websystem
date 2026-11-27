package com.sullivan.agency.sullivan_api_service.services.util;

import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

import java.beans.FeatureDescriptor;
import java.util.Arrays;

public class JavaUtil {

    public static String[] getNullPropertyNames(Object source) {
        BeanWrapper wrapped = new BeanWrapperImpl(source);
        return Arrays.stream(wrapped.getPropertyDescriptors())
                .map(FeatureDescriptor::getName)
                .filter(prop -> wrapped.getPropertyValue(prop) == null)
                .toArray(String[]::new);
    }


}

