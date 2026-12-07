package tn.esprit.backend.controller;

import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.service.IEntrepriseService;

import java.util.List;

@RestController
@RequestMapping("/entreprise")
@AllArgsConstructor
@CrossOrigin(origins = "${app.cors.allowed-origin:http://localhost:4200}")
public class EntrepriseController {

    private final IEntrepriseService entrepriseService;

    @PostMapping("/add")
    public Entreprise addEntreprise(@RequestBody EntrepriseInput request) {
        return entrepriseService.addEntreprise(apply(request, new Entreprise()));
    }

    @PutMapping("/update")
    public Entreprise updateEntreprise(@RequestBody EntrepriseInput request) {
        if (request.id() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Identifiant requis");
        }
        Entreprise entity = entrepriseService.getEntrepriseById(request.id());
        if (entity == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ressource introuvable");
        }
        return entrepriseService.updateEntreprise(apply(request, entity));
    }

    @DeleteMapping("/delete/{id}")
    public void deleteEntreprise(@PathVariable Long id) {
        entrepriseService.deleteEntreprise(id);
    }

    @GetMapping("/get/{id}")
    public Entreprise getEntrepriseById(@PathVariable Long id) {
        return entrepriseService.getEntrepriseById(id);
    }

    @GetMapping("/all")
    public List<Entreprise> getAllEntreprises() {
        return entrepriseService.getAllEntreprises();
    }

    private Entreprise apply(EntrepriseInput request, Entreprise entity) {
        entity.setNom(request.nom());
        entity.setAdresse(request.adresse());
        return entity;
    }

    public record EntrepriseInput(Long id, String nom, String adresse) {}
}
