-- Code de l'aliment dans la table Ciqual : l'import ne crée pas de doublon quand il est relancé (US-02.4)
ALTER TABLE ingredient ADD COLUMN code_ciqual INTEGER UNIQUE;

COMMENT ON COLUMN ingredient.code_ciqual IS 'Code alim_code de la table Ciqual (ANSES), pour les ingrédients de source CIQUAL';
