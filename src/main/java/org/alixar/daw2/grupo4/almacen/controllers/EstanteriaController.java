package org.alixar.daw2.grupo4.almacen.controllers;

import jakarta.validation.Valid;
import org.alixar.daw2.grupo4.almacen.entities.Estanteria;
import org.alixar.daw2.grupo4.almacen.entities.Pasillo;
import org.alixar.daw2.grupo4.almacen.repositories.EstanteriaRepository;
import org.alixar.daw2.grupo4.almacen.repositories.PasilloRepository;
import org.alixar.daw2.grupo4.almacen.specifications.EstanteriaSpecifications;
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
@RequestMapping("/estanterias")
public class EstanteriaController {

    private static final Logger logger =
            LoggerFactory.getLogger(EstanteriaController.class);

    @Autowired
    private EstanteriaRepository estanteriaRepository;

    @Autowired
    private PasilloRepository pasilloRepository;

    @Autowired
    private MessageSource messageSource;

    @GetMapping
    public String listEstanterias(
            @RequestParam(required = false) String material,
            @RequestParam(required = false) Boolean lleno,
            @RequestParam(required = false) Long pasilloId,
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model, Locale locale) {
        logger.info("Listando estanterías: material={}, lleno={}, pasilloId={}, sort={} {}, page={}",
                material, lleno, pasilloId, sortField, sortDir, page);

        Page<Estanteria> pageEstanterias = null;

        try {
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortField);
            Pageable pageable = PageRequest.of(page, size, sort);

            Specification<Estanteria> spec = EstanteriaSpecifications.hasMaterial(material)
                    .and(EstanteriaSpecifications.isLleno(lleno))
                    .and(EstanteriaSpecifications.hasPasillo(pasilloId));

            pageEstanterias = estanteriaRepository.findAll(spec, pageable);
            model.addAttribute("listPasillos", pasilloRepository.findAll());
        } catch (DataAccessException e) {
            logger.error("Error al listar las estanterías: {}", e.getMessage());
            model.addAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.estanteria-controller.list.error", null, locale));
        }

        model.addAttribute("pageEstanterias", pageEstanterias);
        model.addAttribute("material", material);
        model.addAttribute("lleno", lleno);
        model.addAttribute("pasilloId", pasilloId);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);

        return "estanterias/estanteria";
    }

    @GetMapping("/new")
    public String showNewForm(Model model, RedirectAttributes redirectAttributes,
                              Locale locale) {
        logger.info("Mostrando formulario para nueva estantería.");

        Estanteria estanteria = new Estanteria();
        estanteria.setPasillo(new Pasillo());

        model.addAttribute("estanteria", estanteria);

        return loadPasillosAndShowForm(model, redirectAttributes, locale);
    }

    @GetMapping("/edit")
    public String showEditForm(@RequestParam("id") Long id, Model model,
                               RedirectAttributes redirectAttributes,
                               Locale locale) {
        logger.info("Mostrando formulario de edición para la estantería con ID {}", id);

        try {
            Optional<Estanteria> estanteria = estanteriaRepository.findById(id);

            if (estanteria.isEmpty()) {
                logger.warn("No se encontró la estantería con ID {}", id);

                redirectAttributes.addFlashAttribute("errorMessage",
                        messageSource.getMessage(
                                "msg.estanteria-controller.edit.notFound", null, locale));

                return "redirect:/estanterias";
            }

            model.addAttribute("estanteria", estanteria.get());

        } catch (DataAccessException e) {
            logger.error("Error al obtener la estantería con ID {}: {}",
                    id, e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.estanteria-controller.edit.error", null, locale));

            return "redirect:/estanterias";
        }

        return loadPasillosAndShowForm(model, redirectAttributes, locale);
    }

    @PostMapping("/insert")
    public String insertEstanteria(@Valid @ModelAttribute("estanteria") Estanteria estanteria,
                                   BindingResult result, Model model,
                                   RedirectAttributes redirectAttributes,
                                   Locale locale) {
        logger.info("Insertando nueva estantería de material {}", estanteria.getMaterial());

        try {
            checkPasilloSelected(estanteria, result);

            if (result.hasErrors()) {
                return loadPasillosAndShowForm(model, redirectAttributes, locale);
            }

            estanteriaRepository.save(estanteria);

            logger.info("Estantería insertada con éxito.");

        } catch (DataAccessException e) {
            logger.error("Error al insertar la estantería: {}", e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.estanteria-controller.insert.error", null, locale));
        }

        return "redirect:/estanterias";
    }

    @PostMapping("/update")
    public String updateEstanteria(@Valid @ModelAttribute("estanteria") Estanteria estanteria,
                                   BindingResult result, Model model,
                                   RedirectAttributes redirectAttributes,
                                   Locale locale) {
        logger.info("Actualizando estantería con ID {}", estanteria.getId());

        try {
            checkPasilloSelected(estanteria, result);

            if (result.hasErrors()) {
                return loadPasillosAndShowForm(model, redirectAttributes, locale);
            }

            estanteriaRepository.save(estanteria);

            logger.info("Estantería con ID {} actualizada con éxito.", estanteria.getId());

        } catch (DataAccessException e) {
            logger.error("Error al actualizar la estantería con ID {}: {}",
                    estanteria.getId(), e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.estanteria-controller.update.error", null, locale));
        }

        return "redirect:/estanterias";
    }

    /**
     * Elimina una estantería mediante su identificador.
     * Si la estantería tiene cajas asociadas, la base de datos
     * impide su eliminación y se muestra el mensaje correspondiente.
     *
     * @param id identificador de la estantería que se quiere eliminar
     * @param redirectAttributes atributos utilizados para enviar mensajes
     *                           durante las redirecciones
     * @param locale configuración regional para obtener los mensajes
     * @return redirección a la lista de estanterías
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/delete")
    public String deleteEstanteria(@RequestParam("id") Long id,
                                   RedirectAttributes redirectAttributes,
                                   Locale locale) {
        logger.info("Eliminando estantería con ID {}", id);

        try {
            estanteriaRepository.deleteById(id);

            logger.info("Estantería con ID {} eliminada con éxito.", id);

        } catch (DataIntegrityViolationException e) {
            logger.warn("No se puede eliminar la estantería con ID {}: tiene cajas.", id);

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.estanteria-controller.delete.hasCajas", null, locale));

        } catch (DataAccessException e) {
            logger.error("Error al eliminar la estantería con ID {}: {}",
                    id, e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.estanteria-controller.delete.error", null, locale));
        }

        return "redirect:/estanterias";
    }

    private void checkPasilloSelected(Estanteria estanteria, BindingResult result) {
        if (estanteria.getPasillo() == null || estanteria.getPasillo().getId() == null) {
            result.rejectValue("pasillo.id", "msg.estanteria.pasillo.notNull");
        }
    }

    private String loadPasillosAndShowForm(Model model,
                                           RedirectAttributes redirectAttributes,
                                           Locale locale) {
        try {
            model.addAttribute("listPasillos", pasilloRepository.findAll());

            return "estanterias/estanteria-form";

        } catch (DataAccessException e) {
            logger.error("Error al cargar los pasillos: {}", e.getMessage());

            redirectAttributes.addFlashAttribute("errorMessage",
                    messageSource.getMessage(
                            "msg.estanteria-controller.pasillos.error", null, locale));

            return "redirect:/estanterias";
        }
    }
}