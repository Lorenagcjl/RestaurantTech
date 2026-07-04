package com.uti.svcmenu.repository;

import com.uti.svcmenu.model.Category;
import com.uti.svcmenu.model.Dish;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DishRepository extends JpaRepository<Dish, Long> {

    boolean existsByName(String name);

    List<Dish> findByCategory(Category category);

    List<Dish> findByAvailableTrue();

    @Query("""
            SELECT COUNT(d) > 0
            FROM Dish d
            WHERE LOWER(d.name)=LOWER(:name)
            AND d.id<>:id
            """)
    boolean existsByNameAndIdNot(@Param("name") String name,
                                 @Param("id") Long id);

}
