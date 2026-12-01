package org.factory.settings;

import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.AbstractDriverOptions;

/** Настройки запуска для браузера Google Chrome. */
public class BrowserChromeOptions implements IBrowserSettings {

  @Override
  public AbstractDriverOptions settings() {
    ChromeOptions options = new ChromeOptions();
    options.addArguments("--window-size=1366,768");
    options.addArguments("--headless=new");
    options.addArguments("--no-sandbox");
    options.addArguments("--disable-dev-shm-usage");
    options.addArguments("--disable-gpu");
    return options;
  }
}
