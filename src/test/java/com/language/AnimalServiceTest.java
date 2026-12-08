package com.language;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class AnimalServiceTest {
  @Test
  void cat_service_returns_cats_through_covariant_view() {
    CatService catService = new CatService();
    Cat cat = new Cat();

    Cat returnedCat = catService.add(cat);
    List<Cat> cats = catService.getAnimals();
    AnimalSource source = catService;
    Animal returnedAnimal = source.getAnimals().get(0);

    assertThat(returnedCat).isSameAs(cat);
    assertThat(cats).containsExactly(cat);
    assertThat(returnedAnimal).isSameAs(cat);
  }

  @Test
  void animal_service_accepts_cats_and_dogs() {
    AnimalService<Animal> animalService = new AnimalService<>();
    Cat cat = new Cat();
    Dog dog = new Dog();

    animalService.add(cat);
    animalService.add(dog);

    assertThat(animalService.getAnimals()).containsExactly(cat, dog);
  }

  @Test
  void animals_view_is_unmodifiable() {
    CatService catService = new CatService();

    assertThatThrownBy(() -> catService.getAnimals().add(new Cat()))
        .isInstanceOf(UnsupportedOperationException.class);
  }
}