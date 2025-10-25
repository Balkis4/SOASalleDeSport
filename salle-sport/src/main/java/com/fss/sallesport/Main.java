package com.fss.sallesport;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        String base = "src/main/resources/";
        String xmlPath = base + "salle-sport.xml";
        String xsdPath = base + "salle-sport.xsd";
        
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("🏋️‍♂️ SYSTÈME DE GESTION SALLE DE SPORT");
        System.out.println("=".repeat(50));
        
        while (true) {
            System.out.println("\n📋 MENU PRINCIPAL:");
            System.out.println("1. ✅ Valider le fichier XML");
            System.out.println("2. 🔍 Analyser les données");
            System.out.println("3. 📊 Validation + Analyse complète");
            System.out.println("4. 🚪 Quitter");
            System.out.print("👉 Votre choix: ");
            
            int choix = scanner.nextInt();
            
            switch (choix) {
                case 1:
                    Validation.executerValidationComplete(xmlPath, xsdPath);
                    break;
                case 2:
                    Interrogation.executerInterrogationsComplete(xmlPath);
                    break;
                case 3:
                    if (Validation.executerValidationComplete(xmlPath, xsdPath)) {
                        System.out.println("\n" + "🎯 PASSAGE À L'ANALYSE DES DONNÉES");
                        Interrogation.executerInterrogationsComplete(xmlPath);
                    } else {
                        System.out.println("❌ Impossible d'analyser - validation échouée");
                    }
                    break;
                case 4:
                    System.out.println("👋 Au revoir !");
                    scanner.close();
                    return;
                default:
                    System.out.println("❌ Option invalide !");
            }
        }
    }
}