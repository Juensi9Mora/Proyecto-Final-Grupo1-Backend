package com.micancha.config;

import com.micancha.emuns.TipoRol;
import com.micancha.entity.UsuarioEntity;
import com.micancha.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private UsuarioRepository usuarioRepository;
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (usuarioRepository.findByEmail("admin@admin.com").isEmpty()) {
            UsuarioEntity admin = new UsuarioEntity();
            admin.setEmail("admin@admin.com");
            admin.setContrasena(passwordEncoder.encode("123admin"));
            admin.setRol(TipoRol.ADMIN.name());
            usuarioRepository.save(admin);
            System.out.println("Usuario Admin creado: admin / 123admin");
        }
    }
}
