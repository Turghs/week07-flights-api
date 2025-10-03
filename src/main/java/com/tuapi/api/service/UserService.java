package com.tuapi.api.service;

import com.tuapi.api.dto.NewIdDTO;
import com.tuapi.api.dto.RegisterUserDTO;
import com.tuapi.api.util.Validators;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class UserService {
    private final Map<String, Map<String,String>> usersById = new LinkedHashMap<>();
    private final Map<String, String> idByEmail = new HashMap<>();
    public NewIdDTO register(RegisterUserDTO dto) {
        if (dto == null ||
                dto.firstName() == null || dto.lastName() == null ||
                dto.email() == null     || dto.password() == null) {
            throw new IllegalArgumentException("missing fields");
        }
        if (!Validators.EMAIL.matcher(dto.email()).matches())
            throw new IllegalArgumentException("bad email");
        if (!Validators.HAS_UPPER.matcher(dto.firstName()).matches())
            throw new IllegalArgumentException("bad first name");
        if (!Validators.HAS_UPPER.matcher(dto.lastName()).matches())
            throw new IllegalArgumentException("bad last name");
        if (!Validators.PASS.matcher(dto.password()).matches())
            throw new IllegalArgumentException("bad password");
        if (idByEmail.containsKey(dto.email()))
            throw new IllegalArgumentException("email exists");
        String id = UUID.randomUUID().toString();
        Map<String,String> row = new HashMap<>();
        row.put("id", id);
        row.put("firstName", dto.firstName());
        row.put("lastName", dto.lastName());
        row.put("email", dto.email());
        row.put("password", dto.password());
        usersById.put(id, row);
        idByEmail.put(dto.email(), id);
        return new NewIdDTO(id);
    }
    public boolean loginOk(String email, String pass) {
        if (email == null || pass == null) return false;
        String id = idByEmail.get(email);
        if (id == null) return false;
        return pass.equals(usersById.get(id).get("password"));
    }
    public Map<String, String> getByEmail(String email) {
        String id = idByEmail.get(email);
        return id == null ? null : usersById.get(id);
    }
    public String getIdByEmail(String email) {
        return idByEmail.get(email);
    }
    public void deleteAll() {
        usersById.clear();
        idByEmail.clear();
    }
}