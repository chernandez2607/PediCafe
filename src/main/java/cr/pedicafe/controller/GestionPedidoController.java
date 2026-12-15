package cr.pedicafe.controller;

import cr.pedicafe.service.GestionPedidoService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/pedidos")
@RequiredArgsConstructor
public class GestionPedidoController {

    private final GestionPedidoService gestion;

    // Muestra el panel de gestión de pedidos
    // y permite realizar búsquedas mediante filtros.
    @GetMapping
    public String listado(
            Model model,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String estado,
            @RequestParam(defaultValue = "") String tipo,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate desde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate hasta,
            @RequestParam(defaultValue = "0") int pagina) {

        // Estados disponibles para filtrar los pedidos.
        var estados = List.of(
                "RECIBIDO",
                "EN_PREPARACION",
                "LISTO",
                "ENTREGADO",
                "CANCELADO"
        );

        // Modalidades de pedido.
        var tipos = List.of(
                "ONLINE",
                "PRESENCIAL"
        );

        // Envía las opciones y los filtros seleccionados
        // a la vista HTML.
        model.addAttribute("estados", estados);
        model.addAttribute("tipos", tipos);
        model.addAttribute("q", q.strip());
        model.addAttribute("estado", estado);
        model.addAttribute("tipo", tipo);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);

        // Valida que el rango de fechas sea correcto.
        if (desde != null && hasta != null
                && desde.isAfter(hasta)) {

            model.addAttribute("errorFiltro", "gestion.fechas");

        } else if ((!estado.isEmpty() && !estados.contains(estado))
                || (!tipo.isEmpty() && !tipos.contains(tipo))
                || q.length() > 100
                || pagina < 0
                || pagina > 100000000
                || (hasta != null && hasta.getYear() > 9998)) {

            model.addAttribute("errorFiltro", "gestion.invalido");

        } else {

            // Consulta los pedidos mostrando 20 por página.
            model.addAttribute("resultado",
                    gestion.buscar(
                            q.strip(),
                            estado,
                            tipo,
                            desde,
                            hasta,
                            PageRequest.of(pagina, 20)
                    ));
        }

        return "admin/pedidos";
    }

    // Consulta la información completa de un pedido
    // mediante su identificador.
    @GetMapping("/{id}")
    public String detalle(
            @PathVariable Integer id,
            Model model) {

        model.addAttribute("info", gestion.detalle(id));

        return "admin/pedido-detalle";
    }
}
