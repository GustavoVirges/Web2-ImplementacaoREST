package org.example.controller;

import jakarta.validation.Valid;
import org.example.dto.UsuarioRequest;
import org.example.dto.UsuarioResponse;
import org.example.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse insert(@Valid @RequestBody UsuarioRequest req) {
        return service.insert(req);
    }

    @PutMapping("/{id}")
    public UsuarioResponse update(@PathVariable Long id, @Valid @RequestBody UsuarioRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/{id}")
    public UsuarioResponse selectById(@PathVariable Long id) {
        return service.selectById(id);
    }

    @GetMapping
    public List<UsuarioResponse> selectAll() {
        return service.selectAll();
    }
}
