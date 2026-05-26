-- Champs contact & envoi rapport pour analyses (dont anonymes)

ALTER TABLE analyses_peau ALTER COLUMN utilisateur_id DROP NOT NULL;

ALTER TABLE analyses_peau ADD COLUMN IF NOT EXISTS nom_contact VARCHAR(150);
ALTER TABLE analyses_peau ADD COLUMN IF NOT EXISTS email_contact VARCHAR(255);
ALTER TABLE analyses_peau ADD COLUMN IF NOT EXISTS whatsapp_contact VARCHAR(30);
ALTER TABLE analyses_peau ADD COLUMN IF NOT EXISTS analyse_anonyme BOOLEAN DEFAULT FALSE;
ALTER TABLE analyses_peau ADD COLUMN IF NOT EXISTS envoi_email BOOLEAN DEFAULT FALSE;
ALTER TABLE analyses_peau ADD COLUMN IF NOT EXISTS envoi_whatsapp BOOLEAN DEFAULT FALSE;
ALTER TABLE analyses_peau ADD COLUMN IF NOT EXISTS rapport_envoye BOOLEAN DEFAULT FALSE;

CREATE INDEX IF NOT EXISTS idx_analyses_email_contact ON analyses_peau(email_contact);
