package pk.karakoram.trips;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import pk.karakoram.trips.utils.DestinationData;
import pk.karakoram.trips.utils.Validator;

public class ValidatorTest {

    @Test
    public void emailNeedsNameAndDomain() {
        assertTrue(Validator.isValidEmail("ali.khan@student.uol.edu.pk"));
        assertFalse(Validator.isValidEmail("ali@"));
        assertFalse(Validator.isValidEmail("ali khan@mail.com"));
        assertFalse(Validator.isValidEmail(""));
    }

    @Test
    public void passwordNeedsSixCharacters() {
        assertTrue(Validator.isValidPassword("123456"));
        assertFalse(Validator.isValidPassword("12345"));
    }

    @Test
    public void phoneIsOptionalButMustBeDigits() {
        assertTrue(Validator.isValidPhone(""));
        assertTrue(Validator.isValidPhone("+923001234567"));
        assertFalse(Validator.isValidPhone("0300-abc"));
    }

    @Test
    public void budgetAndTravellersRejectBadInput() {
        assertEquals(45000, Validator.parseBudget("45000"), 0);
        assertEquals(-1, Validator.parseBudget(""), 0);
        assertEquals(-1, Validator.parseBudget("-5"), 0);
        assertEquals(-1, Validator.parseBudget("NaN"), 0);
        assertEquals(4, Validator.parseTravellers("4"));
        assertEquals(-1, Validator.parseTravellers("0"));
        assertEquals(-1, Validator.parseTravellers("two"));
    }

    @Test
    public void endDateCannotBeBeforeStart() {
        assertTrue(Validator.isValidRange("2027-05-01", "2027-05-01"));
        assertTrue(Validator.isValidRange("2027-05-31", "2027-06-01"));
        assertFalse(Validator.isValidRange("2027-05-02", "2027-05-01"));
        assertFalse(Validator.isValidRange("2027-05-02", ""));
    }

    @Test
    public void datesAndMoneyAreReadable() {
        assertEquals("5 Jan 2027", Validator.displayDate("2027-01-05"));
        assertEquals("", Validator.displayDate(null));
        assertEquals("PKR 45,000", Validator.displayBudget(45000));
    }

    @Test
    public void photoIsFoundByNameInAnyCase() {
        assertNotNull(DestinationData.getImageUrl(" hunza valley "));
        assertNull(DestinationData.getImageUrl("My village"));
        assertNull(DestinationData.getImageUrl(null));
        assertEquals(8, DestinationData.getAll().size());
    }
}
