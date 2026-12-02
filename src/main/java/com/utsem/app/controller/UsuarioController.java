package com.utsem.app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.utsem.app.dto.CambiarPasswordRequest;
import com.utsem.app.dto.CambiarPasswordResponse;
import com.utsem.app.dto.RegistroUsuarioRequest;
import com.utsem.app.dto.RegistroUsuarioResponse;
import com.utsem.app.model.Usuario;
import com.utsem.app.service.UsuarioService;
import com.utsem.app.dto.RegistroVisitanteRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }
    
    @GetMapping
    public ResponseEntity<List<Usuario>> obtenerUsuarios() {

        return ResponseEntity.ok(
                service.obtenerUsuarios()
        );

    }

    @GetMapping("/{clvUsuario}")
    public ResponseEntity<Usuario> obtenerUsuario(
            @PathVariable String clvUsuario) {

        Usuario usuario = service.obtenerUsuario(clvUsuario);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(usuario);

    }
    
    @PutMapping
    public ResponseEntity<Usuario> actualizarUsuario(
            @Valid @RequestBody Usuario usuario){

        Usuario actualizado =
                service.actualizarUsuario(usuario);

        return ResponseEntity.ok(actualizado);

    }
    
    @PostMapping("/registro")
    public ResponseEntity<RegistroUsuarioResponse> registrarUsuario(
            @Valid @RequestBody RegistroUsuarioRequest request){

        RegistroUsuarioResponse response =
                service.registrarUsuario(request);

        if (!response.isSuccess()) {
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);

    }
    
    @PostMapping("/registro-visitante")
    public ResponseEntity<RegistroUsuarioResponse> registrarVisitante(
            @RequestBody RegistroVisitanteRequest request) {

        RegistroUsuarioResponse response =
                service.registrarVisitante(request);

        if (!response.isSuccess()) {
            return ResponseEntity.badRequest().body(response);
        }

        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{clvUsuario}")
    public ResponseEntity<RegistroUsuarioResponse> eliminarUsuario(
            @PathVariable String clvUsuario){

        boolean eliminado = service.desactivarUsuario(clvUsuario);

        if (!eliminado) {
            return ResponseEntity.badRequest().body(
                    new RegistroUsuarioResponse(false, "El usuario no existe.")
            );
        }

        return ResponseEntity.ok(
                new RegistroUsuarioResponse(true, "Usuario eliminado correctamente.")
        );

    }
    
    @PostMapping("/cambiar-password")
    public ResponseEntity<CambiarPasswordResponse> cambiarPassword(
            @Valid @RequestBody CambiarPasswordRequest request){

        CambiarPasswordResponse response =
                service.cambiarPassword(request);

        if(!response.isSuccess()){

            return ResponseEntity.badRequest().body(response);

        }

        return ResponseEntity.ok(response);

    }

}
