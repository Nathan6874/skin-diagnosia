package com.skindiagnosia.config;

import com.skindiagnosia.model.entity.*;
import com.skindiagnosia.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Configuration
@Profile("local")
@RequiredArgsConstructor
public class LocalDataInitializer {

    private final UtilisateurRepository utilisateurRepository;
    private final PlanAbonnementRepository planAbonnementRepository;
    private final TagProduitRepository tagProduitRepository;
    private final CategorieProduitRepository categorieProduitRepository;
    private final MarqueRepository marqueRepository;
    private final ProduitRepository produitRepository;
    private final AbonnementRepository abonnementRepository;
    private final PaiementRepository paiementRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedLocalData() {
        return args -> {
            if (utilisateurRepository.existsByEmail("admin@skindiagnosia.com")) {
                return;
            }

            utilisateurRepository.save(Utilisateur.builder()
                    .nomComplet("Super Admin")
                    .email("admin@skindiagnosia.com")
                    .motDePasse(passwordEncoder.encode("Admin123!"))
                    .role(Role.ROLE_ADMIN)
                    .emailVerifie(true)
                    .actif(true)
                    .build());

            PlanAbonnement planStarter = planAbonnementRepository.save(PlanAbonnement.builder()
                    .nom("Starter").description("Plan de démarrage")
                    .prixMensuel(new BigDecimal("29.00")).prixAnnuel(new BigDecimal("290.00"))
                    .nombreProduitsMax(10).analysesParMois(500)
                    .commissionPourcent(new BigDecimal("15.00")).actif(true).build());
            planAbonnementRepository.save(PlanAbonnement.builder()
                    .nom("Business").description("Plan professionnel")
                    .prixMensuel(new BigDecimal("79.00")).prixAnnuel(new BigDecimal("790.00"))
                    .nombreProduitsMax(50).analysesParMois(2500)
                    .commissionPourcent(new BigDecimal("10.00")).actif(true).build());
            planAbonnementRepository.save(PlanAbonnement.builder()
                    .nom("Premium").description("Plan illimité")
                    .prixMensuel(new BigDecimal("199.00")).prixAnnuel(new BigDecimal("1990.00"))
                    .nombreProduitsMax(999999).analysesParMois(999999)
                    .commissionPourcent(new BigDecimal("5.00")).actif(true).build());

            String[][] tags = {
                    {"anti-acné", "acne"}, {"anti-rides", "rides"}, {"anti-cernes", "cernes"},
                    {"anti-pores", "pores_dilates"}, {"eclat", "teint_terne"}
            };
            for (String[] t : tags) {
                tagProduitRepository.save(TagProduit.builder().nom(t[0]).problemePeauAssocie(t[1]).build());
            }

            CategorieProduit categorie = categorieProduitRepository.save(CategorieProduit.builder()
                    .nom("Sérum").description("Sérums").ordreAffichage(1).build());

            Utilisateur vendeur = utilisateurRepository.save(Utilisateur.builder()
                    .nomComplet("Marie Dupont")
                    .email("marque-demo@skindiagnosia.com")
                    .motDePasse(passwordEncoder.encode("Marque123!"))
                    .role(Role.ROLE_MARQUE)
                    .emailVerifie(true)
                    .actif(true)
                    .build());

            Marque marqueDemo = marqueRepository.save(Marque.builder()
                    .utilisateur(vendeur)
                    .nomMarque("Glow Nature")
                    .description("Cosmétiques naturels et bio")
                    .siteWeb("https://glow-nature.example.com")
                    .ville("Paris")
                    .pays("France")
                    .valideParAdmin(false)
                    .build());
            vendeur.setMarqueId(marqueDemo.getId());
            utilisateurRepository.save(vendeur);

            produitRepository.save(Produit.builder()
                    .marque(marqueDemo)
                    .categorie(categorie)
                    .nom("Sérum Vitamine C Éclat")
                    .description("Sérum concentré anti-taches et teint terne")
                    .prix(new BigDecimal("34.90"))
                    .actif(true)
                    .approuveParAdmin(false)
                    .build());

            utilisateurRepository.save(Utilisateur.builder()
                    .nomComplet("Jean Martin")
                    .email("jean.martin@example.com")
                    .motDePasse(passwordEncoder.encode("User123!"))
                    .role(Role.ROLE_USER)
                    .emailVerifie(true)
                    .actif(true)
                    .build());

            Utilisateur vendeurPaye = utilisateurRepository.save(Utilisateur.builder()
                    .nomComplet("Sophie Laurent")
                    .email("sophie@bioskin.com")
                    .motDePasse(passwordEncoder.encode("Marque123!"))
                    .role(Role.ROLE_MARQUE)
                    .emailVerifie(true)
                    .actif(true)
                    .build());
            Marque marquePayee = marqueRepository.save(Marque.builder()
                    .utilisateur(vendeurPaye)
                    .nomMarque("Bio Skin")
                    .description("Soins bio premium")
                    .ville("Lyon")
                    .pays("France")
                    .valideParAdmin(true)
                    .dateValidation(LocalDateTime.now())
                    .build());
            vendeurPaye.setMarqueId(marquePayee.getId());
            utilisateurRepository.save(vendeurPaye);

            Abonnement aboActif = abonnementRepository.save(Abonnement.builder()
                    .marque(marquePayee)
                    .plan(planStarter)
                    .statut(StatutAbonnement.ACTIF)
                    .dateDebut(LocalDateTime.now().minusMonths(1))
                    .dateFin(LocalDateTime.now().plusMonths(1))
                    .renouvellementAuto(true)
                    .build());
            paiementRepository.save(Paiement.builder()
                    .typePaiement(TypePaiement.ABONNEMENT)
                    .payeur(vendeurPaye)
                    .marque(marquePayee)
                    .abonnement(aboActif)
                    .montant(planStarter.getPrixMensuel())
                    .statutPaiement(StatutPaiement.REUSSI)
                    .datePaiement(LocalDateTime.now().minusMonths(1))
                    .build());

            Utilisateur vendeurImpaye = utilisateurRepository.save(Utilisateur.builder()
                    .nomComplet("Paul Mercier")
                    .email("paul@beautecare.fr")
                    .motDePasse(passwordEncoder.encode("Marque123!"))
                    .role(Role.ROLE_MARQUE)
                    .emailVerifie(true)
                    .actif(true)
                    .build());
            Marque marqueImpayee = marqueRepository.save(Marque.builder()
                    .utilisateur(vendeurImpaye)
                    .nomMarque("Beauté Care")
                    .ville("Marseille")
                    .pays("France")
                    .valideParAdmin(true)
                    .build());
            vendeurImpaye.setMarqueId(marqueImpayee.getId());
            utilisateurRepository.save(vendeurImpaye);
            PlanAbonnement planBusiness = planAbonnementRepository.findAll().stream()
                    .filter(p -> "Business".equals(p.getNom())).findFirst().orElse(planStarter);
            Abonnement aboExpire = abonnementRepository.save(Abonnement.builder()
                    .marque(marqueImpayee)
                    .plan(planBusiness)
                    .statut(StatutAbonnement.EXPIRE)
                    .dateDebut(LocalDateTime.now().minusMonths(2))
                    .dateFin(LocalDateTime.now().minusDays(5))
                    .build());
            paiementRepository.save(Paiement.builder()
                    .typePaiement(TypePaiement.ABONNEMENT)
                    .payeur(vendeurImpaye)
                    .marque(marqueImpayee)
                    .abonnement(aboExpire)
                    .montant(planBusiness.getPrixMensuel())
                    .statutPaiement(StatutPaiement.ECHOUE)
                    .build());
        };
    }
}
