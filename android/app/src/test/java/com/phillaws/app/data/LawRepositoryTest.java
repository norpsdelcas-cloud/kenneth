package com.phillaws.app.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.phillaws.app.model.Category;
import com.phillaws.app.model.Law;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class LawRepositoryTest extends DatabaseTestCase {

    private LawRepository laws;

    @Before
    public void setUp() {
        laws = new LawRepository(context);
    }

    @Test
    public void seededCategoriesAreReturnedInDisplayOrder() {
        List<Category> categories = laws.getCategories();

        assertEquals(5, countRows("categories"));
        assertEquals(5, categories.size());
        assertEquals("Criminal Laws", categories.get(0).name);
        assertEquals("Human Rights", categories.get(1).name);
        assertEquals("Labor Laws", categories.get(2).name);
        assertEquals("Environmental Laws", categories.get(3).name);
        assertEquals("Education Laws", categories.get(4).name);
        assertEquals("⚖️", categories.get(0).icon);
        assertEquals("Crimes and penalties", categories.get(0).description);
    }

    @Test
    public void lawsAreFilteredByCategory() {
        List<String> humanRights = numbersIn(laws.getLawsByCategory(categoryId("Human Rights")));

        assertEquals(2, humanRights.size());
        assertTrue(humanRights.contains("RA 7438"));
        assertTrue(humanRights.contains("RA 10173"));

        List<String> education = numbersIn(laws.getLawsByCategory(categoryId("Education Laws")));
        assertEquals(1, education.size());
        assertEquals("RA 10931", education.get(0));
    }

    @Test
    public void unknownCategoryHasNoLaws() {
        assertTrue(laws.getLawsByCategory(-1L).isEmpty());
    }

    @Test
    public void featuredLawsAreTheDashboardCards() {
        assertEquals(6, countRows("laws"));
        assertEquals(List.of("RA 9262", "RA 10173"), numbersIn(laws.getFeaturedLaws()));
    }

    @Test
    public void searchMatchesNumberTitleAndCategoryName() {
        assertEquals(List.of("RA 9262"), numbersIn(laws.searchLaws("9262")));
        assertEquals(List.of("RA 10173"), numbersIn(laws.searchLaws("data privacy")));
        assertEquals(List.of("RA 10911"), numbersIn(laws.searchLaws("labor")));
        assertEquals(List.of("RA 7438"), numbersIn(laws.searchLaws("custodial investigation")));
    }

    @Test
    public void searchIsCaseInsensitive() {
        assertEquals(List.of("RA 10173"), numbersIn(laws.searchLaws("PRIVACY")));
        assertEquals(List.of("RA 10173"), numbersIn(laws.searchLaws("Privacy")));
    }

    @Test
    public void searchTreatsWildcardCharactersLiterally() {
        assertTrue("'%' must not match every law", laws.searchLaws("%").isEmpty());
        assertTrue("'_' must not match every law", laws.searchLaws("_").isEmpty());
        assertTrue(laws.searchLaws("nonsense-query").isEmpty());
    }

    @Test
    public void lawDetailsIncludeProvisionsAndSource() {
        Law law = laws.getLaw(lawId("RA 9262"));

        assertNotNull(law);
        assertEquals("RA 9262", law.number);
        assertEquals("Anti-Violence Against Women and Their Children Act of 2004", law.title);
        assertEquals(2004, law.year);
        assertEquals("March 8, 2004", law.approved);
        assertTrue(law.source.startsWith("https://lawphil.net/"));
        assertTrue(law.description.contains("physical, sexual, psychological, and economic abuse"));

        List<String> provisions = laws.getProvisions(law.id);
        assertEquals(3, provisions.size());
        assertEquals("Recognizes different forms of abuse.", provisions.get(0));
    }

    @Test
    public void unknownLawReturnsNull() {
        assertNull(laws.getLaw(-1L));
        assertNull(laws.getLaw(999_999L));
    }

    private long categoryId(String name) {
        for (Category category : laws.getCategories()) {
            if (category.name.equals(name)) {
                return category.id;
            }
        }
        throw new AssertionError("Seeded category not found: " + name);
    }

    private long lawId(String number) {
        for (Law law : laws.searchLaws(number)) {
            if (law.number.equals(number)) {
                return law.id;
            }
        }
        throw new AssertionError("Seeded law not found: " + number);
    }

    private static List<String> numbersIn(List<Law> laws) {
        List<String> numbers = new ArrayList<>();
        for (Law law : laws) {
            numbers.add(law.number);
        }
        return numbers;
    }
}
