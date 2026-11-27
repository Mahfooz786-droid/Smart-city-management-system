package com.smartcity.dao;

import com.smartcity.model.CityService;
import com.smartcity.model.Feedback;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JdbcFeedbackAndServiceRepositoryTest extends AbstractDaoTest {

    @Test
    void findAllServices_returnsAllSeededRows() {
        loadSeedData();
        JdbcServiceRepository repo = new JdbcServiceRepository(db);

        List<CityService> services = repo.findAll();
        assertThat(services).hasSize(6);
        assertThat(services).extracting(CityService::getName)
                .contains("Water Supply", "Garbage Collection", "Street Lighting");
    }

    @Test
    void saveAndFindAllFeedback() {
        loadSeedData();
        JdbcFeedbackRepository repo = new JdbcFeedbackRepository(db);
        Feedback f = new Feedback();
        f.setCitizenId(2);
        f.setRating(5);
        f.setComment("Quick turnaround on sanitation request.");

        Feedback saved = repo.save(f);
        assertThat(saved.getId()).isPositive();

        List<Feedback> all = repo.findAll();
        assertThat(all).hasSize(5);
        assertThat(all.get(0).getCitizenName()).isEqualTo("Priya Patel");
    }
}
