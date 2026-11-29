package cr.pedicafe.controller;

import cr.pedicafe.domain.DetalleReceta;
import cr.pedicafe.domain.Producto;
import cr.pedicafe.domain.Receta;
import cr.pedicafe.service.InsumoService;
import cr.pedicafe.service.ProductoService;
import cr.pedicafe.service.RecetaService;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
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
@RequestMapping("/admin/recetas")
public class RecetaController {

    private final RecetaService recetaService;
    private final ProductoService productoService;
    private final InsumoService insumoService;
    private final MessageSource messageSource;

    public RecetaController(RecetaService recetaService,
            ProductoService productoService,
            InsumoService insumoService,
            MessageSource messageSource) {
        this.recetaService = recetaService;
        this.productoService = productoService;
        this.insumoService = insumoService;
        this.messageSource = messageSource;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("recetas", recetaService.getRecetas());
        return "admin/recetas-listado";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        prepararFormulario(new Receta(), null, model);
        return "admin/receta-formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model,
            RedirectAttributes atributos, Locale locale) {
        Optional<Receta> recetaOptional = recetaService.getReceta(id);
        if (recetaOptional.isEmpty()) {
            atributos.addFlashAttribute("error",
                    mensaje("recipe.notFound", locale));
            return "redirect:/admin/recetas";
        }
        Receta receta = recetaOptional.get();
        prepararFormulario(receta, receta.getProducto().getIdProducto(), model);
        return "admin/receta-formulario";
    }

    @PostMapping("/guardar")
    public String guardar(Receta receta,
            @RequestParam Integer idProducto,
            RedirectAttributes atributos, Locale locale) {
        try {
            recetaService.guardar(receta, idProducto);
            atributos.addFlashAttribute("mensaje",
                    mensaje("recipe.saved", locale));
        } catch (IllegalArgumentException ex) {
            atributos.addFlashAttribute("error",
                    mensaje(ex.getMessage(), locale));
            return receta.getIdReceta() == null
                    ? "redirect:/admin/recetas/nueva"
                    : "redirect:/admin/recetas/editar/" + receta.getIdReceta();
        }
        return "redirect:/admin/recetas";
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable Integer id,
            RedirectAttributes atributos, Locale locale) {
        try {
            recetaService.cambiarEstado(id);
            atributos.addFlashAttribute("mensaje",
                    mensaje("recipe.status.updated", locale));
        } catch (IllegalArgumentException ex) {
            atributos.addFlashAttribute("error",
                    mensaje(ex.getMessage(), locale));
        }
        return "redirect:/admin/recetas";
    }

    @GetMapping("/{id}")
    public String detalle(@PathVariable Integer id, Model model,
            RedirectAttributes atributos, Locale locale) {
        Optional<Receta> recetaOptional = recetaService.getReceta(id);
        if (recetaOptional.isEmpty()) {
            atributos.addFlashAttribute("error",
                    mensaje("recipe.notFound", locale));
            return "redirect:/admin/recetas";
        }
        prepararDetalle(recetaOptional.get(), model);
        return "admin/receta-detalle";
    }

    @PostMapping("/{id}/ingredientes")
    public String agregarIngrediente(@PathVariable Integer id,
            @RequestParam Integer idInsumo,
            @RequestParam BigDecimal cantidadRequerida,
            RedirectAttributes atributos, Locale locale) {
        try {
            recetaService.agregarIngrediente(
                    id, idInsumo, cantidadRequerida);
            atributos.addFlashAttribute("mensaje",
                    mensaje("recipe.ingredient.saved", locale));
        } catch (IllegalArgumentException ex) {
            atributos.addFlashAttribute("error",
                    mensaje(ex.getMessage(), locale));
        }
        return "redirect:/admin/recetas/" + id;
    }

    @PostMapping("/{id}/ingredientes/{detalleId}/actualizar")
    public String actualizarIngrediente(@PathVariable Integer id,
            @PathVariable Integer detalleId,
            @RequestParam BigDecimal cantidadRequerida,
            RedirectAttributes atributos, Locale locale) {
        try {
            recetaService.actualizarIngrediente(
                    id, detalleId, cantidadRequerida);
            atributos.addFlashAttribute("mensaje",
                    mensaje("recipe.ingredient.updated", locale));
        } catch (IllegalArgumentException ex) {
            atributos.addFlashAttribute("error",
                    mensaje(ex.getMessage(), locale));
        }
        return "redirect:/admin/recetas/" + id;
    }

    @PostMapping("/{id}/ingredientes/{detalleId}/retirar")
    public String retirarIngrediente(@PathVariable Integer id,
            @PathVariable Integer detalleId,
            RedirectAttributes atributos, Locale locale) {
        try {
            recetaService.retirarIngrediente(id, detalleId);
            atributos.addFlashAttribute("mensaje",
                    mensaje("recipe.ingredient.removed", locale));
        } catch (IllegalArgumentException ex) {
            atributos.addFlashAttribute("error",
                    mensaje(ex.getMessage(), locale));
        }
        return "redirect:/admin/recetas/" + id;
    }

    private void prepararFormulario(Receta receta,
            Integer idProductoSeleccionado, Model model) {
        List<Producto> productos = new ArrayList<>(
                productoService.getProductosActivos());
        if (idProductoSeleccionado != null) {
            boolean incluido = false;
            for (Producto producto : productos) {
                if (producto.getIdProducto().equals(idProductoSeleccionado)) {
                    incluido = true;
                    break;
                }
            }
            if (!incluido) {
                Optional<Producto> productoOptional =
                        productoService.getProducto(idProductoSeleccionado);
                if (productoOptional.isPresent()) {
                    productos.add(productoOptional.get());
                }
            }
        }
        model.addAttribute("receta", receta);
        model.addAttribute("productos", productos);
        model.addAttribute("idProductoSeleccionado", idProductoSeleccionado);
    }

    private void prepararDetalle(Receta receta, Model model) {
        model.addAttribute("receta", receta);
        model.addAttribute("detalles",
                recetaService.getDetalles(receta.getIdReceta()));
        model.addAttribute("insumos", insumoService.getInsumosActivos());
        model.addAttribute("detalleReceta", new DetalleReceta());
    }

    private String mensaje(String clave, Locale locale) {
        return messageSource.getMessage(clave, null, locale);
    }
}
