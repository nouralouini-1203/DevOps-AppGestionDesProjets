package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IProjetService;
import tn.esprit.backend.service.IProjetDetailleService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/projet-detaille")
@AllArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origin:http://localhost:4200}")
public class ProjetDetailleController {

    private final IProjetDetailleService projetDetailleService;
    private final IProjetService projetService;

    @PostMapping("/add")
    public ProjetDetaille addProjetDetaille(@RequestBody ProjetDetailleInput request) {
        return projetDetailleService.addProjetDetaille(apply(request, new ProjetDetaille()));
    }

    @PutMapping("/update")
    public ProjetDetaille updateProjetDetaille(@RequestBody ProjetDetailleInput request) {
        if (request.id() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant requis");
        }
        ProjetDetaille entity = projetDetailleService.getProjetDetailleById(request.id());
        if (entity == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ressource introuvable");
        }
        return projetDetailleService.updateProjetDetaille(apply(request, entity));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProjetDetaille(@PathVariable Long id) {
        projetDetailleService.deleteProjetDetaille(id);
    }

    @GetMapping("/get/{id}")
    public ProjetDetaille getProjetDetailleById(@PathVariable Long id) {
        return projetDetailleService.getProjetDetailleById(id);
    }

    @GetMapping("/all")
    public List<ProjetDetaille> getAllProjetsDetailles() {
        return projetDetailleService.getAllProjetsDetailles();
    }

    @GetMapping("/by-projet/{projetId}")
    public List<ProjetDetaille> getProjetDetaillesByProjet(@PathVariable Long projetId) {
        return projetDetailleService.getProjetDetaillesByProjet(projetId);
    }

    @PutMapping("/assign-projet/{projetDetailleId}/{projetId}")
    public ProjetDetaille assignProjetDetailleToProjet(@PathVariable Long projetDetailleId, @PathVariable Long projetId) {
        return projetDetailleService.assignProjetDetailleToProjet(projetDetailleId, projetId);
    }

    private ProjetDetaille apply(ProjetDetailleInput request, ProjetDetaille entity) {
        entity.setDescription(request.description());
        entity.setTechnologie(request.technologie());
        entity.setCoutProvisoire(request.coutProvisoire());
        entity.setDateDebut(request.dateDebut());
        Projet projet = null;
        if (request.projet() != null) {
            Long id = request.projet().id();
            if (id == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant de la liaison requis");
            }
            projet = projetService.getProjetById(id);
            if (projet == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ressource liée introuvable");
            }
        }
        entity.setProjet(projet);
        return entity;
    }

    public record ProjetDetailleInput(Long id, String description, String technologie, Double coutProvisoire, LocalDate dateDebut, ResourceReference projet) {}
}
