package edu.javeriana.sso.auth.seguridad;

import tools.jackson.databind.json.JsonMapper;

public final class Json {
    private static final JsonMapper MAPPER = JsonMapper.builder().build();
    private Json() {}
    public static String aTexto(Object o) { return MAPPER.writeValueAsString(o); }
    public static <T> T deTexto(String json, Class<T> tipo) { return MAPPER.readValue(json, tipo); }
}
