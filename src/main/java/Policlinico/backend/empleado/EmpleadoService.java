package Policlinico.backend.empleado;

import Policlinico.backend.usuario.Rol;
import Policlinico.backend.usuario.Usuario;
import Policlinico.backend.usuario.UsuarioRepository;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmpleadoService {

    private final EmpleadoRepository empleadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public EmpleadoService(EmpleadoRepository empleadoRepository, UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.empleadoRepository = empleadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Empleado> listar() {
        return empleadoRepository.findAll();
    }

    public Empleado buscar(String codEmpleado) {
        return empleadoRepository.findById(codEmpleado)
                .orElseThrow(() -> new IllegalArgumentException("No existe el empleado"));
    }

    @Transactional
    public Empleado registrar(EmpleadoRequest request) {
        String codEmpleado = codigo(request);
        if (empleadoRepository.existsById(codEmpleado)) {
            throw new IllegalArgumentException("Ya existe un empleado con ese codigo");
        }
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            throw new IllegalArgumentException("Ya existe un usuario con ese correo");
        }

        String tipo = request.getTipoEmpleado().trim().toUpperCase();
        Rol rol = switch (tipo) {
            case "APROBADOR_DEVOLUCIONES" -> Rol.APROBADOR_DEVOLUCIONES;
            case "CAJERO" -> Rol.CAJERO;
            default -> throw new IllegalArgumentException("Tipo de empleado no soportado");
        };

        Empleado empleado = new Empleado();
        empleado.setCodEmpleado(codEmpleado);
        empleado.setNombre(request.getNombre().trim());
        empleado.setApellido(request.getApellido().trim());
        empleado.setSexo(request.getSexo() == null ? null : request.getSexo().trim().toUpperCase());
        empleado.setTipoEmpleado(tipo);
        empleado.setArea(request.getArea().trim().toUpperCase());
        empleadoRepository.save(empleado);

        Usuario usuario = new Usuario();
        usuario.setEmpleado(empleado);
        usuario.setRol(rol);
        usuario.setCorreo(request.getCorreo().trim());
        usuario.setClaveHash(passwordEncoder.encode(request.getClave()));
        usuarioRepository.save(usuario);

        return empleado;
    }

    private String codigo(EmpleadoRequest request) {
        if (request.getCodEmpleado() != null && !request.getCodEmpleado().isBlank()) {
            return request.getCodEmpleado().trim().toUpperCase();
        }
        String base = request.getCorreo().split("@")[0].replaceAll("[^A-Za-z0-9]", "");
        return ("F" + base).toUpperCase();
    }
}
