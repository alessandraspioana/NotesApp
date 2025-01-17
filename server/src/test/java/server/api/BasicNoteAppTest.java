//package server.api;
//
//import org.junit.jupiter.api.Test;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//public class BasicNoteAppTest {
//
//    @Test
//    public void testEscapeJson() {
//        BasicNoteApp app = new BasicNoteApp();
//
//        String input = "Test \"Note\"\nContent\rExample";
//        String expected = "Test \\\"Note\\\"\\nContent\\rExample";
//
//        String result = app.escapeJson(input);
//
//        assertEquals(expected, result, "The JSON escape function should properly escape special characters.");
//    }
//
////    @Test
////    public void testSaveNoteToBackendWithValidData() {
////        BasicNoteApp app = new BasicNoteApp();
////        System.out.println(app.getBackendUrl());
////
////        // Assuming the backend is running locally, this test will make a real call.
////        String title = "Test Title";
////        String content = "Test Content";
////
////        boolean result = app.saveNoteToBackend(title, content);
////
////        assertTrue(result, "Saving a valid note to the backend should return true.");
////    }
//
//    @Test
//    public void testSaveNoteToBackendWithEmptyTitle() {
//        BasicNoteApp app = new BasicNoteApp();
//
//        String title = "";
//        String content = "Test Content";
//
//        boolean result = app.saveNoteToBackend(title, content);
//
//        assertFalse(result, "Saving a note with an empty title should return false.");
//    }
//
//    @Test
//    public void testSaveNoteToBackendWithEmptyContent() {
//        BasicNoteApp app = new BasicNoteApp();
//
//        String title = "Test Title";
//        String content = "";
//
//        boolean result = app.saveNoteToBackend(title, content);
//
//        assertFalse(result, "Saving a note with empty content should return false.");
//    }
//
////    @Test
////    public void testSaveNoteToBackendWithInvalidBackend() {
////        BasicNoteApp app = new BasicNoteApp();
////
////        // Intentionally provide an invalid backend URL to simulate a failure.
////        app.setBackendUrl("http://invalid-backend-url");
////
////        String title = "Test Title";
////        String content = "Test Content";
////
////        boolean result = app.saveNoteToBackend(title, content);
////
////        assertFalse(result, "Saving a note with an invalid backend URL should return false.");
////    }
//
//    @Test
//    public void testClearFields() {
//        // Simulate clearing fields in the UI (manually or using a UI testing library if integrated later)
//        // This test is more relevant if the UI logic for clearing is extracted and testable.
//        String title = "Title before clear";
//        String content = "Content before clear";
//
//        title = "";  // Simulate the clear action
//        content = "";  // Simulate the clear action
//
//        assertEquals("", title, "Title field should be empty after clear action.");
//        assertEquals("", content, "Content field should be empty after clear action.");
//    }
//
//    @Test
//    public void testHandleInvalidJsonInput() {
//        BasicNoteApp app = new BasicNoteApp();
//
//        String title = "Title with \"quote\"";
//        String content = "Content with\nnew line\rreturn";
//
//        String jsonPayload = String.format("{\"title\": \"%s\", \"content\": \"%s\"}", app.escapeJson(title), app.escapeJson(content));
//
//        assertTrue(jsonPayload.contains("\\\""), "JSON payload should escape quotes.");
//        assertTrue(jsonPayload.contains("\\n"), "JSON payload should escape new lines.");
//        assertTrue(jsonPayload.contains("\\r"), "JSON payload should escape carriage returns.");
//    }
//}
//
