package com.monk.coupons.util;

import com.fasterxml.jackson.databind.ObjectMapper;

public class JsonUtils {
    private static final ObjectMapper M = new ObjectMapper();
    public static ObjectMapper mapper() { return M; }
}
