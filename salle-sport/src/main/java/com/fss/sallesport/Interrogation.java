package com.fss.sallesport;

import java.io.File;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.NodeList;

public class Interrogation {
    
    /**
     * Exécute toutes les interrogations sur le XML
     */
    public static void executerInterrogationsComplete(String xmlPath) {
        System.out.println("\n🔍 DÉMARRAGE INTERROGATION XML");
        System.out.println("=".repeat(50));
        
        try {
            Document doc = chargerDocument(xmlPath);
            XPath xpath = XPathFactory.newInstance().newXPath();
            
            // 1. STATISTIQUES GÉNÉRALES
            afficherStatistiquesGenerales(doc, xpath);
            
            // 2. ANALYSE DES CLIENTS
            analyserClients(doc, xpath);
            
            // 3. ANALYSE DES ABONNEMENTS
            analyserAbonnements(doc, xpath);
            
            // 4. ANALYSE DES ENTRAINEURS
            analyserEntraineurs(doc, xpath);
            
            // 5. STATISTIQUES AVANCÉES
            afficherStatistiquesAvancees(doc, xpath);
            
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'interrogation: " + e.getMessage());
        }
    }
    
    /**
     * Affiche les statistiques générales
     */
    private static void afficherStatistiquesGenerales(Document doc, XPath xpath) throws Exception {
        System.out.println("\n📊 STATISTIQUES GÉNÉRALES");
        System.out.println("-".repeat(30));
        
        Double nbClients = (Double) xpath.evaluate("count(//Client)", doc, XPathConstants.NUMBER);
        Double nbEntraineurs = (Double) xpath.evaluate("count(//Entraineur)", doc, XPathConstants.NUMBER);
        Double revenuTotal = (Double) xpath.evaluate("sum(//Abonnement/@prix)", doc, XPathConstants.NUMBER);
        
        System.out.println("👥 Clients: " + nbClients.intValue());
        System.out.println("🏋️‍♂️ Entraineurs: " + nbEntraineurs.intValue());
        System.out.printf("💰 Revenu total: %.2f€\n", revenuTotal);
    }
    
    /**
     * Analyse détaillée des clients
     */
    private static void analyserClients(Document doc, XPath xpath) throws Exception {
        System.out.println("\n👥 ANALYSE DÉTAILLÉE DES CLIENTS");
        System.out.println("-".repeat(40));
        
        NodeList clients = (NodeList) xpath.evaluate("//Client", doc, XPathConstants.NODESET);
        
        for (int i = 0; i < clients.getLength(); i++) {
            String id = xpath.evaluate("@id", clients.item(i));
            String nom = xpath.evaluate("Nom", clients.item(i));
            String prenom = xpath.evaluate("Prenom", clients.item(i));
            String tel = xpath.evaluate("Tel", clients.item(i));
            String telephone = xpath.evaluate("Telephone", clients.item(i));
            String email = xpath.evaluate("Email", clients.item(i));
            String date = xpath.evaluate("DateInscription", clients.item(i));
            String typeAbonnement = xpath.evaluate("Abonnement/@type", clients.item(i));
            String prixAbonnement = xpath.evaluate("Abonnement/@prix", clients.item(i));
            
            System.out.println("\n🆔 " + id + " - " + nom + " " + prenom);
            System.out.println("   📞 Contact: " + (!tel.isEmpty() ? tel : telephone));
            if (!email.isEmpty()) System.out.println("   📧 Email: " + email);
            if (!date.isEmpty()) System.out.println("   📅 Inscrit le: " + date);
            System.out.println("   💰 " + typeAbonnement + ": " + prixAbonnement + "€");
        }
    }
    
