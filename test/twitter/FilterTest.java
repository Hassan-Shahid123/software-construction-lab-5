/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class FilterTest {

    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");
    private static final Instant d4 = Instant.parse("2016-02-17T13:00:00Z");
    private static final Instant d5 = Instant.parse("2016-02-17T14:00:00Z");
    
    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "alyssa", "another tweet by alyssa", d3);
    private static final Tweet tweet4 = new Tweet(4, "bob", "late afternoon tweet", d4);
    private static final Tweet tweet5 = new Tweet(5, "carol", "even later tweet", d5);

    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    @Test
    public void testWrittenByMultipleTweetsSingleResult() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "alyssa");
        
        assertEquals("expected singleton list", 1, writtenBy.size());
        assertTrue("expected list to contain tweet", writtenBy.contains(tweet1));
    }

    // Partition: no tweet matches
    @Test
    public void testWrittenByNoMatch() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "charlie");
        assertTrue("expected empty list when no match", writtenBy.isEmpty());
    }

    // Partition: multiple tweets match, order preserved
    @Test
    public void testWrittenByMultipleMatches() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "alyssa");
        assertEquals("expected 2 results", 2, writtenBy.size());
        assertEquals("first match should be tweet1", tweet1, writtenBy.get(0));
        assertEquals("second match should be tweet3", tweet3, writtenBy.get(1));
    }

    // Partition: case-insensitive username
    @Test
    public void testWrittenByCaseInsensitive() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "ALYSSA");
        assertEquals("expected 1 result (case-insensitive)", 1, writtenBy.size());
        assertEquals("expected tweet1", tweet1, writtenBy.get(0));
    }
    
    @Test
    public void testInTimespanMultipleTweetsMultipleResults() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2), new Timespan(testStart, testEnd));
        
        assertFalse("expected non-empty list", inTimespan.isEmpty());
        assertTrue("expected list to contain tweets", inTimespan.containsAll(Arrays.asList(tweet1, tweet2)));
        assertEquals("expected same order", 0, inTimespan.indexOf(tweet1));
    }

    @Test
    public void testInTimespanNoMatches() {
        Timespan span = new Timespan(Instant.parse("2016-02-17T15:00:00Z"), Instant.parse("2016-02-17T16:00:00Z"));
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), span);
        assertTrue("expected empty list when no tweets in range", inTimespan.isEmpty());
    }

    @Test
    public void testInTimespanSomeMatches() {
        Timespan span = new Timespan(d2, d3);
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3, tweet4), span);
        assertEquals("expected 2 tweets in range", 2, inTimespan.size());
        assertEquals("first should be tweet2", tweet2, inTimespan.get(0));
        assertEquals("second should be tweet3", tweet3, inTimespan.get(1));
    }

    @Test
    public void testInTimespanAllTweets() {
        Timespan span = new Timespan(d1, d5);
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3, tweet4, tweet5), span);
        assertEquals("expected all tweets", 5, inTimespan.size());
        assertEquals("expected same order", Arrays.asList(tweet1, tweet2, tweet3, tweet4, tweet5), inTimespan);
    }

    @Test
    public void testInTimespanBoundaryTweetsIncluded() {
        Timespan span = new Timespan(d1, d3); // boundaries inclusive
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), span);
        assertTrue("expected to contain tweet at start boundary", inTimespan.contains(tweet1));
        assertTrue("expected to contain tweet at end boundary", inTimespan.contains(tweet3));
        assertEquals("expected 3 tweets", 3, inTimespan.size());
    }
    
    @Test
    public void testContaining() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("talk"));
        
        assertFalse("expected non-empty list", containing.isEmpty());
        assertTrue("expected list to contain tweets", containing.containsAll(Arrays.asList(tweet1, tweet2)));
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
    }


    // Partition: no tweets contain the word
    @Test
    public void testContainingNoMatch() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet3, tweet4), Arrays.asList("rivest"));
        assertTrue("expected empty list when no tweet contains the word", containing.isEmpty());
    }

    // Partition: some tweets match
    @Test
    public void testContainingSomeMatches() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2, tweet3), Arrays.asList("talk"));
        assertEquals("expected 2 matches", 2, containing.size());
        assertTrue("expected tweet1 in result", containing.contains(tweet1));
        assertTrue("expected tweet2 in result", containing.contains(tweet2));
        assertFalse("expected tweet3 not in result", containing.contains(tweet3));
    }

    // Partition: case insensitive word matching
    @Test
    public void testContainingCaseInsensitive() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1), Arrays.asList("RIVEST"));
        assertEquals("expected 1 match (case insensitive)", 1, containing.size());
        assertEquals("expected tweet1", tweet1, containing.get(0));
    }

    // Partition: word boundary check
    @Test
    public void testContainingWordBoundary() {
        Tweet customTweet = new Tweet(6, "dave", "talks are happening", d5);
        List<Tweet> containing = Filter.containing(Arrays.asList(customTweet), Arrays.asList("talk"));
        assertTrue("expected no match since 'talk' != 'talks'", containing.isEmpty());
    }

    /*
     * Warning: all the tests you write here must be runnable against any Filter
     * class that follows the spec. It will be run against several staff
     * implementations of Filter, which will be done by overwriting
     * (temporarily) your version of Filter with the staff's version.
     * DO NOT strengthen the spec of Filter or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in Filter, because that means you're testing a stronger
     * spec than Filter says. If you need such helper methods, define them in a
     * different class. If you only need them in this test class, then keep them
     * in this test class.
     */

}
