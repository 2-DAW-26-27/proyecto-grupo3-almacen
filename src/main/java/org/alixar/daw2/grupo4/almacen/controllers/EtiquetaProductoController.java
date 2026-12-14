package org.alixar.daw2.grupo4.almacen.controllers;

import jakarta.validation.Valid;
import org.alixar.daw2.grupo4.almacen.entities.Caja;
import org.alixar.daw2.grupo4.almacen.entities.EtiquetaProducto;
import org.alixar.daw2.grupo4.almacen.repositories.CajaRepository;
import org.alixar.daw2.grupo4.almacen.repositories.EtiquetaProductoRepository;
import org.alixar.daw2.grupo4.almacen.specifications.EtiquetaProductoSpecifications;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataAccessException;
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
@RequestMapping("/etiquetas")
public class EtiquetaProductoController {

    private static final Logger logger =
            LoggerFactory.getLogger(EtiquetaProductoController.class);

    @Autowired
    private EtiquetaProductoRepository etiquetaProductoRepository;

    @Autowired
    private CajaRepository cajaRepository;

    @Autowired
    private MessageSource messageSource;

    @GetMapping
    public String listEtiquetas(
            @RequestParam(required = false) String codigoBarras,
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model, Locale locale) {
        logger.info("Listando etiquetas: codigoBarras={}, sort={} {}, page={}",
                codigoBarras, sortField, sortDir, page);

        Page<EtiquetaProducto> pageEtiquetas = null;

        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortField);
            Pageable pageable = PageRequest.of(page, size, sort);

            Specification<EtiquetaProducto> spec =
                    EtiquetaProductoSpecifications.hasCodigoBarras(codigoBarras);

