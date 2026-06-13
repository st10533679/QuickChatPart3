import com.mycompany.quickchatpart3.Message;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for QuickChat Part 3
 * Tests cover all requirements from the POE specification.
 */
public class MessageTest {

    // Reusable test message objects
    private Message msg1; // "Did you get the cake?"
    private Message msg2; // Long message
    private Message msg3; // Stored
    private Message msg4; // Developer
    private Message msg5; // Disregard

    @BeforeEach
    public void setUp() {
        // Reset arrays before every test so tests are independent
        Message.resetArrays();

        // Create test messages matching the POE test data
        msg1 = new Message("+27838884567", "+27834557896",
                           "Did you get the cake?", "Sent");
        msg1.sentMessage();

        msg2 = new Message("+27838884567", "+27838884567",
                           "Where are you? You are late! I have asked you to be on time.",
                           "Sent");
        msg2.sentMessage();

        msg3 = new Message("+27838884567", "+27838884567",
                           "It is dinner time!", "Stored");
        msg3.sentMessage();

        msg4 = new Message("Developer", "+27838884567",
                           "It is dinner time!", "Sent");
        msg4.sentMessage();

        msg5 = new Message("+27834484567", "+27834484567",
                           "Yohoooo, I am at your gate.", "Disregard");
        msg5.sentMessage();
    }

    @AfterEach
    public void tearDown() {
        Message.resetArrays();
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 1: Sent Messages array is correctly populated
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    public void testSentMessagesArrayCorrectlyPopulated() {
        // After setUp(), 5 messages should be stored
        assertEquals(5, Message.getCount(),
                "Array should contain 5 messages after population");

        // Verify specific message content at each index
        assertEquals("Did you get the cake?", Message.getMessages()[0],
                "Message 1 content mismatch");
        assertEquals("Where are you? You are late! I have asked you to be on time.",
                Message.getMessages()[1], "Message 2 content mismatch");
        assertEquals("It is dinner time!", Message.getMessages()[2],
                "Message 3 content mismatch");
        assertEquals("It is dinner time!", Message.getMessages()[3],
                "Message 4 content mismatch");
        assertEquals("Yohoooo, I am at your gate.", Message.getMessages()[4],
                "Message 5 content mismatch");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 2: Correct recipients stored in array
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    public void testRecipientsStoredCorrectly() {
        assertEquals("+27834557896", Message.getRecipients()[0]);
        assertEquals("+27838884567", Message.getRecipients()[1]);
        assertEquals("+27838884567", Message.getRecipients()[2]);
        assertEquals("+27838884567", Message.getRecipients()[3]);
        assertEquals("+27834484567", Message.getRecipients()[4]);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 3: Display longest message returns the correct message
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    public void testDisplayLongestMessage() {
        String result = Message.displayLongestMessage();
        // Message 2 is the longest: "Where are you? You are late! I have asked you to be on time."
        assertTrue(result.contains("Where are you? You are late! I have asked you to be on time."),
                "Longest message should be message 2");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 4: Search by message ID returns correct recipient & message
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    public void testSearchByMessageID_Found() {
        String id     = Message.getMessageIDs()[0];   // ID of first message
        String result = Message.searchByMessageID(id);
        assertTrue(result.contains("+27834557896"),
                "Recipient of message 1 should be +27834557896");
        assertTrue(result.contains("Did you get the cake?"),
                "Message content should appear in search result");
    }

    @Test
    public void testSearchByMessageID_NotFound() {
        String result = Message.searchByMessageID("0000000000");
        assertTrue(result.contains("not found"),
                "Should return not-found message for invalid ID");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 5: Display Report contains all messages
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    public void testDisplayReport() {
        String report = Message.displayReport();
        // All 5 messages should appear in the report
        assertTrue(report.contains("Did you get the cake?"),       "Report missing message 1");
        assertTrue(report.contains("Where are you?"),              "Report missing message 2");
        assertTrue(report.contains("It is dinner time!"),          "Report missing message 3");
        assertTrue(report.contains("Yohoooo, I am at your gate."), "Report missing message 5");
        // Report should list all senders
        assertTrue(report.contains("+27838884567"), "Report missing sender");
        assertTrue(report.contains("Developer"),    "Report missing Developer sender");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 6: Delete a message by hash
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    public void testDeleteMessageByHash_Success() {
        String hashToDelete = Message.getMessageHashes()[0]; // hash of "Did you get the cake?"
        String result       = Message.deleteMessageByHash(hashToDelete);

        assertTrue(result.contains("successfully deleted"),
                "Delete should confirm successful deletion");
        assertEquals(4, Message.getCount(),
                "Count should drop to 4 after deletion");
        // Confirm the deleted message is no longer in array
        for (int i = 0; i < Message.getCount(); i++) {
            assertNotEquals(hashToDelete, Message.getMessageHashes()[i],
                    "Deleted hash should not remain in array");
        }
    }

    @Test
    public void testDeleteMessageByHash_NotFound() {
        String result = Message.deleteMessageByHash("INVALID:HASH:XXX:YYY");
        assertTrue(result.contains("not found") || result.contains("No message deleted"),
                "Should notify when hash is not found");
        assertEquals(5, Message.getCount(),
                "Count should remain 5 when nothing was deleted");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 7: Search all messages for a particular recipient
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    public void testSearchByRecipient_Found() {
        String result = Message.searchByRecipient("+27838884567");
        // Messages 2, 3, and 4 all go to +27838884567
        assertTrue(result.contains("Where are you?"),     "Should include message 2");
        assertTrue(result.contains("It is dinner time!"), "Should include messages 3 & 4");
    }

    @Test
    public void testSearchByRecipient_NotFound() {
        String result = Message.searchByRecipient("+27800000000");
        assertTrue(result.contains("No messages found"),
                "Should say no messages found for unknown recipient");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 8: Check message ID length validation
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    public void testCheckMessageID() {
        assertTrue(msg1.checkMessageID(),
                "Generated message ID should pass length check (<=10)");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 9: Check recipient cell number validation
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    public void testCheckRecipientCell_Valid() {
        assertTrue(msg1.checkRecipientCell(),
                "+27834557896 should be a valid cell number");
    }

    @Test
    public void testCheckRecipientCell_Invalid() {
        Message badMsg = new Message("+27838884567", "0831234567",
                                     "Test", "Sent"); // no leading +
        assertFalse(badMsg.checkRecipientCell(),
                "Number without '+' should fail validation");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 10: Check message length validation
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    public void testCheckMessageLength_Valid() {
        assertTrue(msg1.checkMessageLength(),
                "Short message should pass length check");
    }

    @Test
    public void testCheckMessageLength_TooLong() {
        String longText = "A".repeat(251);
        Message longMsg = new Message("+27838884567", "+27834557896",
                                       longText, "Sent");
        assertFalse(longMsg.checkMessageLength(),
                "Message over 250 chars should fail");
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Test 11: sentMessage() returns correct status strings
    // ─────────────────────────────────────────────────────────────────────────
    @Test
    public void testSentMessageStatus() {
        Message.resetArrays();
        Message sent   = new Message("+27838884567", "+27834557896", "Hi!", "Sent");
        Message stored = new Message("+27838884567", "+27834557896", "Hi!", "Stored");
        Message disreg = new Message("+27838884567", "+27834557896", "Hi!", "Disregard");

        assertTrue(sent.sentMessage().contains("sent"),     "Sent flag should return sent status");
        assertTrue(stored.sentMessage().contains("stored"), "Stored flag should return stored status");
        assertTrue(disreg.sentMessage().contains("disregarded"),
                "Disregard flag should return disregarded status");
    }
}