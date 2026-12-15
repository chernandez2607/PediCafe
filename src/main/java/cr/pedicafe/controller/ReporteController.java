package cr.pedicafe.controller;

import cr.pedicafe.service.ReporteService;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/reportes")
public class ReporteController {

    private final ReporteService reporteService;
    private final MessageSource messageSource;

    // http://localhost:8080/admin/reportes
    // http://localhost:8080/admin/reportes?desde=2026-12-01&hasta=2026-12-31
    @GetMapping
    public String reportes(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            Model model, Locale locale) {

        // Si no se indican fechas, se muestra el mes actual
        if (hasta == null) {
            hasta = LocalDate.now();
        }
        if (desde == null) {
            desde = hasta.withDayOfMonth(1);
        }

        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);

        // Validación del rango de fechas
        if (desde.isAfter(hasta)) {
            model.addAttribute("error",
                    messageSource.getMessage("reports.error.range", null, locale));
            model.addAttribute("pedidos", Collections.emptyList());
            model.addAttribute("cantidadPedidos", 0);
            model.addAttribute("totalVendido", 0);
            model.addAttribute("topProductos", Collections.emptyList());
            return "admin/reportes";
        }

        var pedidos = reporteService.getPedidos(desde, hasta);
        model.addAttribute("pedidos", pedidos);
        model.addAttribute("cantidadPedidos", pedidos.size());
        model.addAttribute("totalVendido", reporteService.getTotalVendido(pedidos));
        model.addAttribute("topProductos", reporteService.getTopProductos(desde, hasta));

        return "admin/reportes";
    }
}
