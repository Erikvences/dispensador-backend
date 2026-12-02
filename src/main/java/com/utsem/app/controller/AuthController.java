package com.utsem.app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.utsem.app.dto.LoginRequest;
import com.utsem.app.dto.LoginResponse;
import com.utsem.app.dto.RegistroUsuarioResponse;
import com.utsem.app.dto.VerificarCorreoRequest;
import com.utsem.app.service.AuthService;
import com.utsem.app.service.VerificacionCorreoService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;
    private final VerificacionCorreoService verificacionService;

    public AuthController(AuthService service, VerificacionCorreoService verificacionService) {
        this.service = service;
        this.verificacionService = verificacionService;
    }

    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request){

        return service.login(request);

    }

    @PostMapping("/verificar-correo/solicitar")
    public ResponseEntity<RegistroUsuarioResponse> solicitarCodigo(
            @RequestBody VerificarCorreoRequest request) {

        return ResponseEntity.ok(
                verificacionService.solicitarCodigo(request == null ? null : request.getCorreo()));
    }

    @PostMapping("/verificar-correo/confirmar")
    public ResponseEntity<RegistroUsuarioResponse> confirmarCodigo(
            @RequestBody VerificarCorreoRequest request) {

        RegistroUsuarioResponse response = request == null
                ? new RegistroUsuarioResponse(false, "Datos requeridos.")
                : verificacionService.confirmarCodigo(request.getCorreo(), request.getCodigo());

        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }

}
