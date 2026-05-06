package com.quasient.pal.examples;

import java.util.Locale;

public class Polyglot {
  private Locale locale;

  public Locale getLocale() {
    return locale;
  }

  public void setLocale(Locale locale) {
    this.locale = locale;
  }

  public void setLocale(String languageCode) {
    this.locale = new Locale(languageCode);
  }
}
