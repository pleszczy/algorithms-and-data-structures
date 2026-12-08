package com.language;

public class ArraysReminder {
  Integer[] tab = new Integer[16];

  int arrayAssignment(Integer value) {
    int i;
    tab[i = (tab.length - 1) & value.hashCode()] = value;
    return tab[i];
  }

  void resize() {
    var oldTab = tab;
    tab = new Integer[oldTab.length * 2];
    for (var value : oldTab) {
      if (value != null) {
        tab[(tab.length - 1) & value.hashCode()] = value;
      }
    }
  }

}
