package com.fss.sallesport;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.Set;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.w3c.dom.Document;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

public class Validation {
    
    /**
     * Valide un fichier XML contre un schéma XSD
     */
    public static boolean validerXMLavecXSD(String xsdPath, String xmlPath) {
        System.out.println("\n🔍 VALIDATION XSD");
        System.out.println("   XML: " + new File(xmlPath).getName());
        System.out.println("   XSD: " + new File(xsdPath).getName());
        
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = factory.newSchema(new File(xsdPath));
            Validator validator = schema.newValidator();
            
            validator.setErrorHandler(new ErrorHandler() {
                @Override
                public void warning(SAXParseException e) throws SAXException {
                    System.out.println("   ⚠️  Avertissement Ligne " + e.getLineNumber() + ": " + e.getMessage());
                }
                
                @Override
                public void error(SAXParseException e) throws SAXException {
                    System.out.println("   ❌ Erreur Ligne " + e.getLineNumber() + ": " + e.getMessage());
                    throw e;
                }
                
                @Override
                public void fatalError(SAXParseException e) throws SAXException {
                    System.out.println("   💥 Erreur Fatale Ligne " + e.getLineNumber() + ": " + e.getMessage());
                    throw e;
                }
            });
            
            validator.validate(new StreamSource(new File(xmlPath)));
            System.out.println("   ✅ Validation XSD réussie");
            return true;
            
        } catch (Exception e) {
            System.out.println("   ❌ Échec validation XSD: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Vérifie que le XML est syntaxiquement correct
     */
    public static boolean validerSyntaxeXML(String xmlPath) {
        System.out.println("\n🔍 VALIDATION SYNTAXIQUE");
        
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(new File(xmlPath));
            String racine = doc.getDocumentElement().getNodeName();
            
            System.out.println("   ✅ XML bien formé");
            System.out.println("   ✅ Élément racine: " + racine);
            return true;
            
        } catch (Exception e) {
            System.out.println("   ❌ XML mal formé: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Valide les règles métier spécifiques
     */
    public static boolean validerReglesMetier(String xmlPath) {
        System.out.println("\n🔍 VALIDATION RÈGLES MÉTIER");
        
        try {
            Document doc = chargerDocument(xmlPath);
            XPath xpath = XPathFactory.newInstance().newXPath();
            boolean valide = true;
            
            if (!verifierIDsUniques(doc, xpath)) valide = false;
            if (!verifierEmails(doc, xpath)) valide = false;
            if (!verifierPrixAbonnements(doc, xpath)) valide = false;
            if (!verifierDates(doc, xpath)) valide = false;
            
            if (valide) System.out.println("   ✅ Toutes les règles métier sont respectées");
            return valide;
            
        } catch (Exception e) {
            System.out.println("   ❌ Erreur validation métier: " + e.getMessage());
            return false;
        }
    }
    
    private static boolean verifierIDsUniques(Document doc, XPath xpath) throws Exception {
        NodeList clients = (NodeList) xpath.evaluate("//Client/@id", doc, XPathConstants.NODESET);
        NodeList entraineurs = (NodeList) xpath.evaluate("//Entraineur/@id", doc, XPathConstants.NODESET);
        
        Set<String> ids = new HashSet<>();
        boolean valide = true;
        
        for (int i = 0; i < clients.getLength(); i++) {
            String id = clients.item(i).getNodeValue();
            if (!ids.add(id)) {
                System.out.println("   ❌ ID client dupliqué: " + id);
                valide = false;
            }
        }
        
        for (int i = 0; i < entraineurs.getLength(); i++) {
            String id = entraineurs.item(i).getNodeValue();
            if (!ids.add(id)) {
                System.out.println("   ❌ ID entraineur dupliqué: " + id);
                valide = false;
            }
        }
        
        if (valide) System.out.println("   ✅ IDs uniques (" + ids.size() + " éléments)");
        return valide;
    }
    
    private static boolean verifierEmails(Document doc, XPath xpath) throws Exception {
        NodeList emails = (NodeList) xpath.evaluate("//Email", doc, XPathConstants.NODESET);
        boolean valide = true;
        int emailsValides = 0;
        
        for (int i = 0; i < emails.getLength(); i++) {
            String email = emails.item(i).getTextContent();
            if (!email.isEmpty() && !email.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$")) {
                System.out.println("   ❌ Email invalide: " + email);
                valide = false;
            } else if (!email.isEmpty()) {
                emailsValides++;
            }
        }
        
        if (valide) System.out.println("   ✅ " + emailsValides + " email(s) valide(s)");
        return valide;
    }
    
    private static boolean verifierPrixAbonnements(Document doc, XPath xpath) throws Exception {
        NodeList abonnements = (NodeList) xpath.evaluate("//Abonnement", doc, XPathConstants.NODESET);
        boolean valide = true;
        
        for (int i = 0; i < abonnements.getLength(); i++) {
            String type = xpath.evaluate("@type", abonnements.item(i));
            double prix = Double.parseDouble(xpath.evaluate("@prix", abonnements.item(i)));
            
            if (prix <= 0) {
                System.out.println("   ❌ Prix invalide: " + prix + "€");
                valide = false;
            }
            if ("Annuel".equals(type) && prix < 200) {
                System.out.println("   ⚠️  Prix bas pour annuel: " + prix + "€");
            }
        }
        
        if (valide) System.out.println("   ✅ Prix des abonnements cohérents");
        return valide;
    }
    
    private static boolean verifierDates(Document doc, XPath xpath) throws Exception {
        NodeList dates = (NodeList) xpath.evaluate("//DateInscription", doc, XPathConstants.NODESET);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        sdf.setLenient(false);
        boolean valide = true;
        int datesValides = 0;
        
        for (int i = 0; i < dates.getLength(); i++) {
            String dateStr = dates.item(i).getTextContent();
            if (!dateStr.isEmpty()) {
                try {
                    sdf.parse(dateStr);
                    datesValides++;
                } catch (ParseException e) {
                    System.out.println("   ❌ Date invalide: " + dateStr);
                    valide = false;
                }
            }
        }
        
        if (valide) System.out.println("   ✅ " + datesValides + " date(s) valide(s)");
        return valide;
    }
    
    private static Document chargerDocument(String xmlPath) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(false);
        DocumentBuilder db = dbf.newDocumentBuilder();
        return db.parse(new File(xmlPath));
    }
    
    /**
     * Méthode principale de validation
     */
    public static boolean executerValidationComplete(String xmlPath, String xsdPath) {
        System.out.println("🎯 DÉMARRAGE VALIDATION COMPLÈTE");
        System.out.println("=".repeat(50));
        
        boolean syntaxeOK = validerSyntaxeXML(xmlPath);
        boolean xsdOK = validerXMLavecXSD(xsdPath, xmlPath);
        boolean metierOK = validerReglesMetier(xmlPath);
        
        boolean globalOK = syntaxeOK && xsdOK && metierOK;
        
        System.out.println("\n" + "=".repeat(50));
        System.out.println("📊 SYNTHÈSE VALIDATION:");
        System.out.println("   ✅ Syntaxe XML: " + (syntaxeOK ? "OK" : "ÉCHEC"));
        System.out.println("   ✅ Schéma XSD: " + (xsdOK ? "OK" : "ÉCHEC"));
        System.out.println("   ✅ Règles métier: " + (metierOK ? "OK" : "ÉCHEC"));
        System.out.println("   🎯 RÉSULTAT: " + (globalOK ? "VALIDATION RÉUSSIE ✅" : "VALIDATION ÉCHOUÉE ❌"));
        System.out.println("=".repeat(50));
        
        return globalOK;
    }
}