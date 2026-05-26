package com.skindiagnosia.service;

import com.skindiagnosia.exception.BusinessException;
import com.skindiagnosia.model.dto.admin.AdminStatsDto;
import com.skindiagnosia.model.dto.admin.AnalyseAdminDto;
import com.skindiagnosia.model.dto.admin.MarqueAdminDto;
import com.skindiagnosia.model.dto.admin.PlanAbonnementRequest;
import com.skindiagnosia.model.dto.admin.ProduitAdminDto;
import com.skindiagnosia.model.dto.admin.UtilisateurAdminDto;
import com.skindiagnosia.model.entity.*;
import com.skindiagnosia.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final MarqueRepository marqueRepository;
    private final PlanAbonnementRepository planAbonnementRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final AnalysePeauRepository analysePeauRepository;
    private final ProduitRepository produitRepository;
    private final CommandeRepository commandeRepository;
    private final AbonnementRepository abonnementRepository;
    private final PaiementRepository paiementRepository;

    @Transactional(readOnly = true)
    public AdminStatsDto getStatistiques() {
        BigDecimal ca = commandeRepository.sumChiffreAffaires();
        return AdminStatsDto.builder()
                .utilisateurs(utilisateurRepository.count())
                .utilisateursSimples(utilisateurRepository.countByRole(Role.ROLE_USER))
                .marquesTotal(marqueRepository.count())
                .marquesActives(marqueRepository.countByValideParAdminTrue())
                .marquesEnAttente(marqueRepository.countByValideParAdminFalse())
                .analysesTotal(analysePeauRepository.count())
                .utilisateursAyantAnalyse(analysePeauRepository.countDistinctUtilisateursAvecAnalyse())
                .analysesAnonymes(analysePeauRepository.countAnalysesAnonymes())
                .produitsTotal(produitRepository.count())
                .produitsEnAttente(produitRepository.countByApprouveParAdminFalse())
                .produitsApprouves(produitRepository.countByApprouveParAdminTrue())
                .commandesTotal(commandeRepository.count())
                .chiffreAffaires(ca != null ? ca : BigDecimal.ZERO)
                .build();
    }

    @Transactional(readOnly = true)
    public List<MarqueAdminDto> listerMarques(Boolean valide) {
        List<Marque> marques = valide != null
                ? marqueRepository.findByValideParAdminWithUtilisateur(valide)
                : marqueRepository.findAllWithUtilisateur();
        return marques.stream().map(MarqueAdminDto::from).toList();
    }

    @Transactional
    public MarqueAdminDto validerMarque(Long id, String commentaire) {
        Marque marque = marqueRepository.findByIdWithUtilisateur(id)
                .orElseThrow(() -> new BusinessException("Marque introuvable", HttpStatus.NOT_FOUND));
        marque.setValideParAdmin(true);
        marque.setDateValidation(LocalDateTime.now());
        if (commentaire != null) {
            marque.setCommentaireAdmin(commentaire);
        }
        return MarqueAdminDto.from(marqueRepository.save(marque));
    }

    @Transactional
    public MarqueAdminDto refuserMarque(Long id, String commentaire) {
        Marque marque = marqueRepository.findByIdWithUtilisateur(id)
                .orElseThrow(() -> new BusinessException("Marque introuvable", HttpStatus.NOT_FOUND));
        marque.setValideParAdmin(false);
        marque.setDateValidation(null);
        marque.setCommentaireAdmin(commentaire);
        return MarqueAdminDto.from(marqueRepository.save(marque));
    }

    @Transactional(readOnly = true)
    public List<ProduitAdminDto> listerProduitsEnAttente() {
        return produitRepository.findEnAttenteModeration().stream()
                .map(ProduitAdminDto::from)
                .toList();
    }

    @Transactional
    public ProduitAdminDto approuverProduit(Long id) {
        Produit produit = produitRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new BusinessException("Produit introuvable", HttpStatus.NOT_FOUND));
        produit.setApprouveParAdmin(true);
        return ProduitAdminDto.from(produitRepository.save(produit));
    }

    @Transactional
    public ProduitAdminDto refuserProduit(Long id) {
        Produit produit = produitRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new BusinessException("Produit introuvable", HttpStatus.NOT_FOUND));
        produit.setApprouveParAdmin(false);
        produit.setActif(false);
        return ProduitAdminDto.from(produitRepository.save(produit));
    }

    @Transactional(readOnly = true)
    public List<PlanAbonnement> listerPlans() {
        return planAbonnementRepository.findAll();
    }

    @Transactional
    public PlanAbonnement creerPlan(PlanAbonnementRequest request) {
        PlanAbonnement plan = mapPlan(new PlanAbonnement(), request);
        return planAbonnementRepository.save(plan);
    }

    @Transactional
    public PlanAbonnement modifierPlan(Long id, PlanAbonnementRequest request) {
        PlanAbonnement plan = planAbonnementRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Plan introuvable", HttpStatus.NOT_FOUND));
        return planAbonnementRepository.save(mapPlan(plan, request));
    }

    @Transactional
    public void supprimerPlan(Long id) {
        PlanAbonnement plan = planAbonnementRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Plan introuvable", HttpStatus.NOT_FOUND));
        plan.setActif(false);
        planAbonnementRepository.save(plan);
    }

    @Transactional(readOnly = true)
    public List<AnalyseAdminDto> listerAnalyses() {
        return analysePeauRepository.findAllWithUtilisateurOrderByDateDesc().stream()
                .map(AnalyseAdminDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UtilisateurAdminDto> listerUtilisateurs(Role role) {
        List<Utilisateur> utilisateurs = role != null
                ? utilisateurRepository.findByRoleOrderByDateInscriptionDesc(role)
                : utilisateurRepository.findAllByOrderByDateInscriptionDesc();
        return utilisateurs.stream().map(this::toUtilisateurAdminDto).toList();
    }

    @Transactional
    public UtilisateurAdminDto bannirUtilisateur(Long id) {
        Utilisateur u = findUtilisateurForModeration(id);
        u.setActif(false);
        return toUtilisateurAdminDto(utilisateurRepository.save(u));
    }

    @Transactional
    public UtilisateurAdminDto debannirUtilisateur(Long id) {
        Utilisateur u = findUtilisateurForModeration(id);
        u.setActif(true);
        return toUtilisateurAdminDto(utilisateurRepository.save(u));
    }

    private Utilisateur findUtilisateurForModeration(Long id) {
        Utilisateur u = utilisateurRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable", HttpStatus.NOT_FOUND));
        if (u.getRole() == Role.ROLE_ADMIN) {
            throw new BusinessException("Impossible de bannir un administrateur", HttpStatus.FORBIDDEN);
        }
        return u;
    }

    private UtilisateurAdminDto toUtilisateurAdminDto(Utilisateur u) {
        long nbAnalyses = analysePeauRepository.countByUtilisateurId(u.getId());
        LocalDateTime derniereAnalyse = analysePeauRepository
                .findByUtilisateurIdOrderByDateAnalyseDesc(u.getId()).stream()
                .findFirst()
                .map(AnalysePeau::getDateAnalyse)
                .orElse(null);

        UtilisateurAdminDto.UtilisateurAdminDtoBuilder builder = UtilisateurAdminDto.builder()
                .id(u.getId())
                .nomComplet(u.getNomComplet())
                .email(u.getEmail())
                .telephone(u.getTelephone())
                .role(u.getRole())
                .roleLibelle(libelleRole(u.getRole()))
                .actif(u.getActif())
                .banni(!Boolean.TRUE.equals(u.getActif()))
                .dateInscription(u.getDateInscription())
                .derniereConnexion(u.getDerniereConnexion())
                .nombreAnalyses(nbAnalyses)
                .derniereAnalyse(derniereAnalyse)
                .aUtiliseIA(nbAnalyses > 0);

        if (u.getRole() == Role.ROLE_MARQUE && u.getMarqueId() != null) {
            enrichirInfosMarque(builder, u);
        } else {
            builder.planAbonnement("—")
                    .statutAbonnement("—")
                    .statutPaiement("—")
                    .paiementAJour(null)
                    .doitPayer(false)
                    .libelleSituation(u.getRole() == Role.ROLE_USER ? "Gratuit" : "—");
        }

        return builder.build();
    }

    private void enrichirInfosMarque(UtilisateurAdminDto.UtilisateurAdminDtoBuilder builder, Utilisateur u) {
        Marque marque = marqueRepository.findById(u.getMarqueId()).orElse(null);
        if (marque != null) {
            builder.marqueId(marque.getId())
                    .nomMarque(marque.getNomMarque())
                    .marqueValidee(marque.getValideParAdmin());
        }

        Abonnement abonnement = abonnementRepository.findByMarqueIdAndStatut(u.getMarqueId(), StatutAbonnement.ACTIF)
                .or(() -> abonnementRepository.findFirstByMarqueIdOrderByDateDebutDesc(u.getMarqueId()))
                .orElse(null);

        Paiement dernierPaiement = null;
        if (u.getMarqueId() != null) {
            List<Paiement> paiements = paiementRepository.findAbonnementsByMarqueId(u.getMarqueId());
            if (!paiements.isEmpty()) {
                dernierPaiement = paiements.get(0);
            }
        }

        if (abonnement != null) {
            builder.planAbonnement(abonnement.getPlan().getNom())
                    .statutAbonnement(abonnement.getStatut().name())
                    .dateFinAbonnement(abonnement.getDateFin());
        } else {
            builder.planAbonnement("Aucun")
                    .statutAbonnement("AUCUN");
        }

        if (dernierPaiement != null) {
            builder.statutPaiement(dernierPaiement.getStatutPaiement().name())
                    .montantDernierPaiement(dernierPaiement.getMontant())
                    .dateDernierPaiement(dernierPaiement.getDatePaiement());
        } else {
            builder.statutPaiement("AUCUN");
        }

        boolean paiementAJour = computePaiementAJour(abonnement, dernierPaiement);
        boolean doitPayer = computeDoitPayer(abonnement, dernierPaiement, paiementAJour);

        builder.paiementAJour(paiementAJour)
                .doitPayer(doitPayer)
                .libelleSituation(computeLibelleSituation(abonnement, dernierPaiement, paiementAJour, doitPayer));
    }

    private boolean computePaiementAJour(Abonnement abonnement, Paiement dernierPaiement) {
        if (abonnement == null) {
            return false;
        }
        if (abonnement.getStatut() != StatutAbonnement.ACTIF) {
            return false;
        }
        if (abonnement.getDateFin() != null && abonnement.getDateFin().isBefore(LocalDateTime.now())) {
            return false;
        }
        if (dernierPaiement == null) {
            return false;
        }
        return dernierPaiement.getStatutPaiement() == StatutPaiement.REUSSI;
    }

    private boolean computeDoitPayer(Abonnement abonnement, Paiement dernierPaiement, boolean paiementAJour) {
        if (abonnement == null) {
            return true;
        }
        if (paiementAJour) {
            return false;
        }
        if (abonnement.getStatut() == StatutAbonnement.EXPIRE || abonnement.getStatut() == StatutAbonnement.ANNULE) {
            return true;
        }
        if (dernierPaiement == null) {
            return true;
        }
        return dernierPaiement.getStatutPaiement() == StatutPaiement.EN_ATTENTE
                || dernierPaiement.getStatutPaiement() == StatutPaiement.ECHOUE;
    }

    private String computeLibelleSituation(Abonnement abonnement, Paiement dernierPaiement,
                                         boolean paiementAJour, boolean doitPayer) {
        if (abonnement == null) {
            return "Sans abonnement";
        }
        if (paiementAJour) {
            return "Payé — " + abonnement.getPlan().getNom();
        }
        if (dernierPaiement != null && dernierPaiement.getStatutPaiement() == StatutPaiement.EN_ATTENTE) {
            return "Paiement en attente";
        }
        if (doitPayer) {
            if (abonnement.getStatut() == StatutAbonnement.EXPIRE) {
                return "Abonnement expiré — doit payer";
            }
            if (dernierPaiement != null && dernierPaiement.getStatutPaiement() == StatutPaiement.ECHOUE) {
                return "Paiement échoué — doit payer";
            }
            return "Impayé — doit payer";
        }
        return abonnement.getPlan().getNom() + " (" + abonnement.getStatut() + ")";
    }

    private String libelleRole(Role role) {
        return switch (role) {
            case ROLE_ADMIN -> "Administrateur";
            case ROLE_MARQUE -> "Marque / Vendeur";
            case ROLE_USER -> "Utilisateur";
        };
    }

    private PlanAbonnement mapPlan(PlanAbonnement plan, PlanAbonnementRequest request) {
        plan.setNom(request.getNom());
        plan.setDescription(request.getDescription());
        plan.setPrixMensuel(request.getPrixMensuel());
        plan.setPrixAnnuel(request.getPrixAnnuel());
        plan.setNombreProduitsMax(request.getNombreProduitsMax());
        plan.setAnalysesParMois(request.getAnalysesParMois());
        plan.setCommissionPourcent(request.getCommissionPourcent());
        plan.setActif(request.getActif() != null ? request.getActif() : true);
        return plan;
    }
}
