package org.alixar.daw2.grupo4.almacen.controllers;

import jakarta.validation.Valid;
import org.alixar.daw2.grupo4.almacen.entities.Caja;
import org.alixar.daw2.grupo4.almacen.entities.Estanteria;
import org.alixar.daw2.grupo4.almacen.repositories.CajaRepository;
import org.alixar.daw2.grupo4.almacen.repositories.EstanteriaRepository;
import org.alixar.daw2.grupo4.almacen.repositories.EtiquetaProductoRepository;
import org.alixar.daw2.grupo4.almacen.specifications.CajaSpecifications;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.Locale;
import java.util.Optional;

@Controller
@RequestMapping("/cajas")
public class CajaController {

    private static final Logger logger =
            LoggerFactory.getLogger(CajaController.class);

    @Autowired
    private CajaRepository cajaRepository;

    @Autowired
    private EstanteriaRepository estanteriaRepository;

    @Autowired
    private EtiquetaProductoRepository etiquetaProductoRepository;

    @Autowired
    private MessageSource messageSource;

    @GetMapping
    public String listCajas(
            @RequestParam(required = false) String contenido,
            @RequestParam(required = false) Long estanteriaId,
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model, Locale locale) {
        logger.info("Listando cajas: contenido={}, estanteriaId={}, sort={} {}, page={}",
                contenido, estanteriaId, sortField, sortDir, page);

        Page<Caja> pageCajas = null;

        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortField);
            Pageable pageable = PageRequest.of(page, size, sort);

            Specification<Caja> spec = CajaSpecifications.hasContenido(contenido)
                    .and(CajaSpecifications.hasEstanteria(estanteriaId));