    /**
     * Analyse des abonnements
     */
    private static void analyserAbonnements(Document doc, XPath xpath) throws Exception {
        System.out.println("\n💰 ANALYSE DES ABONNEMENTS");
        System.out.println("-".repeat(30));
        
        // Abonnements annuels
        NodeList annuels = (NodeList) xpath.evaluate("//Client[Abonnement/@type='Annuel']", doc, XPathConstants.NODESET);
        Double revenuAnnuels = (Double) xpath.evaluate("sum(//Client[Abonnement/@type='Annuel']/Abonnement/@prix)", doc, XPathConstants.NUMBER);
        
        // Abonnements mensuels
        NodeList mensuels = (NodeList) xpath.evaluate("//Client[Abonnement/@type='Mensuel']", doc, XPathConstants.NODESET);
        Double revenuMensuels = (Double) xpath.evaluate("sum(//Client[Abonnement/@type='Mensuel']/Abonnement/@prix)", doc, XPathConstants.NUMBER);
        
        System.out.println("📅 Abonnements Annuels: " + annuels.getLength() + " client(s)");
        System.out.printf("   💰 Revenu: %.2f€\n", revenuAnnuels);
        
        System.out.println("📆 Abonnements Mensuels: " + mensuels.getLength() + " client(s)");
        System.out.printf("   💰 Revenu: %.2f€\n", revenuMensuels);
        
        // Clients avec abonnement annuel
        if (annuels.getLength() > 0) {
            System.out.println("\n🏆 Clients avec abonnement annuel:");
            for (int i = 0; i < annuels.getLength(); i++) {
                String nom = xpath.evaluate("Nom", annuels.item(i));
                String prenom = xpath.evaluate("Prenom", annuels.item(i));
                String prix = xpath.evaluate("Abonnement/@prix", annuels.item(i));
                System.out.println("   👤 " + nom + " " + prenom + " (" + prix + "€)");
            }
        }
    }
    
    /**
     * Analyse des entraineurs
     */
    private static void analyserEntraineurs(Document doc, XPath xpath) throws Exception {
        System.out.println("\n🏋️‍♂️ LISTE DES ENTRAINEURS");
        System.out.println("-".repeat(30));
        
        NodeList entraineurs = (NodeList) xpath.evaluate("//Entraineur", doc, XPathConstants.NODESET);
        
        for (int i = 0; i < entraineurs.getLength(); i++) {
            String id = xpath.evaluate("@id", entraineurs.item(i));
            String nom = xpath.evaluate("Nom", entraineurs.item(i));
            String prenom = xpath.evaluate("Prenom", entraineurs.item(i));
            String specialite = xpath.evaluate("Specialite", entraineurs.item(i));
            
            System.out.println("🆔 " + id + " - " + prenom + " " + nom);
            System.out.println("   🎯 Spécialité: " + specialite);
        }
    }
    
    /**
     * Affiche les statistiques avancées
     */
    private static void afficherStatistiquesAvancees(Document doc, XPath xpath) throws Exception {
        System.out.println("\n📈 STATISTIQUES AVANCÉES");
        System.out.println("-".repeat(30));
        
        Double nbClients = (Double) xpath.evaluate("count(//Client)", doc, XPathConstants.NUMBER);
        Double nbAnnuels = (Double) xpath.evaluate("count(//Client[Abonnement/@type='Annuel'])", doc, XPathConstants.NUMBER);
        Double nbMensuels = (Double) xpath.evaluate("count(//Client[Abonnement/@type='Mensuel'])", doc, XPathConstants.NUMBER);
        Double revenuTotal = (Double) xpath.evaluate("sum(//Abonnement/@prix)", doc, XPathConstants.NUMBER);
        
        if (nbClients > 0) {
            double tauxAnnuel = (nbAnnuels / nbClients) * 100;
            double tauxMensuel = (nbMensuels / nbClients) * 100;
            double revenuMoyen = revenuTotal / nbClients;
            
            System.out.printf("📊 Répartition abonnements:\n");
            System.out.printf("   🟢 Annuels: %.1f%%\n", tauxAnnuel);
            System.out.printf("   🔵 Mensuels: %.1f%%\n", tauxMensuel);
            System.out.printf("💰 Revenu moyen par client: %.2f€\n", revenuMoyen);
        }
        
        // Clients avec email
        Double nbAvecEmail = (Double) xpath.evaluate("count(//Client[Email != ''])", doc, XPathConstants.NUMBER);
        System.out.printf("📧 Clients avec email: %.0f/%.0f\n", nbAvecEmail, nbClients);
    }
    
    private static Document chargerDocument(String xmlPath) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(false);
        DocumentBuilder db = dbf.newDocumentBuilder();
        return db.parse(new File(xmlPath));
    }
}