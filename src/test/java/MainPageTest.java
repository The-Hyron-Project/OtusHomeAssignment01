import java.util.ArrayList;
import java.util.Comparator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;
import org.pages.AuthorizationPage;
import org.pages.ProfilePage;
import org.pages.RegistrationPage;
import org.pages.UsersPage;
import org.pages.WishlistPage;
import org.prepare.Gift;
import org.prepare.GiftList;
import org.prepare.User;
import org.springconfiguration.TestConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.supplementarycalculations.SupplementaryCalculations;

import io.qameta.allure.Allure;


/** Набор сквозных UI-тестов для проверки работы со списками желаний и пользователями. */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = TestConfiguration.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class MainPageTest {

  ProfilePage mineProfilePage;
  UsersPage usersPage;
  WishlistPage wishlistPage;
  ProfilePage usersProfilePage;

  @Autowired
  private RegistrationPage registrationPage;

  @Autowired
  private AuthorizationPage authorizationPage;

  @Autowired
  private User user;

  /** Проверяет выбор самого дорогого и самого дешёвого подарка в списке желаний. */
  @DisplayName("Проверяет выбор самого дорогого и самого дешёвого подарка в списке желаний.")
  @Test
  public void assignment01SelectMostExpensiveAndCheapestPresentsTest() {
    // Подготовка данных для теста
    // (т.к. данные подготавливаются через UI,
    // код подготовки находится в тестовом методе)

    Allure.step("Выполняем предусловия", () -> {
      registrationPage.open();
      registrationPage.prepareUser(user);
      authorizationPage.open();
      mineProfilePage = authorizationPage.authorize(user);
      mineProfilePage.waitForPageToLoad();
      mineProfilePage.checkIfAuthorizationSuccessful();
      mineProfilePage.checkIfThereAreNoGiftLists();
      mineProfilePage.createGiftList();
      mineProfilePage.checkIfThereIsOnlyOneGiftList();
      wishlistPage = mineProfilePage.openFirstGiftList();
      wishlistPage.fillGiftList(GiftList.giftList);
      mineProfilePage.open();
      mineProfilePage.checkIfThereIsOnlyOneGiftList();
      mineProfilePage.logOut();
      wishlistPage = null;
      mineProfilePage = null;
      registrationPage = null;
    });

    // Начало теста
    Allure.step("Авторизовываемся", () -> {
      authorizationPage.open();
      mineProfilePage = authorizationPage.authorize(user);
      mineProfilePage.waitForPageToLoad();
      mineProfilePage.checkIfAuthorizationSuccessful();
    });

    Allure.step("Проверяем, что есть только один список подарков", () -> {
      mineProfilePage.checkIfThereIsOnlyOneGiftList();
    });
    Allure.step("Находим самые дорогой и дешёвый подарки", () -> {
      wishlistPage = mineProfilePage.openFirstGiftList();
      ArrayList<Gift> giftListActual = wishlistPage.collectGiftListPositions();
      Gift theMostExpensiveGiftExpected =
          GiftList.giftList.stream()
              .max(Comparator.comparingInt(g -> Integer.parseInt(g.getPrice())))
              .get();
      Gift theMostExpensiveGiftActual =
          SupplementaryCalculations.findSuitableValue(
              theMostExpensiveGiftExpected, giftListActual);
      wishlistPage.checkIfTwoGiftsAreEqual(
          theMostExpensiveGiftActual, theMostExpensiveGiftExpected);
      Gift theCheapestGiftExpected =
          GiftList.giftList.stream()
              .min(Comparator.comparingInt(g -> Integer.parseInt(g.getPrice())))
              .get();
      Gift theCheapestGiftActual =
          SupplementaryCalculations.findSuitableValue(theCheapestGiftExpected, giftListActual);
      wishlistPage.checkIfTwoGiftsAreEqual(theCheapestGiftActual, theCheapestGiftExpected);
    });

    Allure.step("Выполняем постусловия", () -> {
      mineProfilePage.open();
      mineProfilePage.deleteGiftList();
    });

  }

  /** Проверяет переход на страницу со списком всех пользователей и ожидание её загрузки. */
  @DisplayName("Проверяет переход на страницу со списком всех пользователей и ожидание её загрузки.")
  @Test
  public void assignment02ObviousExpectationsTest() {
    // Подготовка данных для теста
    // (т.к. данные подготавливаются через UI,
    // код подготовки находится в тестовом методе)
    Allure.step("Выполняем предусловия", () -> {
      registrationPage.open();
      registrationPage.prepareUser(user);
    });

    // Начало теста
    Allure.step("Авторизовываемся", () -> {
      authorizationPage.open();
      mineProfilePage = authorizationPage.authorize(user);
      mineProfilePage.waitForPageToLoad();
      mineProfilePage.checkIfAuthorizationSuccessful();
    });

    Allure.step("Открываем список пользователей", () -> {
      usersPage = mineProfilePage.goToUsersPage();
      usersPage.waitForUserListToLoad();
    });
  }

  /**
   * Проверяет поиск карточки другого пользователя, её подсветку и просмотр его списка желаний.
   *
   * @param user2 второй тестовый пользователь, владелец списка желаний
   * @param user3 третий тестовый пользователь, выполняющий поиск
   * @param decoratedDriver декорированный экземпляр WebDriver с подсветкой элементов
   */
  @Test
  @DisplayName("Проверяет поиск карточки другого пользователя, её подсветку и просмотр его списка желаний.")
  public void assignment03UserSearchAndTheirCardHighlight(
      @Autowired User user2,
      @Autowired User user3,
      @Qualifier("decoratedDriver") WebDriver decoratedDriver) {
    // Подготовка данных для теста
    // (т.к. данные подготавливаются через UI,
    // код подготовки находится в тестовом методе)
    Allure.step("Выполняем предусловия", () -> {
      registrationPage.open();
      registrationPage.prepareUser(user);
      registrationPage.open();
      registrationPage.prepareUser(user2);
      authorizationPage.open();
      mineProfilePage = authorizationPage.authorize(user2);
      mineProfilePage.waitForPageToLoad();
      mineProfilePage.checkIfAuthorizationSuccessful();
      mineProfilePage.checkIfThereAreNoGiftLists();
      mineProfilePage.createGiftList();
      mineProfilePage.checkIfThereIsOnlyOneGiftList();
      wishlistPage = mineProfilePage.openFirstGiftList();
      wishlistPage.fillGiftList(GiftList.giftList);
      mineProfilePage.open();
      mineProfilePage.checkIfThereIsOnlyOneGiftList();
      mineProfilePage.logOut();
      wishlistPage = null;
      mineProfilePage = null;
      registrationPage.open();
      registrationPage.prepareUser(user3);
    });

    // Начало теста
    Allure.step("Авторизовываемся", () -> {
      authorizationPage.open();
      mineProfilePage = authorizationPage.authorize(user3);
      mineProfilePage.waitForPageToLoad();
      mineProfilePage.checkIfAuthorizationSuccessful();
      mineProfilePage.checkIfThereAreNoGiftLists();
    });

    Allure.step("Находим в списке пользователей второго из ранее созданных пользователей", () -> {
      usersPage = mineProfilePage.goToUsersPage();
      usersPage.waitForUserListToLoad();
      usersPage.scrollDownToUserCard(user2);
      usersPage.highlightUserCard(user2, decoratedDriver);
    });

    Allure.step("Проверяем, что у второго пользователя есть ожидаемый список желаний", () -> {
      usersProfilePage = usersPage.openUserWishList(user2);
      usersProfilePage.checkIfThereIsOnlyOneGiftList();
      usersProfilePage.checkIfCurrentPageIsPageWithUsersWishlists();
      usersProfilePage.checkIfWishlistHasExpectedName();
      usersProfilePage.checkIfWishlistHasExpectedDescription();
    });

    Allure.step("Разлогиниваемся", () -> {
      usersProfilePage.logOut();
    });

    // Постусловие (очистка).
    Allure.step("Выполняем постусловия", () -> {
      authorizationPage.open();
      mineProfilePage = authorizationPage.authorize(user2);
      mineProfilePage.waitForPageToLoad();
      mineProfilePage.checkIfAuthorizationSuccessful();
      mineProfilePage.deleteGiftList();
    });
  }
}
