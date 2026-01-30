package com.example.xmlsearch.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.*;
import java.io.InputStream;
import java.util.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class SearchService {
    
    private static final Logger logger = LoggerFactory.getLogger(SearchService.class);

    public List<Map<String, String>> search(String motcle, String auteur, String date) throws Exception {
        logger.info("Début de la recherche - motcle: {}, auteur: {}, date: {}", motcle, auteur, date);
        List<Map<String, String>> resultats = new ArrayList<>();

        // Charger le fichier XML depuis le dossier resources
        InputStream is = getClass().getClassLoader().getResourceAsStream("articles.xml");
        if (is == null) {
            logger.error("Le fichier articles.xml est introuvable dans resources/");
            throw new RuntimeException("Le fichier articles.xml est introuvable dans resources/");
        }
        logger.info("Fichier articles.xml chargé avec succès");

        // Parser le fichier XML
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(is);

        // Préparer XPath
        XPath xpath = XPathFactory.newInstance().newXPath();

        // Construire dynamiquement la requête XPath
        String expression = "//article";
        List<String> conditions = new ArrayList<>();

        if (motcle != null && !motcle.isEmpty()) {
            // Utiliser une approche plus sûre pour éviter l'injection XPath
            conditions.add("contains(titre,'" + motcle.replace("'", "\\'") + "')");
        }
        if (auteur != null && !auteur.isEmpty()) {
            conditions.add("auteur='" + auteur.replace("'", "\\'") + "'");
        }
        if (date != null && !date.isEmpty()) {
            conditions.add("date='" + date.replace("'", "\\'") + "'");
        }

        if (!conditions.isEmpty()) {
            expression += "[" + String.join(" and ", conditions) + "]";
        }

        // Exécuter la requête XPath
        logger.info("Exécution de la requête XPath: {}", expression);
        NodeList nodes = (NodeList) xpath.evaluate(expression, doc, XPathConstants.NODESET);
        logger.info("Nombre d'articles trouvés: {}", nodes.getLength());

        // Parcourir les résultats
        for (int i = 0; i < nodes.getLength(); i++) {
            Element article = (Element) nodes.item(i);

            Map<String, String> data = new HashMap<>();
            data.put("titre", getText(article, "titre"));
            data.put("auteur", getText(article, "auteur"));
            data.put("date", getText(article, "date"));
            data.put("contenu", getText(article, "contenu"));

            resultats.add(data);
        }

        logger.info("Recherche terminée. {} articles retournés", resultats.size());
        return resultats;
    }

    private String getText(Element parent, String tagName) {
        NodeList list = parent.getElementsByTagName(tagName);
        return list.getLength() > 0 ? list.item(0).getTextContent() : "";
    }
}
