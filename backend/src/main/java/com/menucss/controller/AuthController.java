package com.menucss.controller;

import com.menucss.dto.LoginRequest;
import com.menucss.dto.LoginResponse;
import com.menucss.model.Usuario;
import com.menucss.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        Optional<Usuario> userOpt = usuarioRepository.findByCodigo(request.getCodigo());
        
        if (userOpt.isPresent()) {
            Usuario usuario = userOpt.get();
            // Para este prototipo local, comparamos la contraseña en texto plano
            if (usuario.getContrasena().equals(request.getContrasena())) {
                return ResponseEntity.ok(new LoginResponse(true, "Login exitoso", usuario));
            } else {
                return ResponseEntity.status(401).body(new LoginResponse(false, "Contraseña incorrecta", null));
            }
        } else {
            return ResponseEntity.status(404).body(new LoginResponse(false, "Usuario no encontrado", null));
        }
    }
}
