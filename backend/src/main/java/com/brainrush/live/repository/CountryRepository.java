package com.brainrush.live.repository;
import com.brainrush.live.entity.Country;import org.springframework.data.jpa.repository.JpaRepository;import java.util.*;
public interface CountryRepository extends JpaRepository<Country,Long>{List<Country> findByActiveTrue();Optional<Country> findByIso2(String iso2);long countByActiveTrue();}
