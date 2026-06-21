package com.menucss.config;

import com.menucss.model.Plato;
import com.menucss.model.Usuario;
import com.menucss.repository.PlatoRepository;
import com.menucss.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PlatoRepository platoRepository;

    @Override
    public void run(String... args) throws Exception {
        // Inicializar Usuarios si no existen
        if (usuarioRepository.count() == 0) {
            Usuario admin = new Usuario();
            admin.setCodigo("admin");
            admin.setContrasena("admin123");
            admin.setRol(Usuario.Rol.Administrador);
            usuarioRepository.save(admin);

            Usuario estudiante = new Usuario();
            estudiante.setCodigo("202012345");
            estudiante.setContrasena("estudiante123");
            estudiante.setRol(Usuario.Rol.Estudiante);
            usuarioRepository.save(estudiante);

            Usuario cocina = new Usuario();
            cocina.setCodigo("cocina01");
            cocina.setContrasena("cocina123");
            cocina.setRol(Usuario.Rol.Cocina);
            usuarioRepository.save(cocina);
        }

        // Inicializar Platos si no existen
        if (platoRepository.count() == 0) {
            Plato p1 = new Plato();
            p1.setNombre("Arroz con Pollo");
            p1.setDescripcion("Delicioso arroz con pollo tradicional");
            p1.setPrecio(new BigDecimal("12.50"));
            p1.setCategoria("Segundos");
            p1.setTipo("MENU");
            p1.setVariantesFijas("pecho/pierna");
            platoRepository.save(p1);

            Plato p2 = new Plato();
            p2.setNombre("Lomo Saltado");
            p2.setDescripcion("Clásico lomo saltado con papas fritas");
            p2.setPrecio(new BigDecimal("15.00"));
            p2.setCategoria("Segundos");
            p2.setTipo("MENU");
            p2.setVariantesFijas("ninguna");
            platoRepository.save(p2);

            Plato p3 = new Plato();
            p3.setNombre("Chicha Morada");
            p3.setDescripcion("Refrescante chicha morada 500ml");
            p3.setPrecio(new BigDecimal("0.00"));
            p3.setCategoria("Bebidas");
            p3.setTipo("BEBIDA");
            p3.setVariantesFijas("helada/sin helar");
            platoRepository.save(p3);

            Plato p4 = new Plato();
            p4.setNombre("Sopa a la minuta");
            p4.setDescripcion("Entrada caliente");
            p4.setPrecio(new BigDecimal("0.00"));
            p4.setCategoria("Sopas");
            p4.setTipo("ENTRADA");
            p4.setVariantesFijas("ninguna");
            platoRepository.save(p4);
        }
    }
}
