package com.coursework.miwrp.controllers;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.coursework.miwrp.DTO.IndustrialSite;
import com.coursework.miwrp.Services.IndustrialSiteService;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class IndustrialSiteController {

    private final IndustrialSiteService siteService;

    @GetMapping("/api/industrial-sites")
    public List<IndustrialSite> getIndustrialSites() {
        // обмежуємо до 50, якщо раптом у файлі більше
        return siteService.getAllSites()
                .stream()
                .limit(50)
                .toList();
    }

}
