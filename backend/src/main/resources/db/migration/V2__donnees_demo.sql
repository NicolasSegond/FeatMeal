INSERT INTO users (email) VALUES ('demo@fitmeal.local');

-- Valeurs nutritionnelles usuelles (arrondies) pour 100 g.
INSERT INTO ingredient
    (nom, calories_100g, proteines_100g, glucides_100g, lipides_100g, rayon, unite_mesure, poids_unitaire_g, conditionnement, source)
VALUES
    ('Blanc de poulet',      165, 31.0,  0.0,  3.6, 'VIANDES_POISSONS', 'GRAMME',     NULL,  500, 'MANUEL'),
    ('Bœuf haché 5 %',       130, 21.0,  0.0,  5.0, 'VIANDES_POISSONS', 'GRAMME',     NULL,  250, 'MANUEL'),
    ('Pavé de saumon',       208, 20.0,  0.0, 13.0, 'VIANDES_POISSONS', 'GRAMME',     NULL,  250, 'MANUEL'),
    ('Œuf',                  143, 12.6,  0.7,  9.5, 'FRAIS',            'PIECE',        55,    6, 'MANUEL'),
    ('Lait demi-écrémé',      46,  3.3,  4.8,  1.6, 'FRAIS',            'MILLILITRE', NULL, 1000, 'MANUEL'),
    ('Yaourt nature',         61,  3.5,  4.7,  3.3, 'FRAIS',            'PIECE',       125,    4, 'MANUEL'),
    ('Fromage blanc 0 %',     46,  7.5,  4.0,  0.1, 'FRAIS',            'GRAMME',     NULL,  500, 'MANUEL'),
    ('Emmental râpé',        380, 28.0,  0.5, 29.5, 'FRAIS',            'GRAMME',     NULL,  200, 'MANUEL'),
    ('Riz blanc cru',        360,  7.0, 79.0,  0.7, 'EPICERIE',         'GRAMME',     NULL, 1000, 'MANUEL'),
    ('Pâtes crues',          355, 12.5, 71.0,  1.5, 'EPICERIE',         'GRAMME',     NULL,  500, 'MANUEL'),
    ('Lentilles vertes',     340, 25.0, 50.0,  1.5, 'EPICERIE',         'GRAMME',     NULL,  500, 'MANUEL'),
    ('Flocons d''avoine',    370, 13.0, 59.0,  7.0, 'EPICERIE',         'GRAMME',     NULL,  500, 'MANUEL'),
    ('Huile d''olive',       900,  0.0,  0.0,100.0, 'EPICERIE',         'GRAMME',     NULL,  920, 'MANUEL'),
    ('Tomates concassées',    24,  1.2,  3.8,  0.2, 'EPICERIE',         'GRAMME',     NULL,  400, 'MANUEL'),
    ('Tomate',                18,  0.9,  3.0,  0.2, 'FRUITS_LEGUMES',   'PIECE',       120, NULL, 'MANUEL'),
    ('Oignon',                40,  1.1,  7.6,  0.1, 'FRUITS_LEGUMES',   'PIECE',       100, NULL, 'MANUEL'),
    ('Carotte',               38,  0.8,  7.2,  0.2, 'FRUITS_LEGUMES',   'GRAMME',     NULL, 1000, 'MANUEL'),
    ('Pomme de terre',        80,  2.0, 17.0,  0.1, 'FRUITS_LEGUMES',   'GRAMME',     NULL, 2500, 'MANUEL'),
    ('Banane',                90,  1.1, 20.5,  0.3, 'FRUITS_LEGUMES',   'PIECE',       120, NULL, 'MANUEL'),
    ('Brocoli surgelé',       31,  2.9,  2.8,  0.4, 'SURGELES',         'GRAMME',     NULL, 1000, 'MANUEL');
