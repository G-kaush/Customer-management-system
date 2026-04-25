package com.example.cms.service;

import com.example.cms.entity.City;
import com.example.cms.entity.Country;
import com.example.cms.repository.CityRepository;
import com.example.cms.repository.CountryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class MasterDataService {

    private final CityRepository cityRepository;
    private final CountryRepository countryRepository;

    public MasterDataService(CityRepository cityRepository, CountryRepository countryRepository) {
        this.cityRepository = cityRepository;
        this.countryRepository = countryRepository;
    }

    @Transactional
    public Map<String, City> resolveCities(Set<String> cityNames) {
        Set<String> normalizedNames = normalizeNames(cityNames);
        if (normalizedNames.isEmpty()) {
            return Collections.emptyMap();
        }

        List<City> existing = cityRepository.findAllByNormalizedNames(normalizedNames);
        Map<String, City> cityMap = new HashMap<String, City>();
        for (City city : existing) {
            cityMap.put(normalize(city.getName()), city);
        }

        List<City> missingCities = new ArrayList<City>();
        for (String normalized : normalizedNames) {
            if (!cityMap.containsKey(normalized)) {
                City city = new City();
                city.setName(toDisplayValue(normalized));
                missingCities.add(city);
            }
        }

        if (!missingCities.isEmpty()) {
            List<City> saved = cityRepository.saveAll(missingCities);
            for (City city : saved) {
                cityMap.put(normalize(city.getName()), city);
            }
        }

        return cityMap;
    }

    @Transactional
    public Map<String, Country> resolveCountries(Set<String> countryNames) {
        Set<String> normalizedNames = normalizeNames(countryNames);
        if (normalizedNames.isEmpty()) {
            return Collections.emptyMap();
        }

        List<Country> existing = countryRepository.findAllByNormalizedNames(normalizedNames);
        Map<String, Country> countryMap = new HashMap<String, Country>();
        for (Country country : existing) {
            countryMap.put(normalize(country.getName()), country);
        }

        List<Country> missingCountries = new ArrayList<Country>();
        for (String normalized : normalizedNames) {
            if (!countryMap.containsKey(normalized)) {
                Country country = new Country();
                country.setName(toDisplayValue(normalized));
                missingCountries.add(country);
            }
        }

        if (!missingCountries.isEmpty()) {
            List<Country> saved = countryRepository.saveAll(missingCountries);
            for (Country country : saved) {
                countryMap.put(normalize(country.getName()), country);
            }
        }

        return countryMap;
    }

    public String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private Set<String> normalizeNames(Set<String> names) {
        Set<String> normalized = new HashSet<String>();
        for (String name : names) {
            String value = normalize(name);
            if (!value.isEmpty()) {
                normalized.add(value);
            }
        }
        return normalized;
    }

    private String toDisplayValue(String normalized) {
        if (normalized.isEmpty()) {
            return normalized;
        }
        return normalized.substring(0, 1).toUpperCase(Locale.ROOT) + normalized.substring(1);
    }
}
