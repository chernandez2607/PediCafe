package cr.pedicafe.controller;

import cr.pedicafe.domain.Usuario;
import cr.pedicafe.service.RolService;
import cr.pedicafe.service.UsuarioService;
import java.security.Principal;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final RolService rolService;
    private final MessageSource messageSource;

    // http://localhost:8080/admin/usuarios
    @GetMapping
    public String listado(Model model) {
        var usuarios = usuarioService.getUsuarios();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        return "usuario/listado";
    }

    // http://localhost:8080/admin/usuarios/nuevo
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        Usuario usuario = new Usuario();
        usuario.setActivo(true);
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", rolService.getRoles());
        return "usuario/formulario";
    }

    // http://localhost:8080/admin/usuarios/editar/{idUsuario}
    @GetMapping("/editar/{idUsuario}")
    public String editar(@PathVariable Integer idUsuario, Model model,
                         RedirectAttributes atributos, Locale locale) {
        Optional<Usuario> usuarioOptional = usuarioService.getUsuario(idUsuario);
        if (usuarioOptional.isEmpty()) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage("user.notFound", null, locale));
            return "redirect:/admin/usuarios";
        }
        model.addAttribute("usuario", usuarioOptional.get());
        model.addAttribute("roles", rolService.getRoles());
        return "usuario/formulario";
    }

    // Guarda un usuario nuevo o los cambios de uno existente
    @PostMapping("/guardar")
    public String guardar(@RequestParam(required = false) Integer idUsuario,
                          @RequestParam String nombre,
                          @RequestParam String correo,
                          @RequestParam(required = false) String contrasena,
                          @RequestParam Integer idRol,
                          @RequestParam(defaultValue = "false") boolean activo,
                          Principal principal,
                          RedirectAttributes atributos, Locale locale) {
        try {
            usuarioService.guardar(idUsuario, nombre, correo, contrasena,
                    idRol, activo, principal.getName());
            atributos.addFlashAttribute("mensaje",
                    messageSource.getMessage(idUsuario == null ? "user.created" : "user.saved",
                            null, locale));
            return "redirect:/admin/usuarios";
        } catch (IllegalArgumentException | IllegalStateException ex) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage(ex.getMessage(), null, locale));
            // Si no hay idUsuario, se regresa al formulario de creación
            if (idUsuario == null) {
                return "redirect:/admin/usuarios/nuevo";
            }
            // Si hay idUsuario, se regresa al formulario de modificación
            return "redirect:/admin/usuarios/editar/" + idUsuario;
        }
    }

    // Activa o desactiva la cuenta de un usuario
    @PostMapping("/estado/{idUsuario}")
    public String cambiarEstado(@PathVariable Integer idUsuario,
                                Principal principal,
                                RedirectAttributes atributos, Locale locale) {
        try {
            usuarioService.cambiarEstado(idUsuario, principal.getName());
            atributos.addFlashAttribute("mensaje",
                    messageSource.getMessage("user.status.updated", null, locale));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage(ex.getMessage(), null, locale));
        }
        return "redirect:/admin/usuarios";
    }
}
