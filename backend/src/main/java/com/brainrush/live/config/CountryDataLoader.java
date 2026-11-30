package com.brainrush.live.config;

import com.brainrush.live.entity.Country;
import com.brainrush.live.repository.CountryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.*;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Component
public class CountryDataLoader {
    private static final Logger log=LoggerFactory.getLogger(CountryDataLoader.class);
    private final CountryRepository repository;private final ObjectMapper json;
    public CountryDataLoader(CountryRepository repository,ObjectMapper json){this.repository=repository;this.json=json;}
    @EventListener(ApplicationReadyEvent.class) @Transactional
    public void load(){
        if(repository.count()>0)return;
        var resource=new ClassPathResource("data/countries-195.json");if(!resource.exists()){log.warn("Country seed dataset is missing");return;}
        try(var input=resource.getInputStream()){
            for(var row:json.readValue(input,CountrySeed[].class))repository.save(new Country(row.iso2,row.iso3,row.nameEn,row.nameIt,json.writeValueAsString(row.alternatives),row.continent,row.capital,row.difficulty,
                    "/assets/flags/"+row.iso2.toLowerCase()+".svg","mledoze/countries","https://github.com/mledoze/countries","https://github.com/lipis/flag-icons","MIT",Instant.parse(row.verifiedAt)));
            log.info("Loaded {} sovereign-state records",repository.count());
        }catch(Exception ex){throw new IllegalStateException("Cannot load country seed data",ex);}
    }
    public static final class CountrySeed {public String iso2,iso3,nameEn,nameIt,continent,capital,difficulty,verifiedAt;public String[] alternatives;}
}
