package com.rt.deepal.model;

/**
 * Парсер строки команды формата {@code CODE[:PARAMS]}.
 * Примеры: "O5" -> code=O5, params=""; "J6:rock" -> code=J6, params="rock".
 */
public class StreamResponse {
    private String code;
    private String params;

    public StreamResponse(String code) {
        if (code.contains(":")) {
            String[] arrOfStr = code.split(":", 2); // максимум 2 части
            this.code = arrOfStr[0].trim();
            this.params = arrOfStr.length > 1 ? arrOfStr[1].trim() : "";
        } else {
            this.code = code.trim();
            this.params = "";
        }
    }

    public String getParams() {
        return params;
    }

    public String getCode() {
        return code;
    }
}
