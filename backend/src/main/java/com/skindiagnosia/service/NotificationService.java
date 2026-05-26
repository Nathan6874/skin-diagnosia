package com.skindiagnosia.service;

import com.skindiagnosia.model.dto.AnalyseResultat;
import com.skindiagnosia.model.entity.AnalysePeau;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailFrom;

    @Value("${app.notifications.whatsapp-enabled:false}")
    private boolean whatsappEnabled;

    public void envoyerRapport(AnalysePeau analyse, AnalyseResultat resultat) {
        if (Boolean.TRUE.equals(analyse.getEnvoiEmail()) && analyse.getEmailContact() != null) {
            envoyerParEmail(analyse, resultat);
        }
        if (Boolean.TRUE.equals(analyse.getEnvoiWhatsapp()) && analyse.getWhatsappContact() != null) {
            envoyerParWhatsapp(analyse, resultat);
        }
    }

    private void envoyerParEmail(AnalysePeau analyse, AnalyseResultat resultat) {
        String corps = buildRapportTexte(analyse, resultat);
        if (mailSender == null || mailFrom == null || mailFrom.isBlank()) {
            log.info("[EMAIL simulé] À: {} — Sujet: Votre analyse Skin Diagnosia\n{}", analyse.getEmailContact(), corps);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailFrom);
            message.setTo(analyse.getEmailContact());
            message.setSubject("Votre analyse de peau — Skin Diagnosia");
            message.setText(corps);
            mailSender.send(message);
            log.info("Rapport envoyé par email à {}", analyse.getEmailContact());
        } catch (Exception e) {
            log.error("Échec envoi email à {}", analyse.getEmailContact(), e);
        }
    }

    private void envoyerParWhatsapp(AnalysePeau analyse, AnalyseResultat resultat) {
        String corps = buildRapportTexte(analyse, resultat);
        if (!whatsappEnabled) {
            log.info("[WhatsApp simulé] À: {} — Message:\n{}", analyse.getWhatsappContact(), corps);
            return;
        }
        // TODO: intégration Twilio WhatsApp API
        log.info("WhatsApp à configurer pour {}", analyse.getWhatsappContact());
    }

    private String buildRapportTexte(AnalysePeau analyse, AnalyseResultat resultat) {
        int score = resultat.getScoreGlobal() != null
                ? (int) (resultat.getScoreGlobal().doubleValue() * 100) : 0;
        StringBuilder sb = new StringBuilder();
        sb.append("Bonjour");
        if (analyse.getNomContact() != null) {
            sb.append(" ").append(analyse.getNomContact());
        }
        sb.append(",\n\nVoici votre analyse Skin Diagnosia :\n");
        sb.append("Score global : ").append(score).append("/100\n\n");
        sb.append("Conseils :\n").append(resultat.getConseils()).append("\n\n");
        if (resultat.getProduitsRecommandes() != null && !resultat.getProduitsRecommandes().isEmpty()) {
            sb.append("Produits recommandés :\n");
            resultat.getProduitsRecommandes().forEach(p ->
                    sb.append("- ").append(p.getNomProduit()).append(" (").append(p.getNomMarque()).append(")\n"));
        }
        sb.append("\n— L'équipe Skin Diagnosia");
        return sb.toString();
    }
}
