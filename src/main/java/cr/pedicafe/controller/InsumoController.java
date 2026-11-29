package cr.pedicafe.controller;

import cr.pedicafe.domain.Insumo;
import cr.pedicafe.domain.UnidadMedida;
import cr.pedicafe.service.InsumoService;
import cr.pedicafe.service.UnidadMedidaService;
import jakarta.validation.Valid;
import java.util.Locale;
import java.util.Optional;
import java.util.List;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/inventario")
public class InsumoController {

    private final InsumoService insumoService;
    private final UnidadMedidaService unidadMedidaService;
    private final MessageSource messageSource;

    @GetMapping
    public String listado(Model model) {
        model.addAttribute("insumos", insumoService.getInsumos());
        return "admin/inventario";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        prepararFormulario(model, new Insumo());
        return "admin/insumo-formulario";
    }

    @GetMapping("/editar/{idInsumo}")
    public String editar(@PathVariable Integer idInsumo, Model model,
                         RedirectAttributes atributos, Locale locale) {
        Optional<Insumo> insumoOptional = insumoService.getInsumo(idInsumo);
        if (insumoOptional.isEmpty()) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage("inventory.notFound", null, locale));
            return "redirect:/admin/inventario";
        }

        prepararFormulario(model, insumoOptional.get());
        return "admin/insumo-formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Insumo insumo, BindingResult resultado,
                          @RequestParam(value = "idUnidad", required = false) Integer idUnidad,
                          Model model, RedirectAttributes atributos, Locale locale) {
        if (resultado.hasErrors()) {
            prepararFormulario(model, insumo, idUnidad);
            return "admin/insumo-formulario";
        }

        try {
            insumoService.guardar(insumo, idUnidad);
            atributos.addFlashAttribute("mensaje",
                    messageSource.getMessage("inventory.saved", null, locale));
            return "redirect:/admin/inventario";
        } catch (DataIntegrityViolationException exception) {
            model.addAttribute("error",
                    messageSource.getMessage("inventory.save.invalid", null, locale));
            prepararFormulario(model, insumo, idUnidad);
            return "admin/insumo-formulario";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error",
                    messageSource.getMessage(exception.getMessage(), null, locale));
            prepararFormulario(model, insumo, idUnidad);
            return "admin/insumo-formulario";
        }
    }

    @PostMapping("/estado/{idInsumo}")
    public String cambiarEstado(@PathVariable Integer idInsumo,
                                RedirectAttributes atributos, Locale locale) {
        try {
            insumoService.cambiarEstado(idInsumo);
            atributos.addFlashAttribute("mensaje",
                    messageSource.getMessage("inventory.status.updated", null, locale));
        } catch (IllegalArgumentException exception) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage(exception.getMessage(), null, locale));
        }
        return "redirect:/admin/inventario";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idInsumo,
                           RedirectAttributes atributos, Locale locale) {
        try {
            insumoService.eliminar(idInsumo);
            atributos.addFlashAttribute("mensaje",
                    messageSource.getMessage("inventory.deleted", null, locale));
        } catch (IllegalArgumentException | IllegalStateException exception) {
            atributos.addFlashAttribute("error",
                    messageSource.getMessage(exception.getMessage(), null, locale));
        }
        return "redirect:/admin/inventario";
    }

    private void prepararFormulario(Model model, Insumo insumo) {
        prepararFormulario(model, insumo, null);
    }

    private void prepararFormulario(Model model, Insumo insumo, Integer idUnidad) {
        List<UnidadMedida> unidades = unidadMedidaService.getUnidadesActivas();

        if (idUnidad != null) {
            Optional<UnidadMedida> unidadSeleccionada = unidadMedidaService.getUnidad(idUnidad);
            if (unidadSeleccionada.isPresent()) {
                insumo.setUnidad(unidadSeleccionada.get());
            } else {
                insumo.setUnidad(null);
            }
        }

        if (insumo.getUnidad() != null && insumo.getUnidad().getIdUnidad() != null) {
            Optional<UnidadMedida> unidadOptional = unidadMedidaService
                    .getUnidad(insumo.getUnidad().getIdUnidad());
            if (unidadOptional.isPresent()) {
                UnidadMedida unidadActual = unidadOptional.get();
                insumo.setUnidad(unidadActual);
                if (!"Activo".equals(unidadActual.getEstado())) {
                    unidades.add(unidadActual);
                }
            }
        }

        model.addAttribute("insumo", insumo);
        model.addAttribute("unidades", unidades);
    }
}
