package com.skindiagnosia.service;

import com.skindiagnosia.exception.BusinessException;
import com.skindiagnosia.model.dto.AnalyseFormRequest;
import com.skindiagnosia.model.dto.AnalyseResultat;
import com.skindiagnosia.model.dto.ProduitRecommandation;
import com.skindiagnosia.model.entity.AnalysePeau;
import com.skindiagnosia.model.entity.Utilisateur;
import com.skindiagnosia.repository.AnalysePeauRepository;
import com.skindiagnosia.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalysePeauService {

    private final AnalysePeauRepository analysePeauRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final MatchingProduitService matchingProduitService;
    private final UploadService uploadService;
    private final UtilisateurAnalyseService utilisateurAnalyseService;
    private final NotificationService notificationService;

    @Transactional
    public AnalyseResultat analyserPublic(AnalyseFormRequest form, MultipartFile photo) {
        validerFormulaire(form);
        Utilisateur utilisateur = utilisateurAnalyseService.resoudreUtilisateur(form);
        return executerAnalyse(form, photo, utilisateur);
    }

    @Transactional
    public AnalyseResultat analyser(Long utilisateurId, MultipartFile photo, Integer age, String typePeau) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable", HttpStatus.NOT_FOUND));
        AnalyseFormRequest form = AnalyseFormRequest.builder()
                .nomComplet(utilisateur.getNomComplet())
                .email(utilisateur.getEmail())
                .whatsapp(utilisateur.getTelephone())
                .anonyme(false)
                .envoiEmail(false)
                .envoiWhatsapp(false)
                .age(age)
                .typePeau(typePeau)
                .build();
        return executerAnalyse(form, photo, utilisateur);
    }

    private void validerFormulaire(AnalyseFormRequest form) {
        if (form.isAnonyme()) {
            if (!form.isEnvoiEmail() && !form.isEnvoiWhatsapp()) {
                return;
            }
            if (form.isEnvoiEmail() && (form.getEmail() == null || form.getEmail().isBlank())) {
                throw new BusinessException("Email requis pour recevoir le rapport par mail", HttpStatus.BAD_REQUEST);
            }
            if (form.isEnvoiWhatsapp() && (form.getWhatsapp() == null || form.getWhatsapp().isBlank())) {
                throw new BusinessException("Numéro WhatsApp requis pour recevoir le rapport", HttpStatus.BAD_REQUEST);
            }
            return;
        }
        if (form.getNomComplet() == null || form.getNomComplet().isBlank()) {
            throw new BusinessException("Le nom complet est obligatoire", HttpStatus.BAD_REQUEST);
        }
        if (form.getEmail() == null || form.getEmail().isBlank()) {
            throw new BusinessException("L'email est obligatoire", HttpStatus.BAD_REQUEST);
        }
    }

    private AnalyseResultat executerAnalyse(AnalyseFormRequest form, MultipartFile photo, Utilisateur utilisateur) {
        String photoUrl = uploadService.uploadTemporaire(photo);

        try {
            Map<String, Object> resultatIA = appelerApiIA(photoUrl);

            BigDecimal scoreAcne = toScore(resultatIA.get("acne"));
            BigDecimal scoreRides = toScore(resultatIA.get("wrinkles"));
            BigDecimal scoreCernes = toScore(resultatIA.get("dark_circles"));
            BigDecimal scorePores = toScore(resultatIA.get("pores"));
            BigDecimal scoreTaches = toScore(resultatIA.get("spots"));
            BigDecimal scoreRougeurs = toScore(resultatIA.get("redness"));
            BigDecimal scoreTeintTerne = toScore(resultatIA.get("dullness"));

            BigDecimal scoreGlobal = scoreAcne.add(scoreRides).add(scoreCernes).add(scorePores)
                    .add(scoreTaches).add(scoreRougeurs).add(scoreTeintTerne)
                    .divide(BigDecimal.valueOf(7), 4, RoundingMode.HALF_UP);

            String typePeauIa = extraireTypePeau(resultatIA);

            String emailContact = form.getEmail() != null ? form.getEmail().trim().toLowerCase() : null;
            String nomContact = form.getNomComplet() != null ? form.getNomComplet().trim() : null;
            if (utilisateur != null && !form.isAnonyme()) {
                nomContact = utilisateur.getNomComplet();
                emailContact = utilisateur.getEmail();
            }

            AnalysePeau analyse = AnalysePeau.builder()
                    .utilisateur(utilisateur)
                    .nomContact(nomContact)
                    .emailContact(emailContact)
                    .whatsappContact(form.getWhatsapp() != null ? form.getWhatsapp().trim() : null)
                    .analyseAnonyme(form.isAnonyme())
                    .envoiEmail(form.isEnvoiEmail())
                    .envoiWhatsapp(form.isEnvoiWhatsapp())
                    .typePeauDeclare(typePeauIa)
                    .scoreAcne(scoreAcne)
                    .scoreRides(scoreRides)
                    .scoreCernes(scoreCernes)
                    .scorePores(scorePores)
                    .scoreTaches(scoreTaches)
                    .scoreRougeurs(scoreRougeurs)
                    .scoreTeintTerne(scoreTeintTerne)
                    .scoreGlobal(scoreGlobal)
                    .resultatBrutIa(resultatIA)
                    .conseils(genererConseils(scoreAcne, scoreRides, scoreCernes))
                    .rapportEnvoye(false)
                    .build();

            analyse = analysePeauRepository.save(analyse);

            AnalyseResultat resultat = AnalyseResultat.builder()
                    .analyseId(analyse.getId())
                    .scoreAcne(scoreAcne)
                    .scoreRides(scoreRides)
                    .scoreCernes(scoreCernes)
                    .scorePores(scorePores)
                    .scoreTaches(scoreTaches)
                    .scoreRougeurs(scoreRougeurs)
                    .scoreTeintTerne(scoreTeintTerne)
                    .scoreGlobal(scoreGlobal)
                    .conseils(analyse.getConseils())
                    .typePeauDetecte(typePeauIa)
                    .build();

            List<ProduitRecommandation> produits = matchingProduitService.recommander(resultat);
            resultat.setProduitsRecommandes(produits);

            if (form.isEnvoiEmail() || form.isEnvoiWhatsapp()) {
                notificationService.envoyerRapport(analyse, resultat);
                analyse.setRapportEnvoye(true);
                analysePeauRepository.save(analyse);
            }

            return resultat;
        } finally {
            uploadService.supprimer(photoUrl);
        }
    }

    public List<AnalysePeau> historique(Long utilisateurId) {
        return analysePeauRepository.findByUtilisateurIdOrderByDateAnalyseDesc(utilisateurId);
    }

    private Map<String, Object> appelerApiIA(String photoUrl) {
        Map<String, Object> mock = new HashMap<>();
        mock.put("acne", 0.72);
        mock.put("wrinkles", 0.35);
        mock.put("dark_circles", 0.68);
        mock.put("pores", 0.55);
        mock.put("spots", 0.40);
        mock.put("redness", 0.30);
        mock.put("dullness", 0.50);
        mock.put("skin_type", "mixte");
        mock.put("photo_url", photoUrl);
        return mock;
    }

    private String extraireTypePeau(Map<String, Object> resultatIA) {
        Object skinType = resultatIA.get("skin_type");
        if (skinType != null && !skinType.toString().isBlank()) {
            return normaliserTypePeau(skinType.toString());
        }
        double acne = toScore(resultatIA.get("acne")).doubleValue();
        double rides = toScore(resultatIA.get("wrinkles")).doubleValue();
        double secheresse = toScore(resultatIA.get("dullness")).doubleValue();
        if (acne > 0.55) {
            return "grasse";
        }
        if (secheresse > 0.55 && rides > 0.45) {
            return "seche";
        }
        if (acne > 0.35 && secheresse > 0.35) {
            return "mixte";
        }
        return "normale";
    }

    private String normaliserTypePeau(String raw) {
        String v = raw.trim().toLowerCase();
        return switch (v) {
            case "oily", "grasse", "gras" -> "grasse";
            case "dry", "seche", "sèche", "sec" -> "seche";
            case "combination", "mixte" -> "mixte";
            case "normal", "normale" -> "normale";
            case "sensitive", "sensible" -> "sensible";
            default -> v;
        };
    }

    private BigDecimal toScore(Object value) {
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue()).setScale(4, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }

    private String genererConseils(BigDecimal acne, BigDecimal rides, BigDecimal cernes) {
        StringBuilder sb = new StringBuilder();
        if (acne.doubleValue() > 0.5) {
            sb.append("Utilisez un nettoyant doux anti-imperfections. ");
        }
        if (rides.doubleValue() > 0.5) {
            sb.append("Intégrez un sérum à la vitamine C le matin. ");
        }
        if (cernes.doubleValue() > 0.5) {
            sb.append("Appliquez une crème contour des yeux enrichie en caféine. ");
        }
        if (sb.isEmpty()) {
            sb.append("Votre peau est en bonne santé. Maintenez une routine hydratante quotidienne.");
        }
        return sb.toString().trim();
    }
}
