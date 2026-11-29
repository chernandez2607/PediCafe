package cr.pedicafe.controller;

import cr.pedicafe.domain.UnidadMedida;
import cr.pedicafe.service.UnidadMedidaService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/unidades-medida")
public class UnidadMedidaController {

    private final UnidadMedidaService unidadMedidaService;
    private final MessageSource messageSource;

    @GetMapping
    public String listado(Model model) {
        model.addAttribute("unidades", unidadMedidaService.getUnidades());
        return "admin/unidad-medida";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("unidadMedida", new UnidadMedida());
        return "admin/unidad-medida-formulario";
    }

    @GetMapping("/editar/{idUnidad}")
    public String editar(@PathVariable Integer idUnidad, Model model,
                         RedirectAttributes atributos, Locale locale) {
        Optional<UnidadMedida> unidadOptional = unidadMedidaService.getUnidad(idUnidad);
        if (unidadOptional.isEmpty()) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage("unit.notFound", null, locale));
            return "redirect:/admin/unidades-medida";
        }

        model.addAttribute("unidadMedida", unidadOptional.get());
        return "admin/unidad-medida-formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid UnidadMedida unidadMedida, BindingResult resultado,
                          Model model, RedirectAttributes atributos, Locale locale) {
        if (resultado.hasErrors()) {
            return "admin/unidad-medida-formulario";
        }

        try {
            unidadMedidaService.guardar(unidadMedida);
            atributos.addFlashAttribute("mensaje",
                    messageSource.getMessage("unit.saved", null, locale));
            return "redirect:/admin/unidades-medida";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error",
                    messageSource.getMessage(exception.getMessage(), null, locale));
            return "admin/unidad-medida-formulario";
        } catch (DataIntegrityViolationException exception) {
            model.addAttribute("error",
                    messageSource.getMessage("unit.save.conflict", null, locale));
            return "admin/unidad-medida-formulario";
        }
    }

    @PostMapping("/activar/{idUnidad}")
    public String activar(@PathVariable Integer idUnidad,
                          RedirectAttributes atributos, Locale locale) {
        try {
            unidadMedidaService.activar(idUnidad);
            atributos.addFlashAttribute("mensaje",
                    messageSource.getMessage("unit.activated", null, locale));
        } catch (IllegalArgumentException exception) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage(exception.getMessage(), null, locale));
        }
        return "redirect:/admin/unidades-medida";
    }

    @PostMapping("/desactivar/{idUnidad}")
    public String desactivar(@PathVariable Integer idUnidad,
                             RedirectAttributes atributos, Locale locale) {
        try {
            unidadMedidaService.desactivar(idUnidad);
            atributos.addFlashAttribute("mensaje",
                    messageSource.getMessage("unit.deactivated", null, locale));
        } catch (IllegalArgumentException exception) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage(exception.getMessage(), null, locale));
        }
        return "redirect:/admin/unidades-medida";
    }
}
