package org.nvictor.vkgroup.service;

import java.lang.reflect.Field;

final class TestUtils {
    static void setField(Object targetInstance, String fieldName, Object fieldValue) {
        try {
            Field declaredField = targetInstance.getClass().getDeclaredField(fieldName);
            declaredField.setAccessible(true);
            declaredField.set(targetInstance, fieldValue);
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }
}


