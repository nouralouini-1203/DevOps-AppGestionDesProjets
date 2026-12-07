package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.service.IEntrepriseService;
import tn.esprit.backend.service.IEquipeService;

import java.util.List;

@RestController
@RequestMapping("/equipe")
@AllArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origin:http://localhost:4200}")
public class EquipeController {

    private final IEquipeService equipeService;
    private final IEntrepriseService entrepriseService;

    @PostMapping("/add")
    public Equipe addEquipe(@RequestBody EquipeInput request) {
        return equipeService.addEquipe(apply(request, new Equipe()));
    }

    @PutMapping("/update")
    public Equipe updateEquipe(@RequestBody EquipeInput request) {
        if (request.id() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant requis");
        }
        Equipe entity = equipeService.getEquipeById(request.id());
        if (entity == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ressource introuvable");
        }
        return equipeService.updateEquipe(apply(request, entity));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
    }

    @GetMapping("/get/{id}")
    public Equipe getEquipeById(@PathVariable Long id) {
        return equipeService.getEquipeById(id);
    }

    @GetMapping("/all")
    public List<Equipe> getAllEquipes() {
        return equipeService.getAllEquipes();
    }

    @GetMapping("/by-entreprise/{entrepriseId}")
    public List<Equipe> getEquipesByEntreprise(@PathVariable Long entrepriseId) {
        return equipeService.getEquipesByEntreprise(entrepriseId);
    }

    @PutMapping("/assign-entreprise/{equipeId}/{entrepriseId}")
    public Equipe assignEquipeToEntreprise(@PathVariable Long equipeId, @PathVariable Long entrepriseId) {
        return equipeService.assignEquipeToEntreprise(equipeId, entrepriseId);
    }

    @PutMapping("/assign-projet/{equipeId}/{projetId}")
    public Equipe assignEquipeToProjet(@PathVariable Long equipeId, @PathVariable Long projetId) {
        return equipeService.assignEquipeToProjet(equipeId, projetId);
    }

    private Equipe apply(EquipeInput request, Equipe entity) {
        entity.setNom(request.nom());
        entity.setSpecialite(request.specialite());
        Entreprise entreprise = null;
        if (request.entreprise() != null) {
            Long id = request.entreprise().id();
            if (id == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant de la liaison requis");
            }
            entreprise = entrepriseService.getEntrepriseById(id);
            if (entreprise == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ressource liée introuvable");
            }
        }
        entity.setEntreprise(entreprise);
        return entity;
    }

    public record EquipeInput(Long id, String nom, String specialite, ResourceReference entreprise) {}
}
