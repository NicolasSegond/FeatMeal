"""Génère backend/src/main/resources/ciqual/ciqual.csv depuis les fichiers XML de la table Ciqual (ANSES).

Usage : python3 generer_csv_ciqual.py <dossier des XML extraits> <fichier CSV de sortie>

Source : Anses. 2020. Table de composition nutritionnelle des aliments Ciqual (CC-BY 4.0),
https://zenodo.org/records/4770600 (archive XML_2020_07_07.zip).

Les teneurs sont recopiées telles quelles (« 18,3 », « traces », « < 0,5 », « - ») : leur interprétation est faite
par l'application (CiqualClient), où elle est testée.
"""

import glob
import os
import re
import sys

CONSTITUANTS = {"328": "energie_kcal_100g", "25000": "proteines_100g", "31000": "glucides_100g", "40000": "lipides_100g"}


def lire(dossier, prefixe):
    (chemin,) = glob.glob(os.path.join(dossier, prefixe + "_[0-9]*.xml"))
    with open(chemin, encoding="windows-1252") as fichier:
        return fichier.read()


def champ(bloc, nom):
    trouve = re.search(r"<" + nom + r">\s*(.*?)\s*</" + nom + ">", bloc, re.S)
    return trouve.group(1) if trouve else ""


def main(dossier, sortie):
    teneurs = {}
    for bloc in re.findall(r"<COMPO>(.*?)</COMPO>", lire(dossier, "compo"), re.S):
        code = champ(bloc, "const_code")
        if code in CONSTITUANTS:
            teneurs.setdefault(champ(bloc, "alim_code"), {})[CONSTITUANTS[code]] = champ(bloc, "teneur")

    colonnes = ["alim_code", "alim_nom_fr", "alim_grp_code", "alim_ssgrp_code", *CONSTITUANTS.values()]
    lignes = [colonnes]
    for bloc in re.findall(r"<ALIM>(.*?)</ALIM>", lire(dossier, "alim"), re.S):
        code = champ(bloc, "alim_code")
        valeurs = teneurs.get(code, {})
        lignes.append([
            code,
            champ(bloc, "alim_nom_fr"),
            champ(bloc, "alim_grp_code"),
            champ(bloc, "alim_ssgrp_code"),
            *(valeurs.get(colonne, "-") for colonne in CONSTITUANTS.values()),
        ])
    # CSV sans guillemets d'échappement, pour une lecture triviale : aucun champ ne doit contenir le séparateur.
    for ligne in lignes:
        if any(";" in valeur or "\n" in valeur for valeur in ligne):
            raise ValueError("Champ contenant « ; » ou un saut de ligne : " + str(ligne))
    with open(sortie, "w", encoding="utf-8") as fichier:
        fichier.writelines(";".join(ligne) + "\n" for ligne in lignes)


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
