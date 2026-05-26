package com.skindiagnosia.service;

import com.skindiagnosia.exception.BusinessException;
import com.skindiagnosia.model.dto.marque.*;
import com.skindiagnosia.model.entity.*;
import com.skindiagnosia.repository.*;
import com.skindiagnosia.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MarqueService {

    private final MarqueRepository marqueRepository;
    private final ProduitRepository produitRepository;
    private final AbonnementRepository abonnementRepository;
    private final PlanAbonnementRepository planAbonnementRepository;
    private final PaiementRepository paiementRepository;
    private final CategorieProduitRepository categorieProduitRepository;
    @Transactional(readOnly = true)
    public MarqueDashboardDto getDashboard(UserPrincipal principal) {
        Marque marque = getMarque(principal);
        long total = produitRepository.countByMarqueId(marque.getId());
        long approuves = produitRepository.countByMarqueIdAndApprouveParAdminTrue(marque.getId());
        long enAttente = produitRepository.countByMarqueIdAndApprouveParAdminFalse(marque.getId());

        Abonnement actif = abonnementRepository.findByMarqueIdAndStatut(marque.getId(), StatutAbonnement.ACTIF)
                .orElse(null);
        boolean abonnementActif = actif != null && (actif.getDateFin() == null
                || actif.getDateFin().isAfter(LocalDateTime.now()));

        Integer limite = actif != null ? actif.getPlan().getNombreProduitsMax() : 0;
        boolean peutAjouter = abonnementActif && (limite >= 999999 || total < limite);

        return MarqueDashboardDto.builder()
                .marqueId(marque.getId())
                .nomMarque(marque.getNomMarque())
                .valideParAdmin(marque.getValideParAdmin())
                .commentaireAdmin(marque.getCommentaireAdmin())
                .nomProprietaire(marque.getUtilisateur().getNomComplet())
                .emailProprietaire(marque.getUtilisateur().getEmail())
                .nombreProduits(total)
                .produitsApprouves(approuves)
                .produitsEnAttente(enAttente)
                .abonnementActif(abonnementActif)
                .abonnementCourant(actif != null ? AbonnementMarqueDto.from(actif) : null)
                .limiteProduits(limite)
                .peutAjouterProduit(peutAjouter)
                .build();
    }

    @Transactional(readOnly = true)
    public MarqueProfilRequest getProfil(UserPrincipal principal) {
        Marque marque = getMarque(principal);
        MarqueProfilRequest dto = new MarqueProfilRequest();
        dto.setNomMarque(marque.getNomMarque());
        dto.setDescription(marque.getDescription());
        dto.setSiteWeb(marque.getSiteWeb());
        dto.setInstagram(marque.getInstagram());
        dto.setVille(marque.getVille());
        dto.setPays(marque.getPays());
        return dto;
    }

    @Transactional
    public MarqueProfilRequest mettreAJourProfil(UserPrincipal principal, MarqueProfilRequest request) {
        Marque marque = getMarque(principal);
        if (request.getNomMarque() != null && !request.getNomMarque().isBlank()) {
            marque.setNomMarque(request.getNomMarque().trim());
        }
        marque.setDescription(request.getDescription());
        marque.setSiteWeb(request.getSiteWeb());
        marque.setInstagram(request.getInstagram());
        marque.setVille(request.getVille());
        marque.setPays(request.getPays());
        marqueRepository.save(marque);
        return getProfil(principal);
    }

    @Transactional(readOnly = true)
    public List<ProduitMarqueDto> listerProduits(UserPrincipal principal) {
        return produitRepository.findByMarqueId(getMarque(principal).getId()).stream()
                .map(ProduitMarqueDto::from)
                .toList();
    }

    @Transactional
    public ProduitMarqueDto creerProduit(UserPrincipal principal, ProduitMarqueRequest request) {
        Marque marque = getMarque(principal);
        verifierPeutAjouterProduit(marque.getId());

        Produit produit = mapProduit(new Produit(), request);
        produit.setMarque(marque);
        produit.setActif(true);
        produit.setApprouveParAdmin(false);
        return ProduitMarqueDto.from(produitRepository.save(produit));
    }

    @Transactional
    public ProduitMarqueDto modifierProduit(UserPrincipal principal, Long produitId, ProduitMarqueRequest request) {
        Produit produit = getProduitMarque(principal, produitId);
        mapProduit(produit, request);
        return ProduitMarqueDto.from(produitRepository.save(produit));
    }

    @Transactional
    public void supprimerProduit(UserPrincipal principal, Long produitId) {
        Produit produit = getProduitMarque(principal, produitId);
        produit.setActif(false);
        produitRepository.save(produit);
    }

    @Transactional(readOnly = true)
    public List<PlanAbonnement> listerPlansDisponibles() {
        return planAbonnementRepository.findByActifTrue();
    }

    @Transactional(readOnly = true)
    public AbonnementMarqueDto getAbonnementCourant(UserPrincipal principal) {
        return abonnementRepository.findByMarqueIdAndStatut(getMarque(principal).getId(), StatutAbonnement.ACTIF)
                .map(AbonnementMarqueDto::from)
                .orElse(null);
    }

    @Transactional
    public AbonnementMarqueDto souscrirePlan(UserPrincipal principal, Long planId) {
        Marque marque = getMarque(principal);
        PlanAbonnement plan = planAbonnementRepository.findById(planId)
                .orElseThrow(() -> new BusinessException("Plan introuvable", HttpStatus.NOT_FOUND));
        if (!Boolean.TRUE.equals(plan.getActif())) {
            throw new BusinessException("Ce plan n'est plus disponible", HttpStatus.BAD_REQUEST);
        }

        abonnementRepository.findByMarqueIdAndStatut(marque.getId(), StatutAbonnement.ACTIF)
                .ifPresent(a -> {
                    a.setStatut(StatutAbonnement.ANNULE);
                    a.setDateFin(LocalDateTime.now());
                    abonnementRepository.save(a);
                });

        LocalDateTime debut = LocalDateTime.now();
        Abonnement abonnement = Abonnement.builder()
                .marque(marque)
                .plan(plan)
                .statut(StatutAbonnement.ACTIF)
                .dateDebut(debut)
                .dateFin(debut.plusMonths(1))
                .renouvellementAuto(true)
                .build();
        abonnement = abonnementRepository.save(abonnement);

        Utilisateur payeur = marque.getUtilisateur();
        paiementRepository.save(Paiement.builder()
                .typePaiement(TypePaiement.ABONNEMENT)
                .payeur(payeur)
                .marque(marque)
                .abonnement(abonnement)
                .montant(plan.getPrixMensuel())
                .devise("EUR")
                .statutPaiement(StatutPaiement.REUSSI)
                .datePaiement(LocalDateTime.now())
                .build());

        return AbonnementMarqueDto.from(abonnement);
    }

    private Marque getMarque(UserPrincipal principal) {
        if (principal.getMarqueId() == null) {
            throw new BusinessException("Compte vendeur sans marque associée", HttpStatus.BAD_REQUEST);
        }
        return marqueRepository.findByIdWithUtilisateur(principal.getMarqueId())
                .orElseThrow(() -> new BusinessException("Marque introuvable", HttpStatus.NOT_FOUND));
    }

    private Produit getProduitMarque(UserPrincipal principal, Long produitId) {
        Produit produit = produitRepository.findById(produitId)
                .orElseThrow(() -> new BusinessException("Produit introuvable", HttpStatus.NOT_FOUND));
        if (!produit.getMarque().getId().equals(principal.getMarqueId())) {
            throw new BusinessException("Accès refusé à ce produit", HttpStatus.FORBIDDEN);
        }
        return produit;
    }

    private void verifierPeutAjouterProduit(Long marqueId) {
        Abonnement actif = abonnementRepository.findByMarqueIdAndStatut(marqueId, StatutAbonnement.ACTIF)
                .orElseThrow(() -> new BusinessException(
                        "Abonnez-vous à un plan pour ajouter des produits", HttpStatus.BAD_REQUEST));

        if (actif.getDateFin() != null && actif.getDateFin().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Votre abonnement a expiré", HttpStatus.BAD_REQUEST);
        }

        int max = actif.getPlan().getNombreProduitsMax();
        long count = produitRepository.countByMarqueId(marqueId);
        if (max < 999999 && count >= max) {
            throw new BusinessException("Limite de produits atteinte pour votre plan", HttpStatus.BAD_REQUEST);
        }
    }

    private Produit mapProduit(Produit produit, ProduitMarqueRequest request) {
        produit.setNom(request.getNom().trim());
        produit.setDescription(request.getDescription());
        produit.setPrix(request.getPrix());
        produit.setPrixPromo(request.getPrixPromo());
        produit.setStock(request.getStock() != null ? request.getStock() : 0);
        produit.setImagePrincipale(request.getImagePrincipale());
        produit.setLienAchatExterne(request.getLienAchatExterne());
        produit.setAchetableSurPlateforme(
                request.getAchetableSurPlateforme() != null ? request.getAchetableSurPlateforme() : false);
        produit.setTypePeauCible(request.getTypePeauCible());

        if (request.getCategorieId() != null) {
            CategorieProduit cat = categorieProduitRepository.findById(request.getCategorieId())
                    .orElseThrow(() -> new BusinessException("Catégorie introuvable", HttpStatus.NOT_FOUND));
            produit.setCategorie(cat);
        }
        return produit;
    }
}