            pageCajas = cajaRepository.findAll(spec, pageable);
            model.addAttribute("listEstanterias", estanteriaRepository.findAll());
        } catch (DataAccessException e) {
            logger.error("Error al listar las cajas: {}", e.getMessage());
            model.addAttribute("errorMessage",
                    messageSource.getMessage("msg.caja-controller.list.error", null, locale));
        }

        model.addAttribute("pageCajas", pageCajas);
        model.addAttribute("contenido", contenido);
        model.addAttribute("estanteriaId", estanteriaId);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);

        return "cajas/caja";
    }

    @GetMapping("/new")
    public String showNewForm(Model model, RedirectAttributes redirectAttributes,
                              Locale locale) {
        logger.info("Mostrando formulario para nueva caja.");

        Caja caja = new Caja();
        caja.setEstanteria(new Estanteria());

        model.addAttribute("caja", caja);

        return loadEstanteriasAndShowForm(model, redirectAttributes, locale);
    }

    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model,
                               RedirectAttributes redirectAttributes,
                               Locale locale) {
        logger.info("Mostrando formulario de edición para la caja con ID {}", id);

        try {
            Optional<Caja> caja = cajaRepository.findById(id);

            if (caja.isEmpty()) {
                logger.warn("No se encontró la caja con ID {}", id);

                redirectAttributes.addFlashAttribute("errorMessage",
                        messageSource.getMessage(
                                "msg.caja-controller.edit.notFound", null, locale));

                return "redirect:/cajas";
            }

            model.addAttribute("caja", caja.get());

        } catch (DataAccessException e) {
            logger.error("Error al obtener la caja con ID {}: {}", id, e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.caja-controller.edit.error", null, locale));

            return "redirect:/cajas";
        }

        return loadEstanteriasAndShowForm(model, redirectAttributes, locale);
    }

    @PostMapping("/insert")
    public String insertCaja(@Valid @ModelAttribute("caja") Caja caja,
                             BindingResult result, Model model,
                             RedirectAttributes redirectAttributes,
                             Locale locale) {
        logger.info("Insertando nueva caja con contenido {}", caja.getContenido());

        try {
            checkEstanteriaSelected(caja, result);

            if (result.hasErrors()) {
                return loadEstanteriasAndShowForm(model, redirectAttributes, locale);
            }

            cajaRepository.save(caja);

            logger.info("Caja insertada con éxito.");

        } catch (DataAccessException e) {
            logger.error("Error al insertar la caja: {}", e.getMessage());

            model.addAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.caja-controller.insert.error", null, locale));
            try {
                model.addAttribute("listEstanterias", estanteriaRepository.findAll());
                return "cajas/caja-form";
            } catch (DataAccessException loadException) {
                logger.error("Error al recargar las estanterías: {}",
                        loadException.getMessage());
                redirectAttributes.addFlashAttribute("errorMessage",
                        messageSource.getMessage(
                                "msg.caja-controller.estanterias.error", null, locale));
                return "redirect:/cajas";
            }
        }

        return "redirect:/cajas";
    }

    @PostMapping("/update")
    public String updateCaja(@Valid @ModelAttribute("caja") Caja caja,
                             BindingResult result, Model model,
                             RedirectAttributes redirectAttributes,
                             Locale locale) {
        logger.info("Actualizando caja con ID {}", caja.getId());

        try {
            checkEstanteriaSelected(caja, result);

            if (result.hasErrors()) {
                return loadEstanteriasAndShowForm(model, redirectAttributes, locale);
            }

            cajaRepository.save(caja);

            logger.info("Caja con ID {} actualizada con éxito.", caja.getId());

        } catch (DataAccessException e) {
            logger.error("Error al actualizar la caja con ID {}: {}",
                    caja.getId(), e.getMessage());

            model.addAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.caja-controller.update.error", null, locale));
            try {
                model.addAttribute("listEstanterias", estanteriaRepository.findAll());
                return "cajas/caja-form";
            } catch (DataAccessException loadException) {
                logger.error("Error al recargar las estanterías: {}",
                        loadException.getMessage());
                redirectAttributes.addFlashAttribute("errorMessage",
                        messageSource.getMessage(
                                "msg.caja-controller.estanterias.error", null, locale));
                return "redirect:/cajas";
            }
        }

        return "redirect:/cajas";
    }

    /**
     * Elimina una caja mediante su identificador.
     * Si la caja tiene una etiqueta asociada no se puede eliminar
     * y se muestra el mensaje correspondiente.
     *
     * @param id identificador de la caja que se quiere eliminar
     * @param redirectAttributes atributos utilizados para enviar mensajes
     *                           durante las redirecciones
     * @param locale configuración regional para obtener los mensajes
     * @return redirección a la lista de cajas
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/delete")
    public String deleteCaja(@RequestParam("id") Long id,
                             RedirectAttributes redirectAttributes,
                             Locale locale) {
        logger.info("Eliminando caja con ID {}", id);

        try {
            if (etiquetaProductoRepository.existsByCajaId(id)) {
                logger.warn("No se puede eliminar la caja con ID {}: tiene etiqueta.", id);

                redirectAttributes.addFlashAttribute("errorMessage",
                        messageSource.getMessage(
                                "msg.caja-controller.delete.hasEtiqueta", null, locale));

                return "redirect:/cajas";
            }

            cajaRepository.deleteById(id);

            logger.info("Caja con ID {} eliminada con éxito.", id);

        } catch (DataIntegrityViolationException e) {
            logger.warn("No se puede eliminar la caja con ID {}: tiene etiqueta.", id);

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.caja-controller.delete.hasEtiqueta", null, locale));

        } catch (DataAccessException e) {
            logger.error("Error al eliminar la caja con ID {}: {}", id, e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.caja-controller.delete.error", null, locale));
        }

        return "redirect:/cajas";
    }

    private void checkEstanteriaSelected(Caja caja, BindingResult result) {
        if (caja.getEstanteria() == null || caja.getEstanteria().getId() == null) {
            result.rejectValue("estanteria.id", "msg.caja.estanteria.notNull");
        }
    }

    private String loadEstanteriasAndShowForm(Model model,
                                              RedirectAttributes redirectAttributes,
                                              Locale locale) {
        try {
            model.addAttribute("listEstanterias", estanteriaRepository.findAll());

            return "cajas/caja-form";

        } catch (DataAccessException e) {
            logger.error("Error al cargar las estanterías: {}", e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.caja-controller.estanterias.error", null, locale));

            return "redirect:/cajas";
        }
    }
}