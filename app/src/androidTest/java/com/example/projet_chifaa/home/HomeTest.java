package com.example.projet_chifaa.home;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasChildCount;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withContentDescription;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertEquals;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.IdRes;
import androidx.annotation.StringRes;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.ViewInteraction;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.navigation.Destination;
import com.example.projet_chifaa.registration.ConsentStatus;
import com.example.projet_chifaa.registration.ConsentType;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;
import java.util.EnumMap;
import java.util.Map;

/** Accueil : témoignages, soutien et menu latéral. Compte fictif en mémoire, sans serveur. */
@RunWith(AndroidJUnit4.class)
public class HomeTest {

    private final Instrumentation instrumentation = InstrumentationRegistry.getInstrumentation();
    private ActivityScenario<HomeActivity> home;

    @After
    public void close() {
        DemoSession.close();
        if (home != null) {
            home.close();
        }
    }

    @Test
    public void welcomeShowsTheNickname() {
        open(true);
        onView(withId(R.id.text_greeting))
                .check(matches(withText(text(R.string.home_greeting_name, "Test"))));
    }

    @Test
    public void eachStoryOpensItsOriginalPage() {
        open(true);
        onView(withId(R.id.list_stories)).check(matches(hasChildCount(Story.values().length)));
        // Le lien est intercepté : le navigateur ne s'ouvre pas pendant le test.
        List<String> opened = new ArrayList<>();
        Instrumentation.ActivityMonitor browser = new Instrumentation.ActivityMonitor() {
            @Override
            public Instrumentation.ActivityResult onStartActivity(Intent intent) {
                if (!Intent.ACTION_VIEW.equals(intent.getAction())) {
                    return null;
                }
                opened.add(intent.getDataString());
                return new Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null);
            }
        };
        instrumentation.addMonitor(browser);
        try {
            for (Story story : Story.values()) {
                String description = text(R.string.action_read_story_description,
                        text(story.titleRes));
                onView(withContentDescription(description)).perform(reveal(), click());
                assertEquals(story.url, opened.get(opened.size() - 1));
            }
            assertEquals(Story.values().length, opened.size());
        } finally {
            instrumentation.removeMonitor(browser);
        }
    }

    @Test
    public void sideMenuOpensEveryModule() {
        open(true);
        for (Destination destination : Destination.values()) {
            if (destination.onHome) {
                openDrawer();
                inDrawer(destination).perform(click());
                checkOpened(destination);
                pressBack();
                onView(withId(R.id.scroll_home)).check(matches(isDisplayed()));
            }
        }
    }

    @Test
    public void supportButtonsOpenTheirModule() {
        open(true);
        checkButton(R.id.button_find_support, Destination.DIRECTORY);
        checkButton(R.id.button_talk_companion, Destination.COMPANION);
        checkButton(R.id.button_read_sheets, Destination.LIBRARY);
    }

    @Test
    public void healthIsHiddenFromTheSideMenuWithoutConsent() {
        open(false);
        openDrawer();
        inDrawer(Destination.LIBRARY).check(matches(isDisplayed()));
        inDrawer(Destination.HEALTH).check(doesNotExist());
    }

    @Test
    public void menuButtonOpensTheSideMenuAndBackClosesIt() {
        open(true);
        onView(withContentDescription(R.string.action_open_menu)).perform(click());
        waitForDrawer(true);
        pressBack();
        waitForDrawer(false);
        onView(withId(R.id.scroll_home)).check(matches(isDisplayed()));
    }

    private void open(boolean healthConsent) {
        Map<ConsentType, ConsentStatus> consents = new EnumMap<>(ConsentType.class);
        consents.put(ConsentType.HEALTH_DATA,
                healthConsent ? ConsentStatus.ACCEPTED : ConsentStatus.REFUSED);
        DemoSession.open(new DemoAccount("Test", consents));
        home = ActivityScenario.launch(HomeActivity.class);
    }

    /** Sans animation, pour ne pas toucher un menu encore en mouvement. */
    private void openDrawer() {
        home.onActivity(activity -> ((DrawerLayout) activity.findViewById(R.id.drawer_layout))
                .openDrawer(GravityCompat.START, false));
        waitForDrawer(true);
    }

    private void waitForDrawer(boolean open) {
        boolean[] ready = new boolean[1];
        long deadline = SystemClock.uptimeMillis() + 5_000;
        while (!ready[0] && SystemClock.uptimeMillis() < deadline) {
            home.onActivity(activity -> {
                DrawerLayout drawer = activity.findViewById(R.id.drawer_layout);
                ready[0] = open ? drawer.isDrawerOpen(GravityCompat.START)
                        : !drawer.isDrawerVisible(GravityCompat.START);
            });
            SystemClock.sleep(50);
        }
        assertEquals("menu ouvert : " + open, true, ready[0]);
    }

    private static ViewInteraction inDrawer(Destination destination) {
        return onView(allOf(withText(destination.titleRes),
                isDescendantOfA(withId(R.id.navigation_drawer))));
    }

    private void checkButton(@IdRes int button, Destination destination) {
        onView(withId(button)).perform(reveal(), click());
        checkOpened(destination);
        pressBack();
    }

    private void checkOpened(Destination destination) {
        onView(allOf(withText(destination.titleRes), isDescendantOfA(withId(R.id.toolbar))))
                .check(matches(isDisplayed()));
    }

    private String text(@StringRes int id, Object... args) {
        String[] result = new String[1];
        home.onActivity(activity -> result[0] = ((Context) activity).getString(id, args));
        return result[0];
    }

    /** Fait défiler jusqu'à la vue, dans la page et dans la rangée de témoignages. */
    private static ViewAction reveal() {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return ViewMatchers.withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE);
            }

            @Override
            public String getDescription() {
                return "faire défiler jusqu'à la vue";
            }

            @Override
            public void perform(UiController controller, View view) {
                view.requestRectangleOnScreen(
                        new Rect(0, 0, view.getWidth(), view.getHeight()), true);
                controller.loopMainThreadUntilIdle();
            }
        };
    }
}
