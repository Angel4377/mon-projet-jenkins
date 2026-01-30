package com.example.xmlsearch.controller;

import com.example.xmlsearch.service.SearchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class SearchController {

    private static final Logger logger = LoggerFactory.getLogger(SearchController.class);

    @Autowired
    private SearchService searchService;

    @GetMapping("/")
    public String showForm() {
        return "search-form";
    }

    @GetMapping("/rechercher")
    public String search(@RequestParam(required = false) String motcle,
                         @RequestParam(required = false) String auteur,
                         @RequestParam(required = false) String date,
                         Model model) {
        try {
            logger.info("Recherche demandée - motcle: {}, auteur: {}, date: {}", motcle, auteur, date);
            List<Map<String, String>> articles = searchService.search(motcle, auteur, date);
            model.addAttribute("articles", articles);
            logger.info("Recherche terminée avec succès");
        } catch (Exception e) {
            logger.error("Erreur lors de la recherche", e);
            model.addAttribute("error", "Une erreur s'est produite lors de la recherche: " + e.getMessage());
            model.addAttribute("articles", new ArrayList<>());
        }
        return "results";
    }
}