            pageEtiquetas = etiquetaProductoRepository.findAll(spec, pageable);
        } catch (DataAccessException e) {
            logger.error("Error al listar las etiquetas: {}", e.getMessage());
            model.addAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.etiqueta-controller.list.error", null, locale));
        }

        model.addAttribute("pageEtiquetas", pageEtiquetas);
        model.addAttribute("codigoBarras", codigoBarras);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);

        return "etiquetas/etiqueta";
    }

    @GetMapping("/new")
    public String showNewForm(Model model, RedirectAttributes redirectAttributes,
                              Locale locale) {
        logger.info("Mostrando formulario para nueva etiqueta.");

        EtiquetaProducto etiqueta = new EtiquetaProducto();
        etiqueta.setCaja(new Caja());

        model.addAttribute("etiqueta", etiqueta);

        return loadCajasAndShowForm(model, redirectAttributes, locale);
    }

    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model,
                               RedirectAttributes redirectAttributes,
                               Locale locale) {
        logger.info("Mostrando formulario de edición para la etiqueta con ID {}", id);

        try {
            Optional<EtiquetaProducto> etiqueta = etiquetaProductoRepository.findById(id);

            if (etiqueta.isEmpty()) {
                logger.warn("No se encontró la etiqueta con ID {}", id);

                redirectAttributes.addFlashAttribute("errorMessage",
                        messageSource.getMessage(
                                "msg.etiqueta-controller.edit.notFound", null, locale));

                return "redirect:/etiquetas";
            }

            model.addAttribute("etiqueta", etiqueta.get());

        } catch (DataAccessException e) {
            logger.error("Error al obtener la etiqueta con ID {}: {}",
                    id, e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.etiqueta-controller.edit.error", null, locale));

            return "redirect:/etiquetas";
        }

        return loadCajasAndShowForm(model, redirectAttributes, locale);
    }

    @PostMapping("/insert")
    public String insertEtiqueta(@Valid @ModelAttribute("etiqueta") EtiquetaProducto etiqueta,
                                 BindingResult result, Model model,
                                 RedirectAttributes redirectAttributes,
                                 Locale locale) {
        logger.info("Insertando nueva etiqueta con código {}", etiqueta.getCodigoBarras());

        try {
            checkCajaSelected(etiqueta, result);

            if (!result.hasFieldErrors("codigoBarras")
                    && etiquetaProductoRepository.existsByCodigoBarras(
                    etiqueta.getCodigoBarras())) {
                logger.warn("El código de barras {} ya existe.", etiqueta.getCodigoBarras());

                result.rejectValue("codigoBarras",
                        "msg.etiqueta-controller.insert.codeExist");
            }

            if (!result.hasFieldErrors("caja.id")
                    && etiquetaProductoRepository.existsByCajaId(
                    etiqueta.getCaja().getId())) {
                logger.warn("La caja {} ya tiene una etiqueta asignada.",
                        etiqueta.getCaja().getId());

                result.rejectValue("caja.id",
                        "msg.etiqueta-controller.insert.cajaTaken");
            }

            if (result.hasErrors()) {
                return loadCajasAndShowForm(model, redirectAttributes, locale);
            }

            etiquetaProductoRepository.save(etiqueta);

            logger.info("Etiqueta insertada con éxito.");

        } catch (DataAccessException e) {
            logger.error("Error al insertar la etiqueta: {}", e.getMessage());

            model.addAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.etiqueta-controller.insert.error", null, locale));
            try {
                model.addAttribute("listCajas", cajaRepository.findAll());
                return "etiquetas/etiqueta-form";
            } catch (DataAccessException loadException) {
                logger.error("Error al recargar las cajas: {}",
                        loadException.getMessage());
                redirectAttributes.addFlashAttribute("errorMessage",
                        messageSource.getMessage(
                                "msg.etiqueta-controller.cajas.error", null, locale));
                return "redirect:/etiquetas";
            }
        }

        return "redirect:/etiquetas";
    }

    @PostMapping("/update")
    public String updateEtiqueta(@Valid @ModelAttribute("etiqueta") EtiquetaProducto etiqueta,
                                 BindingResult result, Model model,
                                 RedirectAttributes redirectAttributes,
                                 Locale locale) {
        logger.info("Actualizando etiqueta con ID {}", etiqueta.getId());

        try {
            checkCajaSelected(etiqueta, result);

            if (!result.hasFieldErrors("codigoBarras")
                    && etiquetaProductoRepository.existsByCodigoBarrasAndIdNot(
                    etiqueta.getCodigoBarras(), etiqueta.getId())) {
                logger.warn("El código de barras {} ya existe para otra etiqueta.",
                        etiqueta.getCodigoBarras());

                result.rejectValue("codigoBarras",
                        "msg.etiqueta-controller.update.codeExist");
            }

            if (!result.hasFieldErrors("caja.id")
                    && etiquetaProductoRepository.existsByCajaIdAndIdNot(
                    etiqueta.getCaja().getId(), etiqueta.getId())) {
                logger.warn("La caja {} ya tiene otra etiqueta asignada.",
                        etiqueta.getCaja().getId());

                result.rejectValue("caja.id",
                        "msg.etiqueta-controller.update.cajaTaken");
            }

            if (result.hasErrors()) {
                return loadCajasAndShowForm(model, redirectAttributes, locale);
            }

            etiquetaProductoRepository.save(etiqueta);

            logger.info("Etiqueta con ID {} actualizada con éxito.", etiqueta.getId());

        } catch (DataAccessException e) {
            logger.error("Error al actualizar la etiqueta con ID {}: {}",
                    etiqueta.getId(), e.getMessage());

            model.addAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.etiqueta-controller.update.error", null, locale));
            try {
                model.addAttribute("listCajas", cajaRepository.findAll());
                return "etiquetas/etiqueta-form";
            } catch (DataAccessException loadException) {
                logger.error("Error al recargar las cajas: {}",
                        loadException.getMessage());
                redirectAttributes.addFlashAttribute("errorMessage",
                        messageSource.getMessage(
                                "msg.etiqueta-controller.cajas.error", null, locale));
                return "redirect:/etiquetas";
            }
        }

        return "redirect:/etiquetas";
    }

    /**
     * Elimina una etiqueta mediante su identificador.
     *
     * @param id identificador de la etiqueta que se quiere eliminar
     * @param redirectAttributes atributos utilizados para enviar mensajes
     *                           durante las redirecciones
     * @param locale configuración regional para obtener los mensajes
     * @return redirección a la lista de etiquetas
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/delete")
    public String deleteEtiqueta(@RequestParam("id") Long id,
                                 RedirectAttributes redirectAttributes,
                                 Locale locale) {
        logger.info("Eliminando etiqueta con ID {}", id);

        try {
            etiquetaProductoRepository.deleteById(id);

            logger.info("Etiqueta con ID {} eliminada con éxito.", id);

        } catch (DataAccessException e) {
            logger.error("Error al eliminar la etiqueta con ID {}: {}",
                    id, e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.etiqueta-controller.delete.error", null, locale));
        }

        return "redirect:/etiquetas";
    }

    private void checkCajaSelected(EtiquetaProducto etiqueta, BindingResult result) {
        if (etiqueta.getCaja() == null || etiqueta.getCaja().getId() == null) {
            result.rejectValue("caja.id", "msg.etiqueta.caja.notNull");
        }
    }

    private String loadCajasAndShowForm(Model model,
                                        RedirectAttributes redirectAttributes,
                                        Locale locale) {
        try {
            model.addAttribute("listCajas", cajaRepository.findAll());

            return "etiquetas/etiqueta-form";

        } catch (DataAccessException e) {
            logger.error("Error al cargar las cajas: {}", e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.etiqueta-controller.cajas.error", null, locale));

            return "redirect:/etiquetas";
        }
    }
}