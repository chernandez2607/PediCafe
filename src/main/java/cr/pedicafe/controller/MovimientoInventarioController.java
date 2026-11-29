package cr.pedicafe.controller;

import cr.pedicafe.domain.MovimientoInventario;
import cr.pedicafe.domain.Usuario;
import cr.pedicafe.service.MovimientoInventarioService;
import cr.pedicafe.service.UsuarioService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/inventario/movimientos")
public class MovimientoInventarioController {

    private final MovimientoInventarioService movimientoService;
    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    @GetMapping
    public String listado(Model model) {
        model.addAttribute("movimientos", movimientoService.getMovimientos());
        return "admin/movimientos-inventario";
    }

    @PostMapping("/registrar-rapido")
    public String registrarRapido(@Valid MovimientoInventario movimiento,
                                  BindingResult resultado,
                                  @RequestParam(value = "idInsumo", required = false) Integer idInsumo,
                                  Principal principal,
                                  RedirectAttributes atributos,
                                  Locale locale) {
        if (resultado.hasErrors()) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage("movement.form.invalid", null, locale));
            return "redirect:/admin/inventario";
        }

        String tipo = movimiento.getTipoMovimiento();
        if (!"ENTRADA".equals(tipo) && !"CONSUMO".equals(tipo)) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage("movement.type.manual.invalid", null, locale));
            return "redirect:/admin/inventario";
        }

        Usuario usuario;
        try {
            usuario = obtenerUsuario(principal);
        } catch (IllegalArgumentException exception) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage(exception.getMessage(), null, locale));
            return "redirect:/admin/inventario";
        }

        try {
            movimiento.setPedido(null);
            movimientoService.registrar(movimiento, idInsumo, usuario);
            atributos.addFlashAttribute("mensaje",
                    messageSource.getMessage("movement.saved", null, locale));
        } catch (IllegalArgumentException exception) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage(exception.getMessage(), null, locale));
        } catch (DataIntegrityViolationException exception) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage("movement.save.invalid", null, locale));
        }
        return "redirect:/admin/inventario";
    }

    private Usuario obtenerUsuario(Principal principal) {
        if (principal == null) {
            throw new IllegalArgumentException("movement.user.notFound");
        }
        Optional<Usuario> usuarioOptional = usuarioService
                .getUsuarioPorCorreo(principal.getName());
        if (usuarioOptional.isEmpty()) {
            throw new IllegalArgumentException("movement.user.notFound");
        }
        return usuarioOptional.get();
    }
}
