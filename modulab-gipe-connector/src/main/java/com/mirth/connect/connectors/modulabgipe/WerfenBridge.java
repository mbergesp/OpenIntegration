package com.mirth.connect.connectors.modulabgipe;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Acceso a la libreria com.werfen.mirth por reflexión.
 *
 * El plugin no enlaza en compilacion con la libreria de Werfen: la carga en tiempo de
 * ejecución desde el classloader de los recursos del canal (los mismos que usaba el
 * JavaScript Writer, p. ej. el recurso "modulab"). Asi no hace falta tener el jar para
 * compilar, y se toleran pequenas diferencias de tipos igual que hacia Rhino
 * (String -> int, Set -> HashSet, Boolean -> boolean...).
 */
final class WerfenBridge {

    static final String MODULAB_CONNECTION_CLASS = "com.werfen.mirth.ModulabConnection";
    static final String HL7_SALUD_GIPE_CLASS = "com.werfen.mirth.HL7SALUDGipe";

    private WerfenBridge() {}

    static Object newInstance(ClassLoader classLoader, String className, Object... args) throws Exception {
        Class<?> clazz = Class.forName(className, true, classLoader);
        Constructor<?> best = null;
        Object[] bestArgs = null;
        for (Constructor<?> constructor : clazz.getConstructors()) {
            Object[] converted = convertArgs(constructor.getParameterTypes(), args);
            if (converted != null) {
                best = constructor;
                bestArgs = converted;
                break;
            }
        }
        if (best == null) {
            throw new NoSuchMethodException("No hay un constructor publico de " + className + " compatible con " + args.length + " argumentos");
        }
        try {
            return best.newInstance(bestArgs);
        } catch (InvocationTargetException e) {
            throw unwrap(e);
        }
    }

    static Object invoke(Object target, String methodName, Object... args) throws Exception {
        if (target == null) {
            throw new IllegalStateException("No se puede llamar a " + methodName + "(): el objeto es null");
        }
        for (Method method : target.getClass().getMethods()) {
            if (!method.getName().equals(methodName)) {
                continue;
            }
            Object[] converted = convertArgs(method.getParameterTypes(), args);
            if (converted != null) {
                try {
                    return method.invoke(target, converted);
                } catch (InvocationTargetException e) {
                    throw unwrap(e);
                }
            }
        }
        throw new NoSuchMethodException(target.getClass().getName() + "." + methodName + " con " + args.length + " argumentos compatibles");
    }

    private static Exception unwrap(InvocationTargetException e) {
        Throwable cause = e.getCause();
        if (cause instanceof Exception) {
            return (Exception) cause;
        }
        return e;
    }

    /** Devuelve los argumentos convertidos, o null si no encajan con la firma. */
    private static Object[] convertArgs(Class<?>[] types, Object[] args) {
        if (types.length != args.length) {
            return null;
        }
        Object[] result = new Object[args.length];
        for (int i = 0; i < types.length; i++) {
            Object converted = convert(types[i], args[i]);
            if (converted == NO_MATCH) {
                return null;
            }
            result[i] = converted;
        }
        return result;
    }

    private static final Object NO_MATCH = new Object();

    private static Object convert(Class<?> type, Object value) {
        if (value == null) {
            return type.isPrimitive() ? NO_MATCH : null;
        }
        Class<?> boxed = box(type);
        if (boxed.isInstance(value)) {
            return value;
        }
        String text = value.toString().trim();
        try {
            if (boxed == Integer.class) {
                return Integer.valueOf(text);
            }
            if (boxed == Long.class) {
                return Long.valueOf(text);
            }
            if (boxed == Boolean.class && (text.equalsIgnoreCase("true") || text.equalsIgnoreCase("false"))) {
                return Boolean.valueOf(text);
            }
        } catch (NumberFormatException e) {
            return NO_MATCH;
        }
        if (boxed == String.class) {
            return value.toString();
        }
        if (value instanceof Collection) {
            Collection<?> collection = (Collection<?>) value;
            if (type.isAssignableFrom(HashSet.class)) {
                return new HashSet<Object>(collection);
            }
            if (type.isAssignableFrom(LinkedHashSet.class) || type == Set.class) {
                return new LinkedHashSet<Object>(collection);
            }
            if (type.isAssignableFrom(ArrayList.class) || type == List.class) {
                return new ArrayList<Object>(collection);
            }
        }
        return NO_MATCH;
    }

    private static Class<?> box(Class<?> type) {
        if (!type.isPrimitive()) {
            return type;
        }
        if (type == int.class) return Integer.class;
        if (type == long.class) return Long.class;
        if (type == boolean.class) return Boolean.class;
        if (type == double.class) return Double.class;
        if (type == float.class) return Float.class;
        if (type == short.class) return Short.class;
        if (type == byte.class) return Byte.class;
        if (type == char.class) return Character.class;
        return type;
    }
}
