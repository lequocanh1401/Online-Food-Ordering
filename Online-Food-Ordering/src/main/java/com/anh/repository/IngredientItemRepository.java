package com.anh.repository;

import com.anh.model.IngredientsItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IngredientItemRepository extends JpaRepository<IngredientsItem, Long> {
    List<IngredientsItem> findByRestaurantId(Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE IngredientsItem i SET " +
           "i.inStock = CASE WHEN (i.quantity - :qty) > 0.0 THEN true ELSE false END, " +
           "i.quantity = i.quantity - :qty " +
           "WHERE i.id = :id AND i.quantity >= :qty")
    int atomicDepleteStock(@Param("id") Long id, @Param("qty") double qty);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE IngredientsItem i SET i.quantity = i.quantity + :qty, i.inStock = true WHERE i.id = :id")
    int atomicRestoreStock(@Param("id") Long id, @Param("qty") double qty);
}
