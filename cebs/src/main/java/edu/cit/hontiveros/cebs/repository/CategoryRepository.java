package edu.cit.hontiveros.cebs.repository;

import edu.cit.hontiveros.cebs.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByName(String name);
}
