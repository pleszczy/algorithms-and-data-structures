package com.language;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

interface AnimalSource {
  List<? extends Animal> getAnimals();
}

public class AnimalService<T extends Animal> implements AnimalSource {
  private final List<T> animals = new ArrayList<>();

  public T add(T animal) {
    animals.add(animal);
    return animal;
  }

  @Override
  public List<T> getAnimals() {
    return Collections.unmodifiableList(animals);
  }
}

class CatService extends AnimalService<Cat> {
}
